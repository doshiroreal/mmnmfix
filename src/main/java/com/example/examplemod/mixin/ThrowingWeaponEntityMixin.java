package com.example.examplemod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Crash being fixed:
 *   EncoderException: Empty ItemStack not allowed
 *   at ThrowingWeaponEntity.writeSpawnData(ThrowingWeaponEntity.java:190)
 *
 * When a thrown weapon has lost its item, Mine Mine no Mi still tries to send
 * that empty item to the client, and Minecraft refuses. Here we swap any empty
 * item for a placeholder (an iron sword) just for that packet, so the entity
 * can be sent and the world keeps running.
 *
 * Two versions of the same patch exist because the call can be compiled
 * against either interface; whichever matches is used, the other is skipped.
 */
@Pseudo
@Mixin(targets = "xyz.pixelatedw.mineminenomi.entities.projectiles.ThrowingWeaponEntity")
public abstract class ThrowingWeaponEntityMixin {

    @Unique
    private static Object mmnmfix$replaceEmpty(Object value) {
        if (value instanceof ItemStack stack && stack.isEmpty()) {
            return new ItemStack(Items.IRON_SWORD);
        }
        return value;
    }

    @SuppressWarnings("rawtypes")
    @WrapOperation(
            method = "writeSpawnData",
            require = 0,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/codec/StreamCodec;encode(Ljava/lang/Object;Ljava/lang/Object;)V"))
    private void mmnmfix$safeEncodeCodec(StreamCodec codec, Object buffer, Object value, Operation<Void> original) {
        original.call(codec, buffer, mmnmfix$replaceEmpty(value));
    }

    @SuppressWarnings("rawtypes")
    @WrapOperation(
            method = "writeSpawnData",
            require = 0,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/codec/StreamEncoder;encode(Ljava/lang/Object;Ljava/lang/Object;)V"))
    private void mmnmfix$safeEncodeEncoder(StreamEncoder encoder, Object buffer, Object value, Operation<Void> original) {
        original.call(encoder, buffer, mmnmfix$replaceEmpty(value));
    }
}
