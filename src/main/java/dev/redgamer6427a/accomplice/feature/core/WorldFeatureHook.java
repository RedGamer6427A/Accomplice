package dev.redgamer6427a.accomplice.feature.core;

import dev.redgamer6427a.accomplice.Accomplice;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

public class WorldFeatureHook {

    public static void init() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player
                    && hand == InteractionHand.MAIN_HAND) {
                Accomplice.getFeaturesService().getFeatures().stream().filter(Feature::shouldRun).forEach(feature -> feature.onInteract(hand));
            }
            return InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (level.isClientSide()
                    && player == Minecraft.getInstance().player
                    && hand == InteractionHand.MAIN_HAND) {
                BlockPos pos = hit.getBlockPos();
                Direction face = hit.getDirection(); // clicked face
                // your code
                Accomplice.getFeaturesService().getFeatures().stream().filter(Feature::shouldRun).forEach(feature -> feature.onRightClickBlock(hand, pos, face, hit));

            }
            return InteractionResult.PASS; // SUCCESS/FAIL to cancel
        });
    }

}
