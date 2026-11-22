package dev.redgamer6427a.accomplice.feature.impl;

import com.mojang.blaze3d.platform.InputConstants;
import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.screen.VotingScreen;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.model.MapData;
import dev.redgamer6427a.accomplice.util.Messages;
import lombok.Getter;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class VotingMenuFeature extends Feature {

    @Getter
    private static boolean isEnabled = false;
    private static boolean isVoting = false;
    @Getter
    private static KeyMapping toggleKey;




    private static boolean wasDown = false;
    public void initHud() {


        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.accomplice.toggle_voting_menu",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_F,
                getKeyMapCategory()
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            boolean down = toggleKey.isDown();
            if (!wasDown && down) {
                if (!isVoting || client.player == null) return;
                System.out.println("A");
                toggle();
            }
            wasDown = down;

        });
    }

    private void toggle () {
        if (!isEnabled) {
            enable();
        } else {
            disable();
        }
    }

    public static void enable () {
        isEnabled = true;
        Minecraft.getInstance().gui.setScreen(new VotingScreen());
    }

    public static void disable () {
        wasDown = true;
        isEnabled = false;
        Minecraft.getInstance().gui.setScreen(null);
    }

    @Override
    public void stateChange(GameState oldState, GameState newState) {

        if (isVoting && newState != GameState.END) {
            disable();
            isVoting = false;
            Messages.displayDebugMessage("Voting Menu Disabled");
        } else if (!isVoting && newState == GameState.END) {
//            enable();
            isVoting = true;
            Messages.displayDebugMessage("Voting Menu Enabled");
        }
    }

    @Getter
    private static List<MapData> data = new ArrayList<>();

    @Override
    protected Set<GameState> enabledIn() {
        return Set.of(GameState.END);
    }

    @Override
    public void tick(long ticks) {


        if (Minecraft.getInstance().player == null ) return;

        List<ItemStack> items = Minecraft.getInstance().player.inventoryMenu.getItems();
//        System.out.println("-- SPAMMY --");
        int i = 0;
        //if (true) {
            data = new ArrayList<>();
            for (ItemStack item : items) {

//                         System.out.println(i +": "+ item.typeHolder().getRegisteredName());
                i++;

                if (i > 20 && i <= 25) {
                    MapData map = parseMapItem(item, i);
                    if (map != null) {
                        data.add(map);
                    }
                }

            }
     //   }

        if (spamCD > 0) spamCD--;

    }

    /**
     * Parses an item to extract its Map Data
     * @param itemStack the item to parse
     * @return the MapData if it was successfully parsed or null if it wasn't
     */
    private static MapData parseMapItem(ItemStack itemStack, int slot) {

        if (itemStack == null) {
            return null;
        }

        ItemLore itemLore = itemStack.get(DataComponents.LORE);
        if (itemLore == null) {
            return null;
        }

        List<Component> lore = itemLore.lines();

        if (lore.size() < 3) {
            return null;
        }

        itemStack = itemStack.copy();
        boolean selected = itemStack.getDamageValue() > 0;

        if (itemStack.getCustomName() == null) return null;

        String name = itemStack.getCustomName().getString();
        ResolvableProfile skin = itemStack.get(DataComponents.PROFILE);
        String author = lore.get(0).getString().replaceFirst("└ By: ", "");
        Matcher m = Pattern.compile("^\\d+").matcher(lore.get(1).getString());
        int voteCount = m.find() ? Integer.parseInt(m.group()) : -1;

        boolean mapToken = lore.get(2).getString().equals("⧈ This map was selected");


        return new MapData(name, skin, mapToken, selected, author, voteCount, slot);

    }

    private static int spamCD = 0;

    public static void changeMapVote(int slot) {
        if (spamCD >= 300) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || Accomplice.getState() != GameState.END) return;

//        MultiPlayerGameMode gm = mc.gameMode;
//
//        if (gm == null) return;

//        AbstractContainerMenu menu = player.containerMenu; // inventory menu if no screen open
//        int containerId = menu.containerId;

        // left click
        player.connection.sendChat("@votemap "+(slot-20));
//        gm.handleContainerInput(containerId, slot-1, 0, ContainerInput.PICKUP, player);
//
        spamCD += 50;

//        for (MapData mapData : data) {
//            if (mapData.slot() == slot) {
//                if (mapData.selected) {
//                    mapData.selected = false;
//                    mapData.voteCount = mapData.voteCount() -1;
//                } else {
//                    mapData.selected = true;
//                    mapData.voteCount = mapData.voteCount() +1;
//                }
//            }
//        }

    }

    public static String formatMapName(MapData mapData) {
        return mapData.name().replace("[TEST]", "<blue>[TEST]");
    }

}
