#version 150

#moj_import <fog.glsl>

const float RANGE = 4.0;

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec3 field = texture(Sampler0, texCoord0).rgb;
    float distance = max(min(field.r, field.g), min(max(field.r, field.g), field.b)) - 0.5;
    vec2 unitRange = vec2(RANGE) / vec2(textureSize(Sampler0, 0));
    float pixels = max(0.5 * dot(unitRange, vec2(1.0) / fwidth(texCoord0)), 1.0);
    float coverage = clamp(pixels * distance + 0.5, 0.0, 1.0);
    if (coverage < 0.02) discard;
    vec4 color = vec4(vertexColor.rgb, vertexColor.a * coverage) * ColorModulator;
    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}
