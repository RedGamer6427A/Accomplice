package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.rendering.WaypointRenderer;
import lombok.Getter;
import lombok.Setter;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;

public class TeleporterWaypointFeature extends Feature {

    @Setter
    @Getter
    private static Position teleporterPos;

    @Override
    public void init() {
        LevelExtractionEvents.END_EXTRACTION.register(this::extract);
    }

    @Override
    public void onInteract(InteractionHand hand) {
        if (Minecraft.getInstance().player == null) return;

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
        if (message.getString().equals("! You must be standing on the ground to set the teleport point!")) teleporterPos = null;
    }

    @Override
    protected Set<GameState> enabledIn() {
        return Set.of(GameState.PLAYING);
    }

    private void extract(LevelExtractionContext context) {
        Position p = teleporterPos;
        if (!Accomplice.isEnabled() || p == null) return;

        BlockPos below = BlockPos.containing(p.x(), p.y() - 1.0E-4, p.z());
        double x = below.getX();
        double y = p.y();
        double z = below.getZ();

        WaypointRenderer.renderWaypoint(x, y, z, 0xFF2EE6C8, 0x592EE6C8, 0xFF14665A, 0x2614665A);
    }
}