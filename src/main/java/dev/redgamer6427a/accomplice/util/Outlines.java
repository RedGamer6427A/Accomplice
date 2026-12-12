package dev.redgamer6427a.accomplice.util;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.model.RoundPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

public class Outlines {

    public static void shouldOutline(Entity entity, CallbackInfoReturnable<Boolean> cir) {

        LocalPlayer localPlayer = Minecraft.getInstance().player;
        Options options = Minecraft.getInstance().options;

        if (Accomplice.getState() != GameState.PLAYING && Accomplice.getState() != GameState.END) return;

        if (entity.isCurrentlyGlowing()) {
            cir.setReturnValue(true);
            return;
        }

        if ((!localPlayer.isSpectator() && Accomplice.getState() != GameState.END) || !options.keySpectatorOutlines.isDown()) {
            cir.setReturnValue(false);
            return;
        }

        if (entity instanceof Display) {
            if (entity instanceof Display.BlockDisplay bD) {

                if (!Blocks.LIGHTNING_ROD.asList().contains(bD.getBlockState().getBlock())) {
                    cir.setReturnValue(false);

                    return;
                }

                cir.setReturnValue(true);
                return;
            } else if (entity instanceof Display.ItemDisplay iD) {

                if (iD.getItemStack().getItem() == Items.PLAYER_HEAD) {
                    Optional<String> urlOptional = Utilities.getSkinUrl(iD.getItemStack());

                    if (urlOptional.isEmpty()) {
                        return;
                    }

                    String url = urlOptional.get();
                    if (url.equals(
                            "http://textures.minecraft.net/texture/cb9ba97e1448843f5b19b1bc96ca91e65c596548fddffd30ec3c6a09212f7cbf")) {
                        cir.setReturnValue(true);
                        return;
                    }

                } else {
                    cir.setReturnValue(false);
                    return;
                }
            } else {
                cir.setReturnValue(false);

                return;
            }
        }

        if (entity instanceof Player player && !player.isSpectator() && Accomplice.getRoundDataService()
                                                                                  .getPlayers()
                                                                                  .containsKey(
                                                                                          player.getPlainTextName())) {
            cir.setReturnValue(true);
            return;
        }

        if (entity instanceof Mannequin man && Accomplice.getRoundDataService()
                                                         .getPlayers()
                                                         .containsKey(man.getProfile().name().orElse("#"))) {

            if (entity.getPlainTextName().equals("dinnerbone")) { // sinister fix
                cir.setReturnValue(false);
                return;
            }

            cir.setReturnValue(true);
            return;
        }

        cir.setReturnValue(false);

    }

    public static void getTeamColor(Entity entity, CallbackInfoReturnable<Integer> cir) {

        if (entity.isCurrentlyGlowing() || (Accomplice.getState() != GameState.PLAYING && Accomplice.getState() != GameState.END) || Minecraft.getInstance().player == null || (!Minecraft.getInstance().player.isSpectator() && Accomplice.getState() != GameState.END))
            return;


        int teamColor;

        if (entity instanceof Display) {

            if (entity instanceof Display.BlockDisplay bD) {

                if (!Blocks.LIGHTNING_ROD.asList().contains(bD.getBlockState().getBlock())) {
                    return;
                }

                teamColor = MiniUtil.Colors.DETECTIVE.getColor();
            } else if (entity instanceof Display.ItemDisplay iD) {

                if (iD.getItemStack().getItem() == Items.PLAYER_HEAD) {
                    Optional<String> urlOptional = Utilities.getSkinUrl(iD.getItemStack());

                    if (urlOptional.isEmpty()) {
                        return;
                    }

                    String url = urlOptional.get();
                    if (url.equals(
                            "http://textures.minecraft" + ".net/texture" +
                                    "/cb9ba97e1448843f5b19b1bc96ca91e65c596548fddffd30ec3c6a09212f7cbf")) {
                        teamColor = MiniUtil.Colors.TRAITOR.getColor();
                    } else {
                        return;
                    }

                } else {
                    return;
                }
            } else {
                return;
            }
        } else if (entity instanceof Mannequin man) {
            RoundPlayer player;

            player = Accomplice.getRoundDataService().getPlayers().get(man.getProfile().name().orElse("#"));
            if (player == null) return;
            teamColor = player.getRole() != null ? lowerColorDead(player.getRole().intColor()) : lowerColorDead(
                    0xffcccccc);


        } else if (entity instanceof Player) {
            RoundPlayer player;

            player = Accomplice.getRoundDataService().getPlayers().get(MiniUtil.getPlainText(entity.getName()));
            if (player == null) return;
            teamColor = player.getRole() != null ? player.getRole().intColor() : 0xcccccc;


        } else {
            return;
        }


        cir.setReturnValue(teamColor);
    }

    private static int lowerColorDead(int color) {
        return Utilities.adjustColor(color, 0.0f, 0.4f, .5f);
    }


}
