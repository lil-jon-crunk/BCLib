package org.betterx.bclib.mixin.client;

import org.betterx.bclib.interfaces.AnvilScreenHandlerExtended;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;

import com.google.common.collect.Lists;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(AnvilScreen.class)
public class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> {

    @Shadow
    private EditBox name;

    @Shadow
    @Final
    private static Identifier ANVIL_LOCATION;
    @Unique
    private final List<AbstractWidget> bcl_buttons = Lists.newArrayList();

    public AnvilScreenMixin(AnvilMenu handler, Inventory playerInventory, Component title, Identifier texture) {
        super(handler, playerInventory, title, texture);
    }

    @Override
    protected void extractErrorIcon(GuiGraphicsExtractor guiGraphics, int i, int j) {
        if (this.bcl_hasRecipeError()) {
            guiGraphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    ANVIL_LOCATION,
                    i + 65,
                    j + 46,
                    0,
                    this.imageWidth,
                    0,
                    28,
                    21,
                    256,
                    256
            );
        }
    }

    @Unique
    private boolean bcl_hasRecipeError() {
        return false;
    }

    @Inject(method = "subInit", at = @At("TAIL"))
    protected void be_subInit(CallbackInfo info) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        bcl_buttons.clear();
        bcl_buttons.add(Button.builder(Component.literal("<"), b -> be_previousRecipe())
                              .bounds(x + 8, y + 45, 15, 20)
                              .build());
        bcl_buttons.add(Button.builder(Component.literal(">"), b -> be_nextRecipe())
                              .bounds(x + 154, y + 45, 15, 20)
                              .build());

        bcl_buttons.forEach(this::addWidget);
    }

    @Inject(method = "slotChanged", at = @At("HEAD"), cancellable = true)
    public void be_onSlotUpdate(AbstractContainerMenu handler, int slotId, ItemStack stack, CallbackInfo info) {
        AnvilScreenHandlerExtended anvilHandler = (AnvilScreenHandlerExtended) handler;
        if (anvilHandler.bcl_getCurrentRecipe() != null) {
            if (anvilHandler.bcl_getRecipes().size() > 1) {
                bcl_buttons.forEach(button -> button.visible = true);
            } else {
                bcl_buttons.forEach(button -> button.visible = false);
            }
            name.setValue("");
            info.cancel();
        } else {
            bcl_buttons.forEach(button -> button.visible = false);
        }
    }

    @Unique
    private void be_nextRecipe() {
        ((AnvilScreenHandlerExtended) menu).be_nextRecipe();
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 1);
        }
    }

    @Unique
    private void be_previousRecipe() {
        ((AnvilScreenHandlerExtended) menu).be_previousRecipe();
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
        }
    }
}
