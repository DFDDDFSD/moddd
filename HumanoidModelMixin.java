package ru.punchylite.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.punchylite.Curves;

/** Ходьба, бег, дыхание и удары игрока (и других гуманоидов) со стороны. */
@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
            at = @At("TAIL"))
    private void punchylite$animate(HumanoidRenderState state, CallbackInfo ci) {
        if (state.isPassenger || state.isFallFlying || state.swimAmount > 0F) return;

        float amp = Math.min(state.walkAnimationSpeed, 1F);
        float phase = state.walkAnimationPos * 0.6662F;

        // Дыхание на месте
        float breath = (float) Math.sin(state.ageInTicks * 0.08F) * (1F - amp);
        rightArm.zRot += 0.03F * breath;
        leftArm.zRot -= 0.03F * breath;

        if (amp > 0.01F) {
            float sin = (float) Math.sin(phase);
            float cos = (float) Math.cos(phase);

            // Корпус подпрыгивает на каждом шаге и чуть поворачивается
            float bob = -Math.abs(sin) * 0.9F * amp;
            head.y += bob;
            body.y += bob;
            rightArm.y += bob;
            leftArm.y += bob;
            body.yRot += cos * 0.10F * amp;
            head.zRot += sin * 0.03F * amp;

            // Руки слегка расходятся в стороны при беге
            rightArm.zRot += 0.12F * amp * amp;
            leftArm.zRot -= 0.12F * amp * amp;

            // Нога приподнимается, когда идёт вперёд
            rightLeg.y -= Math.max(0F, sin) * 1.2F * amp;
            leftLeg.y -= Math.max(0F, -sin) * 1.2F * amp;
        }

        float t = state.attackTime;
        if (t > 0F) {
            boolean right = state.mainArm == HumanoidArm.RIGHT;
            float side = right ? 1F : -1F;
            ModelPart main = right ? rightArm : leftArm;
            ModelPart off = right ? leftArm : rightArm;
            float w = Curves.windup(t);
            float s = Curves.strike(t);

            main.xRot += -0.9F * w - 0.35F * s;
            main.zRot += side * (0.25F * w - 0.15F * s);
            off.xRot += 0.35F * s;
            body.yRot += side * (0.20F * w - 0.25F * s);
            head.xRot += 0.06F * s;
        }
    }
}
