package dev.redgamer6427a.accomplice.util;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.JsonOps;
import dev.redgamer6427a.accomplice.mixin.GuiGraphicsExtractorAccessor;
import dev.redgamer6427a.accomplice.model.MapData;
import dev.redgamer6427a.accomplice.model.RoundPlayer;
import dev.redgamer6427a.accomplice.rendering.HGradientRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.storage.TagValueOutput;
import org.joml.Matrix3x2f;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Utilities {
    private static final int[][] FACES = {{8, 0, 40, 0},  // top
            {8, 8, 40, 8},  // front
            {16, 8, 48, 8}   // side
    };
    private static BiMap<UUID, String> cache = HashBiMap.create();

    /**
     * Capitalizes the first letter of the given string.
     * @param s the given string
     * @return the string with the first letter capitalized.
     */
    public static String properCase(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    public static Optional<String> getSkinUrl(ItemStack stack) {
        ResolvableProfile profile = stack.get(DataComponents.PROFILE);
        if (profile == null) return Optional.empty();

        for (Property prop : profile.partialProfile().properties().get("textures")) {
            String json = new String(
                    Base64.getDecoder().decode(prop.value()),
                    StandardCharsets.UTF_8
            );
            JsonObject skin = JsonParser.parseString(json).getAsJsonObject()
                                        .getAsJsonObject("textures")
                                        .getAsJsonObject("SKIN");
            if (skin != null && skin.has("url")) {
                return Optional.of(skin.get("url").getAsString());
            }
        }
        return Optional.empty();
    }

    public static JsonElement entityToJson(Entity entity) {
        TagValueOutput output = TagValueOutput.createWithContext(
                ProblemReporter.DISCARDING,
                entity.registryAccess()
        );
        entity.save(output);
        CompoundTag tag = output.buildResult();
        return NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE, tag);
    }

    /**
     * A utility method for getting the length of the longest name out of a set of players with a specified font.
     * @param font the specified font.
     * @param players the set of players.
     * @return the length of the longest name.
     */
    public static int getMaxNameWidth(Font font, List<RoundPlayer> players) {
        int widest = 0;
        for (RoundPlayer p : new ArrayList<>(players))
            widest = Math.max(
                    widest, font.width(
                            MiniUtil.fromMini("<head:" + p.getName() + "><b>\u200C\u200C\u200C</b>" + p.getName()))
            );
        return widest;
    }

    /**
     * A utility method for getting the length of the longest string out of a set of maps and an initial value with a
     * specified font.
     * @param font the specified font.
     * @param maps the set of maps.
     * @param init the initial value.
     * @return the length of the longest possible map name or author or the initial value.
     */
    public static int getMaxMapTextWidth(Font font, List<MapData> maps, int init) {
        int widest = init;
        for (MapData map : maps) {
            widest = Math.max(widest, font.width(MiniUtil.fromMini("⏵ " + map.name())));
            widest = Math.max(widest, font.width(MiniUtil.fromMini("by " + map.author())));
        }

        return widest;
    }

    /**
     * Parameterizes a string with {}. Mostly used for readability.
     * @param main the string with {}.
     * @param oList the objects to put in.
     * @return the filled in string.
     */
    public static String parameterize(String main, List<Object> oList) {

        String out = main;
        for (Object o : oList) {
            String oS;
            if (o instanceof String) {
                oS = (String) o;
            } else {
                if (o == null) oS = "null";
                else oS = o.toString();

            }
            out = out.replaceFirst("\\{}", oS);

        }

        return out;
    }

    /**
     * Parameterizes a string with {}. Mostly used for readability.
     * @param main the string with {}.
     * @param oList the objects to put in.
     * @return the filled in string.
     */
    public static String parameterize(String main, Object... oList) {
        return parameterize(main, Arrays.asList(oList));
    }

    /**
     * Adjusts a color by saturation, brightness or opacity.
     * @param color      ARGB color
     * @param desaturate 0.0 = unchanged, 1.0 = fully gray
     * @param darken     0.0 = unchanged, 1.0 = black
     * @param opacity    0.0 = invisible, 1.0 = unchanged
     */
    public static int adjustColor(int color, float desaturate, float darken, float opacity) {
        desaturate = Math.clamp(desaturate, 0f, 1f);
        darken = Math.clamp(darken, 0f, 1f);
        opacity = Math.clamp(opacity, 0f, 1f);

        int a = (color >> 24) & 0xFF;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        float gray = 0.299f * r + 0.587f * g + 0.114f * b;
        float brightness = 1f - darken;

        r = Math.clamp(Math.round((r + (gray - r) * desaturate) * brightness), 0, 255);
        g = Math.clamp(Math.round((g + (gray - g) * desaturate) * brightness), 0, 255);
        b = Math.clamp(Math.round((b + (gray - b) * desaturate) * brightness), 0, 255);
        a = Math.clamp(Math.round(a * opacity), 0, 255);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Lerps a color from 0.0 to 1.0.
     * @param from the color to lerp from
     * @param to the color to lerp to
     * @param t the amount to lerp color 1 to color 2.
     * @return the lerped color.
     */
    public static int lerpColor(int from, int to, float t) {
        t = Math.clamp(t, 0f, 1f);

        int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);

        return (r << 16) | (g << 8) | b;
    }

    /**
     * Fills a horizontal gradient instead of a mojank vertical gradient.
     * @param g the graphics extractor to use.
     * @param x0 the first x
     * @param y0 the first y
     * @param x1 the second x
     * @param y1 the second y
     * @param colorFrom the first color of the gradient
     * @param colorTo the second color of the gradient
     */
    public static void fillGradientHorizontal(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int colorFrom,
                                              int colorTo) {
        ((GuiGraphicsExtractorAccessor) g).getGuiRenderState()
                                          .addGuiElement(
                                                  HGradientRenderState.create(
                                                          new Matrix3x2f(g.pose()), x0, y0, x1, y1, colorFrom, colorTo,
                                                          g.scissorStack.peek()
                                                  ));
    }

    /**
     * Blends two colors.
     * @param base the base color.
     * @param over the color to blend it with.
     * @return the blend of the two colors.
     */
    private static int blend(int base, int over) {
        int a = (over >>> 24) & 0xFF;
        if (a == 0) return base;
        if (a == 255) return over;
        float t = a / 255f;
        int r = Math.round(((base >> 16) & 0xFF) * (1 - t) + ((over >> 16) & 0xFF) * t);
        int g = Math.round(((base >> 8) & 0xFF) * (1 - t) + ((over >> 8) & 0xFF) * t);
        int b = Math.round((base & 0xFF) * (1 - t) + (over & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /**
     * Gets the average color of a head from a NativeImage.
     * @param img the NativeImage to use.
     * @return the average color of the head.
     */
    public static int headColor(NativeImage img) {
        long r = 0, g = 0, b = 0;
        int n = 0;

        for (int[] f : FACES) {
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 8; x++) {
                    int px = blend(img.getPixel(f[0] + x, f[1] + y), img.getPixel(f[2] + x, f[3] + y));
                    r += (px >> 16) & 0xFF;
                    g += (px >> 8) & 0xFF;
                    b += px & 0xFF;
                    n++;
                }
            }
        }
        return 0xFF000000 | ((int) (r / n) << 16) | ((int) (g / n) << 8) | (int) (b / n);
    }

    /**
     * Gets the average color of a head from a ResolvableProfile.
     * @param profile the ResolvableProfile to use.
     * @return the average color of the head.
     */
    public static int skinHeadColor(ResolvableProfile profile) {
        Minecraft mc = Minecraft.getInstance();
        PlayerSkin skin = mc.playerSkinRenderCache().getOrDefault(profile).playerSkin();
        ClientAsset.Texture body = skin.body();

        AbstractTexture tex = mc.getTextureManager().getTexture(body.id());
        if (tex instanceof DynamicTexture dyn) {
            return headColor(dyn.getPixels());
        }
        try (InputStream in = mc.getResourceManager()
                                .getResourceOrThrow(body.texturePath())
                                .open(); NativeImage img = NativeImage.read(in)) {
            return headColor(img);
        } catch (Exception e) {
            return 0xFFFF0000;
        }
    }

    /**
     * Converts an argb integer value to a rgb string.
     * @param argb the input argb integer.
     * @return the output rgb string.
     */
    public static String toRgbHex(int argb) {
        return String.format("%06x", argb & 0xFFFFFF);
    }

    /**
     * Shifts a value in HSV.
     * @param hex the hex input, as a string.
     * @param dh change of hue
     * @param ds change of saturation
     * @param dv change of brightness
     * @return the shifted string.
     */
    public static String shiftHsv(String hex, double dh, double ds, double dv) {
        int rgb = Integer.parseInt(hex.startsWith("#") ? hex.substring(1) : hex, 16);
        double r = ((rgb >> 16) & 0xFF) / 255.0;
        double g = ((rgb >> 8) & 0xFF) / 255.0;
        double b = (rgb & 0xFF) / 255.0;

        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double d = max - min;

        double h;
        if (d == 0) h = 0;
        else if (max == r) h = 60 * (((g - b) / d) % 6);
        else if (max == g) h = 60 * ((b - r) / d + 2);
        else h = 60 * ((r - g) / d + 4);
        if (h < 0) h += 360;
        double s = max == 0 ? 0 : d / max;
        double v = max;

        h = ((h + dh) % 360 + 360) % 360;
        s = Math.clamp(s + ds, 0, 1);
        v = Math.clamp(v + dv, 0, 1);

        double c = v * s;
        double x = c * (1 - Math.abs((h / 60) % 2 - 1));
        double m = v - c;
        double r1, g1, b1;
        switch ((int) (h / 60)) {
            case 0:
                r1 = c;
                g1 = x;
                b1 = 0;
                break;
            case 1:
                r1 = x;
                g1 = c;
                b1 = 0;
                break;
            case 2:
                r1 = 0;
                g1 = c;
                b1 = x;
                break;
            case 3:
                r1 = 0;
                g1 = x;
                b1 = c;
                break;
            case 4:
                r1 = x;
                g1 = 0;
                b1 = c;
                break;
            default:
                r1 = c;
                g1 = 0;
                b1 = x;
                break;
        }

        return String.format(
                "#%02X%02X%02X", Math.round((r1 + m) * 255), Math.round((g1 + m) * 255),
                Math.round((b1 + m) * 255)
        );
    }

}


