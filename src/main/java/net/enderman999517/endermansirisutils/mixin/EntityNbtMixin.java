package net.enderman999517.endermansirisutils.mixin;

import net.enderman999517.endermansirisutils.EndermansIrisUtils;
import net.enderman999517.endermansirisutils.IrisUtilsEntityData;
import net.enderman999517.endermansirisutils.networking.IrisUtilsSync;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(Entity.class)
public abstract class EntityNbtMixin implements IrisUtilsEntityData {
    Entity entity = (Entity)(Object)this;

    @Unique
    private String currentAppliedShader = EndermansIrisUtils.fallbackShader;
    @Unique
    private String previousShader = EndermansIrisUtils.fallbackShader;
    @Unique
    private boolean shouldUpdateShader = false;

    @Inject(method = "writeNbt(Lnet/minecraft/nbt/NbtCompound;)Lnet/minecraft/nbt/NbtCompound;", at = @At("RETURN"))
    private void writeModData(NbtCompound nbt, CallbackInfoReturnable<CallbackInfo> cir) {
        if (entity instanceof PlayerEntity) {
            if (currentAppliedShader != null) {
                nbt.putString("currentAppliedShader", currentAppliedShader);
            }
            if (previousShader != null) {
                nbt.putString("previousShader", previousShader);
            }
            nbt.putBoolean("shouldUpdateShader", shouldUpdateShader);
        }
    }

    @Inject(method = "readNbt(Lnet/minecraft/nbt/NbtCompound;)V", at = @At("RETURN"))
    private void readModData(NbtCompound nbt, CallbackInfo ci) {
        if (nbt.contains("currentAppliedShader")) {
            currentAppliedShader = nbt.getString("currentAppliedShader");
        }
        if (nbt.contains("previousShader")) {
            previousShader = nbt.getString("previousShader");
        }
        if (nbt.contains("shouldUpdateShader")) {
            shouldUpdateShader = nbt.getBoolean("shouldUpdateShader");
        }
    }

    @Override
    public String getCurrentAppliedShader() {
        return currentAppliedShader;
    }

    @Override
    public void setCurrentAppliedShader(String currentAppliedShader) {
        if (!Objects.equals(this.currentAppliedShader, currentAppliedShader)) {
            this.currentAppliedShader = currentAppliedShader;

            if (!entity.getWorld().isClient) {
                IrisUtilsSync.S2CSyncCurrentAppliedShaderFlag(entity, currentAppliedShader, false);
            } else {
                IrisUtilsSync.C2SSyncCurrentAppliedShaderFlag(entity, ((ClientPlayerEntity) entity), currentAppliedShader);
            }
        }
    }

    @Override
    public String getPreviousShader() {
        return previousShader;
    }

    @Override
    public void setPreviousShader(String previousShader) {
        if (!Objects.equals(this.previousShader, previousShader)) {
            this.previousShader = previousShader;

            if (!entity.getWorld().isClient) {
                IrisUtilsSync.S2CSyncPreviousShaderFlag(entity, previousShader, false);
            } else {
                IrisUtilsSync.C2SSyncPreviousShaderFlag(entity, ((ClientPlayerEntity) entity), previousShader);
            }
        }
    }

    @Override
    public boolean getShouldUpdateShader() {
        return shouldUpdateShader;
    }

    @Override
    public void setShouldUpdateShader(boolean shouldUpdateShader) {
        if (!Objects.equals(this.shouldUpdateShader, shouldUpdateShader)) {
            this.shouldUpdateShader = shouldUpdateShader;

            if (!entity.getWorld().isClient) {
                IrisUtilsSync.S2CSyncShouldUpdateShaderFlag(entity, shouldUpdateShader);
            } else {
                IrisUtilsSync.C2SSyncShouldUpdateShaderFlag(entity, shouldUpdateShader);
            }
        }
    }
}
