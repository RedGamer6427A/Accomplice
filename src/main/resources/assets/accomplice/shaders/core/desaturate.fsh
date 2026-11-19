#version 450

#include <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec2 texCoord0;
layout(location = 1) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 tex = texture(Sampler0, texCoord0);
    if (tex.a * vertexColor.a == 0.0) discard;
    float luma = dot(tex.rgb, vec3(0.299, 0.587, 0.114));
    vec3 rgb = mix(tex.rgb, vec3(luma), vertexColor.r) * vertexColor.g;
    fragColor = vec4(rgb, tex.a * vertexColor.a) * ColorModulator;
}