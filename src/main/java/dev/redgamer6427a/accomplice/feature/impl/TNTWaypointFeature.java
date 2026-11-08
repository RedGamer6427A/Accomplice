package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.util.Messages;
import lombok.Getter;
import lombok.Setter;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

public class TNTWaypointFeature extends Feature {

    @Setter
    @Getter
    private static Vec3i tntPos;

    private static final int STROKE = 0xFFE62E2E;
    private static final int FILL   = 0x59E62E2E;
    private static final float STROKE_WIDTH = 2f;
    private static final double OFFSET = 0.002;
    private static final int DIM_STROKE = 0xFF661414;
    private static final int DIM_FILL   = 0x26661414;

    @Override
    public void init() {
        LevelExtractionEvents.END_EXTRACTION.register(this::extract);
    }

    @Override
    public void onRightClickBlock(InteractionHand hand, BlockPos pos, Direction face) {
        if (!Accomplice.isEnabled() || Minecraft.getInstance().player == null) return;

        ItemStack item = Minecraft.getInstance().player.getItemBySlot(hand.asEquipmentSlot());

        if (item.is(Items.PLAYER_HEAD) && item.getCustomName().getString().equals("TNT")) {
            Messages.displayInfoMessage("a");
            tntPos = pos;
        }
    }

    private void extract(LevelExtractionContext context) {
        Vec3i p = tntPos;
        if (!Accomplice.isEnabled() || p == null) return;

        BlockPos below = BlockPos.containing(p.getX(), p.getY(), p.getZ());

        AABB top = new AABB(
                below.getX(),     below.getY() + 1,          below.getZ(),
                below.getX() + 1, below.getY() + 1 + OFFSET, below.getZ() + 1);

        Gizmos.cuboid(top, GizmoStyle.strokeAndFill(DIM_STROKE, STROKE_WIDTH, DIM_FILL))
              .setAlwaysOnTop();

        Gizmos.cuboid(top, GizmoStyle.strokeAndFill(STROKE, STROKE_WIDTH, FILL));
    }

    // TODO: add the tnt actionbar detector 3000 ultra pro max
}