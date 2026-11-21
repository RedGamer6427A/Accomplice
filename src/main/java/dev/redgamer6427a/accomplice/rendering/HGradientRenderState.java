package dev.redgamer6427a.accomplice.rendering;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record HGradientRenderState(Matrix3x2f pose, int x0, int y0, int x1, int y1, int colLeft, int colRight,
                                   @Nullable ScreenRectangle scissorArea,
                                   @Nullable ScreenRectangle bounds) implements GuiElementRenderState {

    public static HGradientRenderState create(Matrix3x2f pose, int x0, int y0, int x1, int y1, int colLeft,
                                              int colRight, @Nullable ScreenRectangle scissor) {
        ScreenRectangle b = new ScreenRectangle(x0, y0, x1 - x0, y1 - y0).transformMaxBounds(pose);
        return new HGradientRenderState(
                new Matrix3x2f(pose), x0, y0, x1, y1, colLeft, colRight, scissor,
                                        scissor != null ? scissor.intersection(b) : b
        );
    }

    @Override
    public void buildVertices(VertexConsumer c) {
        c.addVertexWith2DPose(pose, x0, y0).setColor(colLeft);
        c.addVertexWith2DPose(pose, x0, y1).setColor(colLeft);
        c.addVertexWith2DPose(pose, x1, y1).setColor(colRight);
        c.addVertexWith2DPose(pose, x1, y0).setColor(colRight);
    }

    @Override
    public @NonNull RenderPipeline pipeline() {
        return RenderPipelines.GUI;
    }

    @Override
    public @NonNull TextureSetup textureSetup() {
        return TextureSetup.noTexture();
    }
}