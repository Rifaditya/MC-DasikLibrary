// Verified against: LivingEntity.java (1.21.11)
package net.dasik.social.mixin;

import net.dasik.social.api.genetics.EntityGenetics;
import net.dasik.social.api.genetics.GeneticsHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityGeneticsMixin implements GeneticsHolder {
    @Unique
    private static final String DASIK$STORAGE_KEY = "dasik_library:genetics";

    @Unique
    private EntityGenetics dasik$genetics = EntityGenetics.DEFAULT;

    @Override
    public EntityGenetics dasik$getGenetics() {
        return this.dasik$genetics != null ? this.dasik$genetics : EntityGenetics.DEFAULT;
    }

    @Override
    public void dasik$setGenetics(EntityGenetics genetics) {
        this.dasik$genetics = genetics != null ? genetics : EntityGenetics.DEFAULT;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void dasik$saveGenetics(ValueOutput output, CallbackInfo ci) {
        if (this.dasik$genetics != null && this.dasik$genetics.traitsRolled()) {
            output.store(DASIK$STORAGE_KEY, EntityGenetics.CODEC, this.dasik$genetics);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void dasik$loadGenetics(ValueInput input, CallbackInfo ci) {
        input.read(DASIK$STORAGE_KEY, EntityGenetics.CODEC).ifPresent(genetics -> {
            this.dasik$genetics = genetics;
        });
    }
}
