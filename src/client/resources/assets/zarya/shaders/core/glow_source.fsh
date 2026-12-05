#version 150

uniform sampler2D Sampler1;
uniform mat4 ProjMat;
uniform float DepthTest;
uniform float Margin;

in vec4 vertexColor;

out vec4 fragColor;

float distanceOf(float window) {
    return ProjMat[3][2] / (window * 2.0 - 1.0 + ProjMat[2][2]);
}

void main() {
    if (DepthTest > 0.5) {
        float mine = distanceOf(gl_FragCoord.z);
        float margin = Margin * (0.01 + 2.5e-6 * mine * mine + 2.0 * fwidth(mine));
        ivec2 pixel = ivec2(gl_FragCoord.xy);
        ivec2 last = textureSize(Sampler1, 0) - 1;
        float scene = 0.0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                scene = max(scene, texelFetch(Sampler1, clamp(pixel + ivec2(dx, dy), ivec2(0), last), 0).r);
            }
        }
        if (distanceOf(scene) < mine - margin) discard;
    }
    fragColor = vec4(vertexColor.rgb, 1.0);
}
