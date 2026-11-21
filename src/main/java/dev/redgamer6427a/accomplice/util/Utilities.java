package dev.redgamer6427a.accomplice.util;

import com.mojang.blaze3d.platform.NativeImage;
import dev.redgamer6427a.accomplice.mixin.GuiGraphicsExtractorAccessor;
import dev.redgamer6427a.accomplice.model.MapData;
import dev.redgamer6427a.accomplice.model.RoundPlayer;
import dev.redgamer6427a.accomplice.rendering.HGradientRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.joml.Matrix3x2f;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

public class Utilities {
    private static final int[][] FACES = {{8, 0, 40, 0},  // top
            {8, 8, 40, 8},  // front
            {16, 8, 48, 8}   // side
    };

    public static String properCase(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    public static int getMaxNameWidth(Font font, List<RoundPlayer> players) {
        int widest = 0;
        for (RoundPlayer p : players)
            widest = Math.max(
                    widest, font.width(
                            MiniUtil.fromMini("<head:" + p.getName() + "><b>\u200C\u200C\u200C</b>" + p.getName()))
            );
        return widest;
    }

    public static int getMaxMapTextWidth(Font font, List<MapData> maps, int init) {
        int widest = init;
        for (MapData map : maps) {
            widest = Math.max(widest, font.width(MiniUtil.fromMini("⏵ " + map.name())));
            widest = Math.max(widest, font.width(MiniUtil.fromMini("by " + map.author())));
        }

        return widest;
    }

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

    public static String parameterize(String main, Object... oList) {
        return parameterize(main, Arrays.asList(oList));
    }


        /**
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

    private static int clamp(int v) {
        return Math.clamp(v, 0, 255);
    }

    public static int lerpColor(int from, int to, float t) {
        t = Math.clamp(t, 0f, 1f);

        int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);

        return (r << 16) | (g << 8) | b;
    }

    public static void fillGradientHorizontal(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int colorFrom,
                                              int colorTo) {
        ((GuiGraphicsExtractorAccessor) g).getGuiRenderState()
                                          .addGuiElement(
                                                  HGradientRenderState.create(
                                                          new Matrix3x2f(g.pose()), x1, y1, x2, y2, colorFrom, colorTo,
                                                          g.scissorStack.peek()
                                                  ));
    }

    public static void desaturate(GuiGraphicsExtractor graphics,
                                  int x0, int y0, int x1, int y1, float amount) {
        int alpha = Math.round(Math.clamp(amount, 0f, 1f) * 255f);
        if (alpha == 0) return;

        graphics.nextStratum();
        graphics.fill(x0, y0, x1, y1, (alpha << 24) | 0x808080);
    }

    public static int[] getHeadPixels(PlayerSkin skin) {
        TextureManager tm = Minecraft.getInstance().getTextureManager();
        AbstractTexture tex = tm.getTexture(skin.body().id());

        if (!(tex instanceof DynamicTexture dyn)) return null;
        NativeImage img = dyn.getPixels();

        int[] out = new int[64];
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                int base = img.getPixel(8 + x, 8 + y);
                int hat = img.getPixel(40 + x, 8 + y);
                out[y * 8 + x] = blend(base, hat);
            }
        }
        return out;
    }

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

    public static int skinHeadColor(PlayerSkin skin) {
        Minecraft mc = Minecraft.getInstance();
        ClientAsset.Texture body = skin.body();

        AbstractTexture tex = mc.getTextureManager().getTexture(body.id());
        if (tex instanceof DynamicTexture dyn) {
            return headColor(dyn.getPixels());
        }
        try (InputStream in = mc.getResourceManager()
                                .getResourceOrThrow(body.texturePath())
                                .open(); NativeImage img = NativeImage.read(in)) {
            return headColor(img);
        } catch (IOException e) {
            return 0xFFFFFFFF;
        }
    }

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

    public static String toRgbHex(int argb) {
        return String.format("%06x", argb & 0xFFFFFF);
    }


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


