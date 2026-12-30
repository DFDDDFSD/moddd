package ru.punchylite.mixin;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Походка четвероногих: коровы, свиньи, овцы и другие. */
@Mixin(QuadrupedModel.class)
public class QuadrupedModelMixin {
    @Shadow @Final protected ModelPart head;
    @Shadow @Final protected ModelPart body;
    @Shadow @Final protected ModelPart rightHindLeg;
    @Shadow @Final protected ModelPart leftHindLeg;
    @Shadow @Final protected ModelPart rightFrontLeg;
    @Shadow @Final protected ModelPart leftFrontLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)V",
            at = @At("TAIL"))
    private void punchylite$animate(LivingEntityRenderState state, CallbackInfo ci) {
        float amp = Math.min(state.walkAnimationSpeed, 1F);
        if (amp <= 0.01F) {
            head.xRot += (float) Math.sin(state.ageInTicks * 0.06F) * 0.04F;
            return;
        }
        float phase = state.walkAnimationPos * 0.6662F;
        float sin = (float) Math.sin(phase);
        float cos = (float) Math.cos(phase);

        // Туловище и голова качаются в такт шагам
        float bob = -Math.abs(sin) * 0.7F * amp;
        body.y += bob;
        head.y += bob;
        body.yRot += cos * 0.05F * amp;
        head.xRot += (float) Math.sin(phase * 2F) * 0.08F * amp;

        // Диагональные пары ног поднимаются по очереди
        float a = Math.max(0F, sin) * 1.5F * amp;
        float b = Math.max(0F, -sin) * 1.5F * amp;
        rightHindLeg.y -= a;
        leftFrontLeg.y -= a;
        leftHindLeg.y -= b;
        rightFrontLeg.y -= b;
    }
}
