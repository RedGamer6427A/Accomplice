package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import lombok.Getter;
import lombok.Setter;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class TNTWaypointFeature extends Feature {

    @Setter
    @Getter
    private static Vec3 tntPos;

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
    public void onRightClickBlock(InteractionHand hand, BlockPos pos, Direction face, BlockHitResult hit) {
        if (!Accomplice.isEnabled() || Minecraft.getInstance().player == null) return;

        ItemStack item = Minecraft.getInstance().player.getItemBySlot(hand.asEquipmentSlot());

        if (item.is(Items.TNT)) {
            tntPos = hit.getLocation();

        }
    }


    private void extract(LevelExtractionContext context) {
        Vec3 p = tntPos;
        if (!Accomplice.isEnabled() || p == null) return;

        BlockPos blockPos = BlockPos.containing(p.x(), p.y() - 1.0E-4, p.z());

        double x = blockPos.getX();
        double y = p.y();
        double z = blockPos.getZ();
        AABB top = new AABB(
                x,     y,          z,
                x + 1, y+ OFFSET, z + 1);


        Gizmos.cuboid(top, GizmoStyle.strokeAndFill(DIM_STROKE, STROKE_WIDTH, DIM_FILL))
              .setAlwaysOnTop();

        Gizmos.cuboid(top, GizmoStyle.strokeAndFill(STROKE, STROKE_WIDTH, FILL));
    }


    @Override
    public void onActionBar(Component message) {
        if (!Accomplice.isEnabled()) return;

        if (MiniUtil.toMini(message).equals("<red>Your TNT can't fit there!")) {
            tntPos = null;
        }

    }
}