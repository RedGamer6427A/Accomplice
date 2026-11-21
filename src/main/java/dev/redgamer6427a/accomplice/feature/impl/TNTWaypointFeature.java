package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.rendering.WaypointRenderer;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import lombok.Getter;
import lombok.Setter;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class TNTWaypointFeature extends Feature {

    @Setter
    @Getter
    private static Vec3 tntPos;

    @Override
    public void init() {
        LevelExtractionEvents.END_EXTRACTION.register(this::extract);
    }

    @Override
    public void onRightClickBlock(InteractionHand hand, BlockPos pos, Direction face, BlockHitResult hit) {
        if (Minecraft.getInstance().player == null) return;

        ItemStack item = Minecraft.getInstance().player.getItemBySlot(hand.asEquipmentSlot());

        if (item.is(Items.TNT)) {
            tntPos = hit.getLocation();

        }
    }
    @Override
    protected Set<GameState> enabledIn() {
        return Set.of(GameState.PLAYING);
    }


    private void extract(LevelExtractionContext context) {
        Vec3 p = tntPos;
        if (p == null) return;

        BlockPos blockPos = BlockPos.containing(p.x(), p.y() - 1.0E-4, p.z());

        double x = blockPos.getX();
        double y = p.y();
        double z = blockPos.getZ();
        WaypointRenderer.renderWaypoint(x, y, z, 0xFFE62E2E, 0x59E62E2E, 0xFF661414, 0x26661414);
    }


    @Override
    public void onActionBar(Component message) {

        if (MiniUtil.toMini(message).equals("<red>Your TNT can't fit there!")) {
            tntPos = null;
        }

    }
}