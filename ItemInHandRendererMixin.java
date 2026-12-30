package ru.punchylite.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.punchylite.Curves;

/** Анимации рук от первого лица: копание, удар мечом, удар кулаком. */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void punchylite$before(AbstractClientPlayer player, float partialTick, float pitch,
                                   InteractionHand hand, float swing, ItemStack stack, float equip,
                                   PoseStack pose, SubmitNodeCollector collector, int light,
                                   CallbackInfo ci) {
        pose.pushPose();
        if (swing <= 0F || player.isUsingItem() || player.isScoping()) return;

        HumanoidArm arm = hand == InteractionHand.MAIN_HAND
                ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == HumanoidArm.RIGHT ? 1F : -1F;
        float w = Curves.windup(swing);
        float s = Curves.strike(swing);

        // Вращаем вокруг точки около запястья, а не вокруг камеры
        pose.translate(side * 0.45F, -0.5F, -0.75F);

        if (stack.is(ItemTags.SWORDS)) {
            // Рубящий удар наискосок
            pose.translate(side * (0.10F * w - 0.22F * s), 0.08F * w - 0.04F * s, -0.08F * s);
            pose.mulPose(Axis.ZP.rotationDegrees(side * (-14F * w + 26F * s)));
            pose.mulPose(Axis.YP.rotationDegrees(side * (-10F * w + 18F * s)));
        } else if (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES)
                || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES)) {
            // Замах назад и удар сверху вниз
            pose.translate(0F, 0.10F * w - 0.08F * s, 0.06F * w - 0.10F * s);
            pose.mulPose(Axis.XP.rotationDegrees(22F * w - 20F * s));
            pose.mulPose(Axis.ZP.rotationDegrees(side * 6F * s));
        } else {
            // Прямой удар вперёд
            pose.translate(-side * 0.10F * s, 0.05F * s, 0.10F * w - 0.20F * s);
            pose.mulPose(Axis.YP.rotationDegrees(side * 10F * s));
            pose.mulPose(Axis.ZP.rotationDegrees(side * -8F * s));
        }

        pose.translate(-side * 0.45F, 0.5F, 0.75F);
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void punchylite$after(AbstractClientPlayer player, float partialTick, float pitch,
                                  InteractionHand hand, float swing, ItemStack stack, float equip,
                                  PoseStack pose, SubmitNodeCollector collector, int light,
                                  CallbackInfo ci) {
        pose.popPose();
    }
}
