// Verified against: LivingEntityRenderer.java (1.21.11 / 26.2+)
package net.dasik.social.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.dasik.social.api.genetics.DasikAnimalGeneticsAPI;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "scale(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;F)V", at = @At("TAIL"), require = 0)
    private void dasik$applyGeneticsVisualScale(LivingEntity entity, PoseStack poseStack, float partialTickTime, CallbackInfo ci) {
        if (entity != null && DasikAnimalGeneticsAPI.hasGenetics(entity)) {
            var scaleAttr = entity.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
            if (scaleAttr == null) {
                float scale = DasikAnimalGeneticsAPI.getTrait(entity, "size", 1.0f);
                if (scale > 0.0f && Math.abs(scale - 1.0f) > 0.001f) {
                    poseStack.scale(scale, scale, scale);
                }
            }
        }
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"), require = 0)
    private void dasik$extractGeneticsVisualScale(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (entity != null && DasikAnimalGeneticsAPI.hasGenetics(entity)) {
            var scaleAttr = entity.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
            if (scaleAttr == null) {
                float scale = DasikAnimalGeneticsAPI.getTrait(entity, "size", 1.0f);
                if (scale > 0.0f && Math.abs(scale - 1.0f) > 0.001f) {
                    state.scale *= scale;
                }
            }
        }
    }
}
