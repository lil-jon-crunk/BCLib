# План обновления BCLib до Minecraft 26.2

## Цель

Получить полноценную версию BCLib `26.2.x`, которая:

- компилируется на Java 25 и Gradle 9.5.1;
- использует необфусцированный Minecraft 26.2 и новый Loom;
- работает с версиями WorldWeaver и WunderLib для 26.2;
- запускается как на клиенте, так и на выделенном сервере;
- генерирует валидные data/assets без ручного исправления результата;
- сохраняет публичный API BCLib там, где это возможно;
- может использоваться BetterEnd и другими модами BetterX;
- собирает обычный, sources и javadoc JAR;
- готова к публикации в Maven, Modrinth и CurseForge.

Проект переходит с Minecraft 1.21.7 сразу на 26.2. Поэтому необходимо учитывать не только изменения 26.2, но и все накопленные изменения vanilla/Fabric между 1.21.7, 1.21.11 и 26.1.

## Зафиксированная целевая связка

На момент начала порта:

| Компонент | Версия |
| --- | --- |
| Minecraft | `26.2` |
| Java | `25` |
| Gradle | `9.5.1` |
| Fabric Loom | `1.17-SNAPSHOT` |
| Fabric Loader | `0.19.3` |
| Fabric API | `0.155.2+26.2` |
| Mod Menu | `20.0.1` |
| BCLib | `26.2.0` для первой сборки |
| WorldWeaver | опубликованная/локальная версия `26.2.x` |
| WunderLib | опубликованная/локальная версия `26.2.x` |

