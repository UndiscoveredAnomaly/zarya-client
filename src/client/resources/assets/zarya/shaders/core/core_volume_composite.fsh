#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

uniform vec2 Proj2;

in vec2 texCoord;

out vec4 fragColor;

float linearDepth(float depth) {
    return depth >= 1.0 ? 1.0e6 : Proj2.y / (depth * 2.0 - 1.0 + Proj2.x);
}

void main() {
    ivec2 fullSize = textureSize(Sampler1, 0);
    ivec2 lowSize = textureSize(Sampler0, 0);
    float depth = texelFetch(Sampler1, clamp(ivec2(texCoord * vec2(fullSize)), ivec2(0), fullSize - 1), 0).r;
    if (depth >= 1.0) discard;
    float z = linearDepth(depth);

    vec2 f = texCoord * vec2(lowSize) - 0.5;
    ivec2 base = ivec2(floor(f));
    vec2 frac = f - vec2(base);

    vec3 sum = vec3(0.0);
    float total = 0.0;
    for (int k = 0; k < 4; k++) {
        ivec2 offset = ivec2(k & 1, k >> 1);
        ivec2 texel = clamp(base + offset, ivec2(0), lowSize - 1);
        vec2 bilinear = mix(vec2(1.0) - frac, frac, vec2(offset));

        vec2 centre = (vec2(texel) + 0.5) / vec2(lowSize);
        ivec2 sampled = clamp(ivec2(centre * vec2(fullSize)), ivec2(0), fullSize - 1);
        float zk = linearDepth(texelFetch(Sampler1, sampled, 0).r);
        float similar = exp(-40.0 * abs(zk - z) / z);
        float w = bilinear.x * bilinear.y * (1.0e-5 + similar);
        sum += texelFetch(Sampler0, texel, 0).rgb * w;
        total += w;
    }
    fragColor = vec4(sum / total, 1.0);
}
