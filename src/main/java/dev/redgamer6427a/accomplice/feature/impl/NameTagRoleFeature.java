package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.commands.ToggleDebug;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import dev.redgamer6427a.accomplice.util.RoundDataManager;
import dev.redgamer6427a.accomplice.util.RoundPlayer;
import net.minecraft.network.chat.Component;

public class NameTagRoleFeature extends Feature {
    @Override
    public Component onEditNameTag(Component component) {
        if (!Accomplice.isEnabled()) return component;


        if (component == null) return null;

        if (ToggleDebug.isDebugging) {
            return Component.literal(MiniUtil.toMini(component));
        }

        RoundPlayer roundPlayer = RoundDataManager.getCurrent().getPlayers().get(MiniUtil.toMini(component));

        if (roundPlayer != null) {
            if (roundPlayer.getRole() != null) {
                return MiniUtil.fromMini("<" +roundPlayer.getRole().getColor()+">" + roundPlayer.getName());
            }
        }
        return component;
    }
}
