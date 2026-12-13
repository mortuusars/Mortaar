package io.github.mortuusars.mortaar.mixin.item_application;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.world.item.ApplicationTargetItem;
import io.github.mortuusars.mortaar.world.item.ApplicatorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin extends AbstractWidget {
    @Shadow
    @Final
    private Slot slot;

    @Shadow
    @Final
    protected Minecraft minecraft;

    public SlotWidgetMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @WrapMethod(method = "extractTooltipForNextRenderPass")
    private void onExtractTooltip(GuiGraphicsExtractor graphics, Operation<Void> original) {
        @Nullable Tooltip tooltip = mortaar$getApplicationTooltip();
        if (tooltip != null) {
            setTooltip(tooltip);
            super.extractTooltipForNextRenderPass(graphics);
            return;
        }

        original.call(graphics);
    }

    @Unique
    private @Nullable Tooltip mortaar$getApplicationTooltip() {
        if (!slot.isActive() || !slot.hasItem()) {
            return null;
        }

        if (!isHovered() && !(isFocused() && minecraft.getLastInputType().isKeyboard())) {
            return null;
        }

        Player player = Minecrft.player();
        AbstractContainerMenu menu = player.containerMenu;
        ItemStack carried = menu.getCarried();

        if (carried.isEmpty()) {
            return null;
        }

        ItemStack hovered = slot.getItem();
        @Nullable List<Component> lines = null;

        if (carried.getItem() instanceof ApplicatorItem applicator
              && applicator.shouldRenderSlotTooltipWhileCarrying(player, menu, slot, carried)) {
            lines = applicator.addTooltipLinesToTarget(player, menu, slot, carried,
                  new ArrayList<>(Screen.getTooltipFromItem(minecraft, hovered)));
        }

        if (hovered.getItem() instanceof ApplicationTargetItem applicationTarget
              && applicationTarget.shouldRenderSlotTooltipWhileCarrying(player, menu, slot, carried)) {
            lines = applicationTarget.addTooltipLinesToItself(player, menu, slot, carried,
                  new ArrayList<>(Screen.getTooltipFromItem(minecraft, hovered)));
        }

        return lines != null ? Tooltip.createForItem(lines, hovered) : null;
    }

    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
          target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void onExtractItemDecorations(GuiGraphicsExtractor graphics, Font font, ItemStack itemStack, int x, int y,
                                          @Nullable String overrideItemCount, Operation<Void> original) {
        original.call(graphics, font, itemStack, x, y, overrideItemCount);

        Player player = Minecrft.player();
        AbstractContainerMenu menu = player.containerMenu;
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) {
            return;
        }

        boolean shouldDraw = carried.getItem() instanceof ApplicatorItem applicator
                && applicator.canBeAppliedTo(player, menu, slot, carried);

        if (slot.getItem().getItem() instanceof ApplicationTargetItem applicationTarget
              && applicationTarget.canApplyCarried(player, menu, slot, carried)) {
            shouldDraw = true;
        }

        if (shouldDraw) {
            graphics.pose().pushMatrix();
            graphics.text(font, "+", x + 19 - 2 - font.width("+"), y - 1, 0xFFFFD74E, true);
            graphics.pose().popMatrix();
        }
    }
}
