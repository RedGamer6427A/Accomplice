package dev.redgamer6427a.accomplice.rendering;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class HeadPipelines {
    public static final RenderPipeline DESATURATE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("accomplice", "pipeline/desaturate"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("accomplice", "core/desaturate"))
            .build());

    @SuppressWarnings({"unused", "EmptyMethod"})
    public static void init() {}
}