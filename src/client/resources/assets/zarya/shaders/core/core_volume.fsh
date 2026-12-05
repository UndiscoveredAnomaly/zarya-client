#version 150

uniform sampler3D Grid;
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

uniform vec4 Proj;
uniform vec2 Proj2;
uniform vec3 Right;
uniform vec3 Up;
uniform vec3 Back;
uniform vec3 CorePos;
uniform vec3 CoreRgb;
uniform vec3 GridOrigin;
uniform float GridSize;
uniform float CoreRange;
uniform float BallRadius;
uniform float DiskShape;
uniform float DiskInner;
uniform float DiskOuter;
uniform float Level;
uniform float Density;
uniform float FalloffExp;
uniform float FalloffScale;
uniform float FadeStart;
uniform float ClearWidth;
uniform float Peak;
uniform float DiskGain;
uniform float AirShare;
uniform float Steps;
uniform float Time;
uniform float Debug;

in vec2 texCoord;

out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    ivec2 full = clamp(ivec2(texCoord * vec2(textureSize(Sampler1, 0))), ivec2(0), textureSize(Sampler1, 0) - 1);
    float depth = texelFetch(Sampler1, full, 0).r;
    if (depth >= 1.0) discard;

    float z = Proj2.y / (depth * 2.0 - 1.0 + Proj2.x);
    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 pv = vec3((ndc.x + Proj.z) * z / Proj.x, (ndc.y + Proj.w) * z / Proj.y, -z);
    vec3 p = pv.x * Right + pv.y * Up + pv.z * Back;

    float dist0 = length(p);
    if (dist0 < 0.05) discard;
    vec3 dir = p / dist0;
    float far = min(dist0, CoreRange * 1.1);
    int steps = int(Steps + 0.5);
    if (steps < 1) discard;

    float dt = far / float(steps);
    float jitter = 0.15 + 0.7 * hash(gl_FragCoord.xy + vec2(Time * 0.7, -Time * 0.4));
    vec3 sum = vec3(0.0);
    float nearest = 0.0;

    for (int i = 0; i < 64; i++) {
        if (i >= steps) break;
        float t = (float(i) + jitter) * dt;
        if (t >= far) break;
        vec3 q = dir * t;
        vec3 d = q - CorePos;
        float dist = length(d);
        if (dist < CoreRange) {
            vec3 uvw = (q - GridOrigin) / GridSize;
            if (uvw.x >= 0.0 && uvw.y >= 0.0 && uvw.z >= 0.0 && uvw.x <= 1.0 && uvw.y <= 1.0 && uvw.z <= 1.0) {
                float vis = texture(Grid, uvw).r;
                nearest = max(nearest, vis);
                if (vis > 0.004) {
                    float inside = smoothstep(BallRadius, BallRadius + ClearWidth, dist);
                    float fade = 1.0 - smoothstep(CoreRange * FadeStart, CoreRange, dist);
                    float ball = inside * fade / (1.0 + FalloffScale * pow(max(dist, 0.001), FalloffExp));
                    float att = ball;
                    if (DiskShape > 0.001) {

                        float dy = q.y - CorePos.y;
                        float radial = length(q.xz - CorePos.xz);
                        float slab = exp(-(dy * dy) / (2.0 * 4.0 * 4.0));
                        float ring = smoothstep(DiskInner * 0.9, DiskInner, radial)
                                * (1.0 - smoothstep(DiskOuter * 0.8, DiskOuter, radial));
                        float diskAtt = DiskGain * slab * ring / (1.0 + 0.04 * radial * radial);
                        att = ball * mix(1.0, AirShare, DiskShape) + diskAtt * DiskShape;
                    }
                    sum += vis * att * dt * CoreRgb;
                }
            }
        }
    }

    vec3 colour = sum * Level * Density;

    colour /= 1.0 + max(colour.r, max(colour.g, colour.b)) / Peak;
    if (Debug > 0.5) {
        colour = Debug < 1.5 ? CoreRgb * nearest : colour * 4.0;
    }
    if (Debug > 3.5) colour = texture(Sampler0, texCoord).rgb;
    fragColor = vec4(colour, 1.0);
}