Перед релизом версии Fabric-компонентов нужно ещё раз сверить с [Fabric Develop](https://fabricmc.net/develop/) и официальным [Fabric Example Mod для 26.2](https://github.com/FabricMC/fabric-example-mod/tree/26.2). Не следует понижать уже рабочие версии без конкретной причины.

## Предварительные условия

Перед полноценной компиляцией BCLib должны быть готовы WorldWeaver и WunderLib.

- [ ] WorldWeaver собирается отдельно на Minecraft 26.2 и Java 25.
- [ ] WunderLib собирается отдельно на Minecraft 26.2 и Java 25.
- [ ] Их `fabric.mod.json` объявляют Minecraft 26.2, Java 25 и актуальный Loader.
- [ ] Их access widener/class tweaker использует namespace `official`.
- [ ] Для локальной composite-сборки известны Gradle-конфигурации артефактов (`namedElements`, `api` или согласованный `dev`).
- [ ] Либо артефакты `26.2.x` опубликованы в `https://maven.ambertation.de/releases`, либо локальные проекты лежат рядом с BCLib в `../WorldWeaver` и `../WunderLib`.
- [ ] Версии зависимостей совпадают одновременно в `gradle.properties`, POM и `fabric.mod.json`.

Не подменять отсутствующие зависимости старыми JAR для 1.21.x. Моды, собранные для обфусцированных версий до 26.1, несовместимы с новой необфусцированной схемой даже как compile-only зависимости.

## Критерии готовности

Порт считается законченным только после выполнения всех условий:

- [ ] `gradlew clean build` завершается успешно на Java 25.
- [ ] `gradlew runDatagenClient` завершается успешно.
- [ ] Повторный запуск datagen не создаёт новый diff.
- [ ] Все mixin-инъекции применяются без `InvalidInjectionException` и warning о неверном target/descriptor.
- [ ] Access widener/class tweaker проходит проверку Loom.
- [ ] Клиент доходит до главного меню.
- [ ] Создание нового мира и вход в него проходят без ошибок.
- [ ] Выделенный сервер запускается с BCLib без загрузки client-only классов.
- [ ] Клиент подключается к выделенному серверу.
- [ ] Тестовые блоки, предметы, модели, рецепты, теги, GUI, частицы и команды работают.
- [ ] Мир, созданный на поддерживаемой предыдущей версии, открывается на копии без повреждения данных.
- [ ] BetterEnd или другой основной downstream-мод компилируется и запускается с новой BCLib.
- [ ] Итоговый JAR содержит правильный `fabric.mod.json`, mixin JSON, access widener/class tweaker и сгенерированные ресурсы.
- [ ] Публикационные задачи не требуют секретов при обычном `build`.

## Этап 1. Сборочная система

### 1.1. Gradle и Java

- [ ] В `gradle/wrapper/gradle-wrapper.properties` использовать Gradle `9.5.1`.
- [ ] Добавить `validateDistributionUrl=true`, разумный `networkTimeout` и параметры повторной загрузки wrapper.
- [ ] В `bclib.gradle` установить `sourceCompatibility`, `targetCompatibility` и `JavaCompile.options.release` в `25`.
- [ ] В javadoc установить актуальный source level и ссылку на Java 25 API.
- [ ] Обновить `jitpack.yml`: Java 17 больше не подходит, нужна Java 25.
- [ ] Проверить работу на установленной JDK командой `java -version` перед запуском Gradle.
- [ ] Не полагаться на Java 21 из глобального `PATH`.

Пример для PowerShell:

```powershell
$bclibJdk = 'C:\Program Files\Zulu\zulu-25'
$env:JAVA_HOME = $bclibJdk
$env:Path = "$bclibJdk\bin;$env:Path"
java -version
.\gradlew.bat --version
```

### 1.2. Новый Loom для необфусцированного Minecraft

Проверить все Gradle entry points, а не только корневой `build.gradle`:

- `build.gradle`;
- `bclib.gradle`;
- `bclib-composit.gradle`;
- `settings.gradle`;
- скрипты локального подключения WorldWeaver/WunderLib.

Необходимые изменения:

- [ ] Заменить plugin id `fabric-loom` на `net.fabricmc.fabric-loom`.
- [ ] Удалить `mappings loom.officialMojangMappings()` — в 26.2 игра уже поставляется с официальными именами.
- [ ] Заменить `modImplementation` на `implementation`.
- [ ] Заменить `modApi` на `api`.
- [ ] Заменить `modCompileOnly` на `compileOnly`.
- [ ] Заменить `modLocalRuntime`/`modRuntimeOnly` на `runtimeOnly`, где это соответствует назначению зависимости.
- [ ] Заменить ссылки на `remapJar` на `jar`.
- [ ] Заменить ссылки на `remapSourcesJar` на `sourcesJar`.
- [ ] Заменить устаревший `archivesBaseName` на `base.archivesName`.
- [ ] Перевести старый синтаксис `task name(type: ...)` на `tasks.register(...)`, если Gradle 9 выдаёт ошибку или deprecation.
- [ ] Заменить устаревшие `buildDir`/`destinationDir` на Provider API (`layout.buildDirectory`, `destinationDirectory`).
- [ ] Удалить или переделать конфигурацию `archives`, если она больше не поддерживается Gradle 9.
- [ ] Для multi-project зависимостей проверить применение `namedElements`, рекомендованное новым Loom.
- [ ] Убедиться, что composite-build не пытается повторно применить несовместимую старую версию Loom к подпроектам.

### 1.3. Версии и зависимости

В `gradle.properties`:

- [ ] `minecraft_version=26.2`;
- [ ] `loader_version=0.19.3` или новее совместимой стабильной версии;
- [ ] `loom_version=1.17-SNAPSHOT` или стабильная 1.17, если она уже опубликована;
- [ ] `fabric_version=0.155.2+26.2` или новее совместимой версии;
- [ ] `modmenu_version=20.0.1` или новее для 26.2;
- [ ] `modrinth_versions=["26.2"]`;
- [ ] `mod_version=26.2.0` для первой версии;
- [ ] версии WorldWeaver/WunderLib заменить на реально доступные `26.2.x`.

После публикации зависимостей проверить их разрешение без локальных директорий. Локальная composite-сборка и обычная Maven-сборка должны обе работать.

### 1.4. Publishing-плагины и секреты

`com.matthewprenger.cursegradle:1.4.0` использует удалённые Gradle API и уже выдаёт ошибку на Gradle 9 (`getConvention()`). Нужно выбрать один вариант:

1. обновить/заменить CurseForge-плагин на совместимый с Gradle 9;
2. перенести публикацию CurseForge в отдельный CI-скрипт/API;
3. временно применять старый плагин только в отдельной release-сборке, не в обычном build.

Обязательные исправления:

- [ ] Обычные `compileJava`, `classes` и `build` не читают `AMBER_TOKEN`, `MODRINTH_TOKEN`, `CURSEFORGE_TOKEN` или `GITHUB_TOKEN`.
- [ ] Maven publishing repository добавляется с credentials только при наличии секрета или при запуске publish-задачи.
- [ ] В `helper.gradle` изменить CurseForge game version с `Java 21` на `Java 25`.
- [ ] В GitHub release builder заменить hardcoded `commitish("1.20")` на ветку/commit для 26.2 либо текущий commit.
- [ ] Проверить Minotaur на Gradle 9; по возможности не использовать плавающую версию `2.+`.
- [ ] Проверить имена итоговых `jar`, `sourcesJar`, `javadocJar` после отказа от remap-задач.

### 1.5. Контрольная точка этапа

Запустить:

```powershell
.\gradlew.bat help
.\gradlew.bat dependencies
.\gradlew.bat compileJava --refresh-dependencies
```

До работы над Java-кодом конфигурация Gradle должна завершаться без исключений. Ошибки компилятора допустимы, ошибки configuration phase — нет.

## Этап 2. Metadata и структура мода

### 2.1. `fabric.mod.json`

- [ ] `version` раскрывается из `mod_version`, а не расходится с `gradle.properties`.
- [ ] `fabricloader` — не ниже фактически используемой версии.
- [ ] `fabric-api` — не ниже минимально проверенной версии.
- [ ] `java` — `>=25`.
- [ ] `minecraft` — `~26.2` для принятия patch-релизов 26.2.x, если это соответствует релизной политике.
- [ ] `wunderlib` и `wover` — совместимые ограничения `26.2.x`.
- [ ] `breaks` запрещает несовместимые версии зависимостей.
- [ ] Проверить все entrypoint-классы: `main`, `client`, `server`, `modmenu`, `fabric-datagen`.
- [ ] Удалить или оставить отключённый `emi_disabled` только осознанно.
- [ ] Проверить, нужен ли отдельный client source set в metadata после разделения исходников.

### 2.2. Mixin JSON

В трёх файлах:

- `src/main/resources/bclib.mixins.common.json`;
- `src/main/resources/bclib.mixins.client.json`;
- `src/main/resources/ui.mixins.client.json`.

Нужно:

- [ ] изменить `compatibilityLevel` с `JAVA_21` на `JAVA_25`;
- [ ] проверить существование каждого класса из `mixins`/`client`;
- [ ] оставить `required: true` только если падение при неприменённом mixin действительно предпочтительнее деградации функции;
- [ ] не снижать `defaultRequire` для маскировки сломанных инъекций;
- [ ] проверить, что client mixins не присутствуют в common-конфигурации.

### 2.3. Access widener/class tweaker

Минимальный путь — сохранить `bclib.accesswidener`, но изменить header namespace с `named` на `official`.

- [ ] Проверить каждую запись класса, метода и поля по JAR Minecraft 26.2.
- [ ] Удалить дублирующиеся записи.
- [ ] Удалить записи, которые стали public или больше не используются.
- [ ] Обновить изменившиеся descriptors методов/конструкторов.
- [ ] Не оставлять недействительные закомментированные descriptors как документацию без пояснения.
- [ ] Проверить `enableTransitiveAccessWideners` для локальных зависимостей.

Переход на `.classtweaker` можно сделать отдельным коммитом после рабочего порта. Не стоит одновременно менять формат tweaker и чинить все target names: так сложнее локализовать ошибки.

## Этап 3. Первичная компиляция Java

### 3.1. Правило итерации

Компилировать небольшими циклами:

```powershell
.\gradlew.bat compileJava --console=plain 2>&1 | Tee-Object build\compile-26.2.log
```

Ошибки разбирать по подсистемам, а не по случайному порядку компилятора:

1. удалённые/перемещённые классы и imports;
2. сигнатуры конструкторов и методов;
3. registration/bootstrap;
4. datagen;
5. GUI и rendering;
6. mixin targets/descriptors;
7. generics/nullability;
8. downstream API compatibility.

После каждого блока снова запускать `compileJava`. Не делать глобальную замену одинаково названных методов без проверки семантики.

### 3.2. Регистрация блоков, предметов и data components

Minecraft 26.2 хранит ID блоков и предметов отдельно через `BlockIds`, `BlockItemIds` и `ItemIds`. Это влияет на регистрацию и datagen.

Проверить в первую очередь:

- `org.betterx.bclib.registry.*`;
- `org.betterx.bclib.blocks.definitions.*`;
- `org.betterx.bclib.items.*`;
- `org.betterx.bclib.util.BCLDataComponents`;
- `org.betterx.bclib.api.v2.PostInitAPI`;
- `org.betterx.bclib.integration.ModIntegration`;
- furniture definitions/slots.

Работы:

- [ ] разделить хранение ID и экземпляров Block/Item там, где этого требует новый API;
- [ ] проверить создание `Block.Properties` и `Item.Properties` с ID до конструктора;
- [ ] заменить удалённые registry lookup/registration методы;
- [ ] проверить возвращаемые типы `BuiltInRegistries#get`, holder/reference API и Optional;
- [ ] убедиться, что BlockItem связан с правильным `BlockItemIds`;
- [ ] проверить регистрацию `DataComponentType`, codecs и stream codecs;
- [ ] проверить spawn egg, fuel, compostable и flammable registration;
- [ ] проверить порядок bootstrap: статическая инициализация не должна обращаться к ещё не зарегистрированным объектам.

### 3.3. Datagen и model generation

Это одна из самых рискованных областей BCLib. В 26.2 удалён `valueLookupBuilder`, а vanilla datagen переходит к отдельным ключам Block/Item.

Проверить:

- `org.betterx.datagen.bclib.*`;
- `org.betterx.bclib.api.v3.datagen.*`;
- `org.betterx.bclib.client.models.*`;
- `org.betterx.bclib.models.RecordItemModelProvider`;
- `org.betterx.bclib.trait.block.*ModelTrait`;
- `BaseAnvilBlock`, `BaseFurnaceBlock`, `BasePathBlock`;
- furniture model providers;
- Wover model/datagen adapters.

Работы:

- [ ] обновить constructors провайдеров и новые lookup/id параметры;
- [ ] заменить `valueLookupBuilder` на актуальные lookup/id builders;
- [ ] передавать `BlockIds`, `BlockItemIds` и `ItemIds`, а не извлекать ID из сырых объектов в момент генерации;
- [ ] обновить `BlockModelGenerators`, `ItemModelGenerators`, `ModelTemplate`, `TextureMapping`, variants/multivariants;
- [ ] проверить генерацию weighted variants и поворотов моделей;
- [ ] проверить loot table keys и новые пути таблиц;
- [ ] проверить advancement/recipe/tag providers;
- [ ] обновить Wover adapter types только после фиксации API обновлённого WorldWeaver;
- [ ] сохранить детерминированность генерации и порядок JSON;
- [ ] сравнить новый `src/main/generated` с предыдущим результатом и вручную объяснить крупные удаления.

### 3.4. GUI и screens

В 26.2 управление текущим экраном перенесено из `Minecraft` в `Minecraft.gui`.

Известные прямые места:

- `api/v2/datafixer/DataFixerAPI.java`;
- `client/gui/screens/LevelFixErrorScreen.java`;
- остальные WunderLib-based screens.

Работы:

- [ ] заменить `Minecraft.getInstance().setScreen(...)` на актуальный вызов через `Minecraft.getInstance().gui`;
- [ ] заменить `this.minecraft.setScreen(...)` на новый GUI API;
- [ ] проверить получение текущего screen;
- [ ] обновить Screen constructors, layout lifecycle, widget placement и narration;
- [ ] обновить `GuiGraphics`, font/blit/texture методы;
- [ ] проверить Mod Menu factory и возврат parent screen;
- [ ] проверить confirm/progress/error screens data fixer;
- [ ] согласовать изменения с обновлённым WunderLib UI API.

### 3.5. Rendering и готовность к Vulkan

26.2 добавляет экспериментальный Vulkan backend; прямые OpenGL-вызовы больше нельзя считать безопасными. BCLib должен работать через Blaze3D/Fabric/vanilla abstraction.

Проверить:

- `org.betterx.ui.ColorUtil`;
- `org.betterx.bclib.client.models.*`;
- `org.betterx.bclib.client.textures.AtlasSetManager`;
- `org.betterx.bclib.furniture.renderer.RenderChair`;
- client mixins в `ModelManager`, `LevelRenderer`, `AtlasSet`, `DebugRenderer`;
- emissive/render-layer код.

Работы:

- [ ] удалить прямые `org.lwjgl.opengl.*` и raw GL calls, если они обнаружатся после обновления зависимостей;
- [ ] обновить Blaze3D `RenderSystem` вызовы;
- [ ] обновить buffer/mesh/vertex API (`VertexConsumer`, buffer builders, render types/pipelines);
- [ ] проверить texture atlas stitching и sprite lookup;
- [ ] проверить model baking/unbaked model API;
- [ ] проверить custom quad format и normals/tint/emission;
- [ ] не привязываться к OpenGL-only состоянию;
- [ ] протестировать стандартный OpenGL backend;
- [ ] при доступности Vulkan backend провести отдельный smoke test и документировать ограничения.

### 3.6. Worldgen, registries и serialization

Проверить:

- `org.betterx.bclib.world.*`;
- `org.betterx.bclib.noise.*`;
- `org.betterx.bclib.sdf.*`;
- `org.betterx.bclib.util.StructureHelper` и `StructureErode`;
- `api/v3/bonemeal/*`;
- `interfaces/SurfaceMaterialProvider`;
- mixins `ChunkGeneratorMixin`, `WorldGenRegionMixin`, `SurfaceRulesContextAccessor`, `ServerLevelMixin`, `RegistryDataLoaderMixin`.

Работы:

- [ ] обновить `Holder`, `HolderLookup`, `RegistryAccess`, `ResourceKey` и bootstrap APIs;
- [ ] проверить codecs worldgen-объектов;
- [ ] проверить configured/placed feature lookup;
- [ ] проверить noise registry и surface rule contexts;
- [ ] обновить level/chunk/heightmap/random APIs;
- [ ] проверить jigsaw/template pool и structure placement команды;
- [ ] убедиться, что worldgen не обращается к client classes;
- [ ] проверить сохранение seed-детерминизма там, где API не изменил алгоритм намеренно.

### 3.7. Blocks, entities, recipes и gameplay hooks

Проверить все базовые классы блоков и mixins поведения:

- растения, vines, leaves, crops, saplings и underwater plants;
- furniture и block entities;
- furnace/anvil recipes и menus;
- shears/axe/shovel behaviours;
- piston, portal, enchanting table, crafting и loot hooks;
- particles и entity wrappers.

Работы:

- [ ] обновить `BlockBehaviour.Properties`, shapes и survival/update methods;
- [ ] обновить interaction results и hand/item stack APIs;
- [ ] проверить block entity constructors, tickers и serialization;
- [ ] проверить menu constructors и container/data slot APIs;
- [ ] обновить recipe inputs, serializers, holders и codecs;
- [ ] проверить loot context/number providers;
- [ ] обновить entity attributes, spawn placement и despawn logic;
- [ ] проверить component-based ItemStack данные вместо удалённого NBT API;
- [ ] проверить bonemeal success/particles и server/client side effects.

### 3.8. Commands и data fixer

Проверить:

- `org.betterx.bclib.commands.*`;
- `api/v2/datafixer/*`;
- `api/v2/dataexchange/*`.

Работы:

- [ ] обновить Brigadier argument types и command source API;
- [ ] проверить `PlaceCommand` для structures, pools, paths и bounding boxes;
- [ ] проверить permission requirements;
- [ ] проверить server/client scheduling;
- [ ] обновить world storage, level stem/dimension creation и save access;
- [ ] запускать data fixer только на копии мира;
- [ ] не удалять fallback/backup до успешного полного теста миграции.

### 3.9. Интеграции

- [ ] Mod Menu: собрать и открыть configuration screen.
- [ ] EMI: либо обновить и включить интеграцию, либо явно оставить отключённой без compile/runtime entrypoint.
- [ ] WorldWeaver: проверить все используемые API после его порта, особенно tags, traits, model generators, datagen, world state и UI.
- [ ] WunderLib: проверить config, math, version и layout/UI APIs.
- [ ] Проверить поведение при отсутствии каждой optional зависимости.

## Этап 4. Разделение common/client кода

Сейчас client imports находятся не только в `org.betterx.bclib.client`, но и в общих пакетах. Для библиотечного мода это риск падения dedicated server.

Рекомендуемый результат:

- `src/main/java` — только common/server-safe код;
- `src/client/java` — Minecraft client, rendering, models, screens и client integrations;
- Loom `splitEnvironmentSourceSets()`;
- в `loom.mods.bclib` зарегистрированы оба source set;
- common код не имеет статических ссылок на client types, включая lambda/bootstrap descriptors.

Порядок работы:

- [ ] сначала добиться компиляции без перестройки каталогов;
- [ ] затем включить split source sets отдельным коммитом;
- [ ] переместить `client/**`, renderers, client mixins, GUI и model code;
- [ ] разобрать client imports в `api/v2`, blocks, items, traits, utils и integrations;
- [ ] разделить интерфейсы на common contract и client implementation, где API должен остаться общим;
- [ ] для datagen, использующего client model classes, использовать отдельный datagen/client source set или согласованную конфигурацию Loom;
- [ ] запустить dedicated server после каждого крупного переноса.

Особое внимание комментариям в block traits о client-only параметрах на `invokedynamic`: эти места уже известны как чувствительные к classloading и должны быть проверены фактическим запуском сервера.

## Этап 5. Полный аудит mixins

Аудировать каждый mixin, даже если компилятор его пропустил. Компиляция не гарантирует, что injection target существует во время запуска.

### Common mixins

- [ ] Anvil/Menu/Recipe/Crafting targets.
- [ ] Biome, ChunkGenerator, ServerLevel, WorldGenRegion.
- [ ] RegistryDataLoader и SurfaceRules.
- [ ] LootPool и MobSpawnSettings accessors.
- [ ] BoneMeal/Vegetation/Composter.
- [ ] Piston/Portal/EnchantingTable.
- [ ] Axe, shovel и все shears mixins.
- [ ] LivingEntity elytra hook.

### Client mixins

- [ ] AnvilScreen.
- [ ] AtlasSet.
- [ ] ClientLevel и ClientPacketListener.
- [ ] DebugRenderer и LevelRenderer.
- [ ] Minecraft/GUI target после реорганизации 26.2.
- [ ] ModelManager и Item model hooks.

Для каждого mixin:

1. открыть целевой класс 26.2;
2. подтвердить method name и полный descriptor;
3. подтвердить ordinal/slice/shift;
4. проверить локальные переменные и callback return type;
5. запустить путь выполнения в игре;
6. не заменять точный target на wildcard без обоснования.

## Этап 6. Resources и datagen

- [ ] Запустить `runDatagenClient` в чистом состоянии.
- [ ] Проверить JSON parsing всех generated и handwritten ресурсов.
- [ ] Проверить blockstates и models тестовых sign/hanging sign/furniture блоков.
- [ ] Проверить item model format 26.2.
- [ ] Проверить material/materialmaps для renderer mods; не считать их vanilla-ресурсами.
- [ ] Проверить рецепты и recipe conditions.
- [ ] Проверить namespace и пути tags.
- [ ] Проверить loot tables и advancements.
- [ ] Проверить lang JSON на дубли и синтаксис.
- [ ] Проверить textures atlas/sprite paths.
- [ ] Убедиться, что generated directory подключён ровно один раз и без duplicate entries.
- [ ] Запустить datagen второй раз и подтвердить нулевой Git diff.

Если 26.2 изменил pack metadata, добавить/обновить `pack.mcmeta` только на основании формата, создаваемого vanilla/Fabric для 26.2, а не копировать номер из старой версии.

## Этап 7. Тестирование

### 7.1. Автоматические Gradle-проверки

Запускать в указанном порядке:

```powershell
.\gradlew.bat clean
.\gradlew.bat compileJava
.\gradlew.bat processResources
.\gradlew.bat classes
.\gradlew.bat runDatagenClient
.\gradlew.bat build
```

Дополнительно:

- [ ] проверить `sourcesJar`;
- [ ] проверить `javadocJar`;
- [ ] распаковать основной JAR и проверить содержимое;
- [ ] проверить отсутствие старых `1.21.7`/`JAVA_21` значений;
- [ ] проверить dependency report на отсутствие JAR для 1.21.x;
- [ ] проверить build с локальными зависимостями;
- [ ] проверить build только с Maven-зависимостями.

### 7.2. Клиентский smoke test

- [ ] Главное меню.
- [ ] Экран Mod Menu и config UI.
- [ ] Создание нового мира.
- [ ] Вход, выход и повторный вход в мир.
- [ ] Тестовые block/item models.
- [ ] Sign и hanging sign.
- [ ] Furniture rendering/collision/interaction.
- [ ] Furnace и anvil GUI/recipes.
- [ ] Particles, colors, emissive textures.
- [ ] Bonemeal на обычных и подводных растениях.
- [ ] Place/debug commands.
- [ ] Resource reload (`F3+T`).
- [ ] Data fixer screens и отмена операций без повреждения мира.

### 7.3. Dedicated server smoke test

- [ ] Сервер запускается без графической среды.
- [ ] Нет `NoClassDefFoundError` для `net.minecraft.client.*`.
- [ ] Все common mixins применяются.
- [ ] Генерируется новый мир.
- [ ] Клиент подключается и получает registry/tag/recipe данные.
- [ ] Сохранение и повторная загрузка мира проходят успешно.
- [ ] Остановка сервера не оставляет незавершённые async-задачи.

### 7.4. Совместимость мира

- [ ] Создать резервную копию тестового мира предыдущей версии.
- [ ] Проверить загрузку block entities и item stacks.
- [ ] Проверить переименованные/удалённые IDs.
- [ ] Проверить dimensions, biomes и worldgen registries.
- [ ] Проверить data fixer на копии.
- [ ] Сравнить логи missing mappings до/после.
- [ ] Не объявлять поддержку прямого обновления старых миров, если она фактически не протестирована.

### 7.5. Downstream-тест

BCLib является библиотекой, поэтому собственный запуск недостаточен.

- [ ] Подключить BCLib `26.2.x` к BetterEnd.
- [ ] Скомпилировать BetterEnd на Java 25/Minecraft 26.2.
- [ ] Зафиксировать все source/binary breaking changes публичного API BCLib.
- [ ] По возможности добавить deprecated adapter для простых переименований.
- [ ] Для намеренных breaking changes описать migration note.
- [ ] Повторить smoke test с реальным downstream-модом.

## Этап 8. Документация и релиз

- [ ] В `README.md` заменить Minecraft 1.21 на 26.2.
- [ ] В примере зависимости заменить `modImplementation` на `implementation` для новой схемы Loom.
- [ ] Исправить опечатки в примере `fabric.mod.json`, если этот блок всё равно редактируется.
- [ ] Описать требование Java 25.
- [ ] Описать обязательные версии WorldWeaver/WunderLib.
- [ ] Добавить changelog с breaking changes.
- [ ] Добавить migration note для разработчиков BetterX-модов.
- [ ] Указать, поддерживаются ли старые миры.
- [ ] Проверить Modrinth/CurseForge game versions и loader.
- [ ] Проверить Maven POM: WorldWeaver/WunderLib должны быть зависимостями правильной версии и scope.
- [ ] Не публиковать release, пока downstream-тест не пройден.

## Рекомендуемая последовательность коммитов

Чтобы изменения было возможно ревьюить и откатывать независимо:

1. `Build: migrate to Java 25, Gradle 9.5.1 and Loom 1.17`
2. `Build: use WorldWeaver and WunderLib 26.2`
3. `Metadata: target Minecraft 26.2`
4. `Port: update registrations and data components`
5. `Port: update datagen and model generation`
6. `Port: update GUI and rendering`
7. `Port: update worldgen, recipes and gameplay APIs`
8. `Mixins: retarget Minecraft 26.2`
9. `Sources: split common and client code`
10. `Resources: regenerate data for 26.2`
11. `Build: repair publishing and CI`
12. `Docs: document the 26.2 migration`

Не смешивать generated JSON с массовым Java-портом в одном коммите.

## Известные риски проекта

| Риск | Почему важен | Проверка |
| --- | --- | --- |
| WorldWeaver/WunderLib API изменится во время порта | BCLib импортирует их API в десятках файлов | Зафиксировать версии/commit перед финальной компиляцией |
| Переход сразу с 1.21.7 | Накапливаются изменения нескольких релизов | Разбирать ошибки по подсистемам, тестировать downstream |
| 42 mixin/accessor-класса | Компиляция не проверяет runtime target | Полный audit descriptor + client/server запуск |
| Собственная model/datagen-система | 26.2 меняет ID и datagen | Два запуска datagen и ручной diff |
| Client types в common source set | Dedicated server может упасть при classloading | Split source sets и headless server test |
| Vulkan backend | OpenGL-only код перестаёт быть переносимым | Аудит raw GL и отдельный smoke test |
| Старые publishing-плагины | CurseGradle 1.4.0 несовместим с Gradle 9 | Заменить/изолировать публикацию |
| Data fixer и старые миры | Ошибка может необратимо повредить сохранение | Тестировать только на резервной копии |
| Публичный API библиотеки | BCLib может собраться, но сломать BetterEnd | Обязательная downstream-компиляция |

## Финальный grep перед релизом

```powershell
rg -n '1\.21|21\.7|JAVA_21|Java 21|VERSION_21|release = 21|fabric-loom|officialMojangMappings|remapJar|remapSourcesJar|modImplementation|modCompileOnly|modLocalRuntime' . -g '!build/**'
```

Каждое оставшееся совпадение должно быть либо исправлено, либо осознанно объяснено (например, историческая запись changelog).

## Основные источники

- [Fabric for Minecraft 26.2](https://fabricmc.net/2026/06/15/262.html) — Loom/Gradle/Loader, rendering/Vulkan, registration/datagen и GUI changes.
- [Официальный план перехода на 26.1](https://docs.fabricmc.net/develop/porting/) — переход на unobfuscated Minecraft, Java 25, новые dependency configurations и отказ от remap-задач.
- [Fabric Loom documentation](https://docs.fabricmc.net/develop/loom/) — plugin IDs, multi-project `namedElements`, source sets и поведение `jar`/`include`.
- [Fabric Example Mod 26.2](https://github.com/FabricMC/fabric-example-mod/tree/26.2) — эталонные актуальные Gradle-файлы.

