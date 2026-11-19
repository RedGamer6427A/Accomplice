package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import lombok.Getter;
import lombok.Setter;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

public class TeleporterWaypointFeature extends Feature {

    @Setter
    @Getter
    private static Position teleporterPos;

    private static final int STROKE = 0xFF2EE6C8;
    private static final int FILL   = 0x592EE6C8;
    private static final float STROKE_WIDTH = 2f;
    private static final double OFFSET = 0.002;
    private static final int DIM_STROKE = 0xFF14665A;
    private static final int DIM_FILL   = 0x2614665A;
    @Override
    public void init() {
        LevelExtractionEvents.END_EXTRACTION.register(this::extract);
    }

    @Override
    public void onInteract(InteractionHand hand) {
        if (!Accomplice.isEnabled() || Minecraft.getInstance().player == null) return;

        ItemStack item = Minecraft.getInstance().player.getItemBySlot(hand.asEquipmentSlot());

        if (item.is(Items.ENDER_EYE)) {
            if (item.hasFoil()) {
                teleporterPos = null;


            } else {
                teleporterPos = Minecraft.getInstance().player.position();
            }
        }
    }

    @Override
    public void onReceiveChat(Component message) {
        if (!Accomplice.isEnabled()) return;
        if (message.getString().equals("! You must be standing on the ground to set the teleport point!")) teleporterPos = null;

    }

    private void extract(LevelExtractionContext context) {
        Position p = teleporterPos;
        if (!Accomplice.isEnabled() || p == null) return;

        BlockPos below = BlockPos.containing(p.x(), p.y() - 1.0E-4, p.z());
        double x = below.getX();
        double y = p.y();
        double z = below.getZ();


        AABB top = new AABB(
                x,     y,          z,
                x + 1, y+ OFFSET, z + 1);

        Gizmos.cuboid(top, GizmoStyle.strokeAndFill(DIM_STROKE, STROKE_WIDTH, DIM_FILL))
              .setAlwaysOnTop();

        Gizmos.cuboid(top, GizmoStyle.strokeAndFill(STROKE, STROKE_WIDTH, FILL));
    }
}