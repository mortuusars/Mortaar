package io.github.mortuusars.mortaar.mixin.item_application;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.world.item.ApplicationTargetItem;
import io.github.mortuusars.mortaar.world.item.ApplicatorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin extends AbstractWidget {
    @Shadow
    public abstract Slot slot();

    @Shadow
    @Final
    protected Minecraft minecraft;

    public SlotWidgetMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @ModifyReturnValue(method = "showTooltipWithItemInHand", at= @At("RETURN"))
    private boolean showTooltipWithItemInHand(boolean original) {
        if (original) {
            return true;
        }

        AbstractContainerMenu menu = Minecrft.player().containerMenu;
        ItemStack carried = menu.getCarried();

        if (carried.isEmpty()) {
            return false;
        }

        ItemStack hovered = slot().getItem();

        if (carried.getItem() instanceof ApplicatorItem applicator
              && applicator.shouldRenderSlotTooltipWhileCarrying(Minecrft.player(), menu, slot(), carried)) {
            return true;
        }

        if (hovered.getItem() instanceof ApplicationTargetItem applicationTarget
              && applicationTarget.shouldRenderSlotTooltipWhileCarrying(Minecrft.player(), menu, slot(), carried)) {
            return true;
        }

        return false;
    }

    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void extractWidgetRenderState(GuiGraphicsExtractor instance, Font font, ItemStack itemStack, int x, int y, String overrideItemCount, Operation<Void> original) {
        original.call(instance, font, itemStack, x, y, overrideItemCount);

        AbstractContainerMenu menu = Minecrft.player().containerMenu;

        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) {
            return;
        }

        boolean shouldDraw = false;

        if (carried.getItem() instanceof ApplicatorItem applicator
              && applicator.canBeAppliedTo(Minecrft.player(), menu, slot(), carried)) {
            shouldDraw = true;
        }

        if (slot().getItem().getItem() instanceof ApplicationTargetItem applicationTarget
              && applicationTarget.canApplyCarried(Minecrft.player(), menu, slot(), carried)) {
            shouldDraw = true;
        }

        if (shouldDraw) {
            instance.pose().pushMatrix();
            instance.text(font, "+", x + 19 - 2 - font.width("+"), y - 1, 0xFFFFD74E, true);
            instance.pose().popMatrix();
        }
    }
}
