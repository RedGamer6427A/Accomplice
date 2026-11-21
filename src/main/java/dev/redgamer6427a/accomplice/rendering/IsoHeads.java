package dev.redgamer6427a.accomplice.rendering;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ResolvableProfile;
import org.joml.Matrix3x2f;

// i

public final class IsoHeads {
    private static final int S = 8;            // edge length: the only size knob

    private static final float COL;            // hex column step
    private static final float ROW;            // row step
    private static final Matrix3x2f TOP, FRONT, SIDE;

    static {
        COL = Math.round(Math.sqrt(3.0) * S * 64.0) / 64.0f;
        ROW = 1.5f * S;
        float a = COL / 16f;   // screen x per local px along an iso axis
        float b = S / 16f;     // screen y per local px along an iso axis
        float h = S / 8f;      // screen y per local px down the vertical edge
        TOP   = new Matrix3x2f(a,  b, -a, b, COL / 2f, 0);
        FRONT = new Matrix3x2f(a,  b,  0, h, 0,        S / 2f);
        SIDE  = new Matrix3x2f(a, -b,  0, h, COL / 2f, S);
    }


    private static final int LIT_TOP = 255, LIT_FRONT = 204, LIT_SIDE = 153;

    public static void drawHead(GuiGraphicsExtractor g, ResolvableProfile profile,
                                int x0, int y0, int x1, int y1, float desaturate) {
        Identifier skin = skinOf(profile);
        int amt = Math.round(Math.clamp(desaturate, 0f, 1f) * 255f);
        int cTop   = color(amt, LIT_TOP);
        int cFront = color(amt, LIT_FRONT);
        int cSide  = color(amt, LIT_SIDE);

        int rows = (int) Math.ceil((y1 - y0) / ROW) + 3;
        int cols = (int) Math.ceil((x1 - x0) / COL) + 2;

        g.enableScissor(x0, y0, x1, y1);
        try {
            for (int row = -1; row < rows; row++) {
                float off = (row & 1) == 0 ? 0f : COL / 2f;
                for (int col = -1; col < cols; col++) {
                    float cx = x0 + col * COL + off;
                    float cy = y0 + row * ROW;
                    face(g, skin, TOP,   cx, cy,  8, 0, cTop);
                    face(g, skin, FRONT, cx, cy,  8, 8, cFront);
                    face(g, skin, SIDE,  cx, cy, 16, 8, cSide);
                }
            }
        } finally {
            g.disableScissor();
        }
    }

    private static int color(int amt, int bright) {
        return (0xFF << 24) | (amt << 16) | (bright << 8);
    }
    private static final int HAT_DU = 32;
    private static void face(GuiGraphicsExtractor g, Identifier skin, Matrix3x2f m,
                             float cx, float cy, int u, int v, int color) {
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate(cx, cy);
        pose.mul(m);
        g.blit(HeadPipelines.DESATURATE, skin, 0, 0, (float) u, (float) v, 8, 8, 8, 8, 64, 64, color);
        g.blit(HeadPipelines.DESATURATE, skin, 0, 0, (float) (u + HAT_DU), (float) v, 8, 8, 8, 8, 64, 64, color);
        pose.popMatrix();
    }

    private static Identifier skinOf(ResolvableProfile profile) {
        var info = Minecraft.getInstance().playerSkinRenderCache().getOrDefault(profile);
        return info.playerSkin().body().texturePath();
    }
}