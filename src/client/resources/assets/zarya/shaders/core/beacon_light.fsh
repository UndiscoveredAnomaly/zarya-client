#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2DArray Sampler3;

uniform float Beacons[192];
uniform float Count;
uniform vec4 Proj;
uniform vec2 Proj2;
uniform vec3 Right;
uniform vec3 Up;
uniform vec3 Back;
uniform vec3 CamFrac;
uniform float PixelAngle;
uniform float BeamK;
uniform float SpreadTan;
uniform float Ambient;
uniform float Gain;
uniform float Peak;
uniform float Floor;
uniform float Compose;
uniform float Debug;
uniform float UseShadows;
uniform float ShadowNear;
uniform float ShadowFar;

in vec2 texCoord;

out vec4 fragColor;

const int MAX_BEACONS = 8;
const int STRIDE = 24;
const int GRID = 17;
const int MAX_STEPS = 28;
const int SHADOW_SIZE = 256;
const float MIN_HEIGHT = 0.45;
const float SURFACE_MIN = 0.35;
const float AXIS_BLEND = 0.6;

vec3 vec3At(int o) {
    return vec3(Beacons[o], Beacons[o + 1], Beacons[o + 2]);
}

bool solidAt(ivec3 c, int slot) {
    return texelFetch(Sampler2, ivec2(c.x + c.z * GRID, c.y + slot * GRID), 0).r > 0.5;
}

bool occluded(vec3 a, vec3 b, int slot) {
    vec3 delta = b - a;
    float len = length(delta);
    if (len < 1e-4) return false;
    vec3 dir = delta / len;
    ivec3 cell = ivec3(floor(a));
    ivec3 end = ivec3(floor(b));
    ivec3 stepv = ivec3(dir.x >= 0.0 ? 1 : -1, dir.y >= 0.0 ? 1 : -1, dir.z >= 0.0 ? 1 : -1);
    vec3 tDelta = 1.0 / max(abs(dir), vec3(1e-6));
    vec3 next = vec3(cell) + vec3(stepv.x > 0 ? 1.0 : 0.0, stepv.y > 0 ? 1.0 : 0.0, stepv.z > 0 ? 1.0 : 0.0);
    vec3 tMax = abs(next - a) * tDelta;
    for (int i = 0; i < MAX_STEPS; i++) {
        if (cell == end) return false;
        if (tMax.x <= tMax.y && tMax.x <= tMax.z) {
            if (tMax.x > len) return false;
            cell.x += stepv.x;
            tMax.x += tDelta.x;
        } else if (tMax.y <= tMax.z) {
            if (tMax.y > len) return false;
            cell.y += stepv.y;
            tMax.y += tDelta.y;
        } else {
            if (tMax.z > len) return false;
            cell.z += stepv.z;
            tMax.z += tDelta.z;
        }
        if (any(lessThan(cell, ivec3(0))) || any(greaterThanEqual(cell, ivec3(GRID)))) return false;
        if (cell == end) return false;
        if (solidAt(cell, slot)) return true;
    }
    return false;
}

float linearDepth(float d) {
    float z = d * 2.0 - 1.0;
    return 2.0 * ShadowNear * ShadowFar / ((ShadowFar + ShadowNear) - z * (ShadowFar - ShadowNear));
}

float shadowVisibility(vec3 q, vec3 bp, int baseLayer) {
    vec3 d = q - bp;
    vec3 ad = abs(d);
    float ma = max(ad.x, max(ad.y, ad.z));
    if (ma < 1e-4) return 1.0;
    int face;
    float sc;
    float tc;
    if (ad.x >= ad.y && ad.x >= ad.z) {
        if (d.x > 0.0) {
            face = 0;
            sc = -d.z;
            tc = -d.y;
        } else {
            face = 1;
            sc = d.z;
            tc = -d.y;
        }
    } else if (ad.y >= ad.z) {
        if (d.y > 0.0) {
            face = 2;
            sc = d.x;
            tc = d.z;
        } else {
            face = 3;
            sc = d.x;
            tc = -d.z;
        }
    } else {
        if (d.z > 0.0) {
            face = 4;
            sc = d.x;
            tc = -d.y;
        } else {
            face = 5;
            sc = -d.x;
            tc = -d.y;
        }
    }
    vec2 uv = vec2(sc, tc) / ma * 0.5 + 0.5;
    float layer = float(baseLayer + face);
    float bias = 0.02 + 0.003 * ma;
    float texel = 1.0 / float(SHADOW_SIZE);
    float lit = 0.0;
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            vec2 tap = clamp(uv + vec2(float(x), float(y)) * texel, vec2(0.0), vec2(1.0));
            float stored = linearDepth(texture(Sampler3, vec3(tap, layer)).r);
            if (stored >= ma - bias) lit += 1.0;
        }
    }
    return lit / 9.0;
}

void main() {
    int count = int(Count + 0.5);
    float depth = texelFetch(Sampler1, ivec2(gl_FragCoord.xy), 0).r;
    float z = Proj2.y / (depth * 2.0 - 1.0 + Proj2.x);
    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 pv = vec3((ndc.x + Proj.z) * z / Proj.x, (ndc.y + Proj.w) * z / Proj.y, -z);
    vec3 p = pv.x * Right + pv.y * Up + pv.z * Back;

    vec3 dx = dFdx(p);
    vec3 dy = dFdy(p);
    vec3 n = cross(dx, dy);
    float dist0 = max(length(p), 1e-4);
    float edge = max(length(dx), length(dy));
    if (dot(n, n) < 1e-12 || edge > 6.0 * dist0 * PixelAngle) {
        n = -p / dist0;
    } else {
        n = normalize(n);
    }
    if (dot(n, p) > 0.0) n = -n;
    vec3 an = abs(n);
    if (an.x >= an.y && an.x >= an.z) {
        n = vec3(sign(n.x), 0.0, 0.0);
    } else if (an.y >= an.z) {
        n = vec3(0.0, sign(n.y), 0.0);
    } else {
        n = vec3(0.0, 0.0, sign(n.z));
    }

    if (depth >= 1.0) discard;
    if (Debug > 0.5 && Debug < 1.5) {
        fragColor = vec4(fract(p + CamFrac), 1.0);
        return;
    }
    if (Debug > 1.5 && Debug < 2.5) {
        fragColor = vec4(n * 0.5 + 0.5, 1.0);
        return;
    }

    vec3 light = vec3(0.0);
    for (int i = 0; i < MAX_BEACONS; i++) {
        if (i >= count) break;
        int o = i * STRIDE;
        vec3 bp = vec3At(o);
        float range = Beacons[o + 3];
        vec3 d = p - bp;
        float dist = length(d);
        if (dist > range || dist < 0.25) continue;
        vec3 dir = d / dist;
        float facing = dot(n, -dir);
        if (facing <= 0.0) continue;
        float shape = 1.0;
        if (Beacons[o + 15] < 0.5) {
            vec3 beam = vec3At(o + 8);
            vec3 axis = vec3At(o + 12);
            float sinPhi = dot(dir, axis);
            vec3 pl = dir - axis * sinPhi;
            float pl2 = dot(pl, pl);
            float cosT = pl2 > 1e-6 ? dot(pl, beam) * inversesqrt(pl2) : 0.0;
            float h = max(exp(-(1.0 - cosT) * BeamK), exp(-(1.0 + cosT) * BeamK));
            float around = min(1.0, sqrt(2.0 / (3.14159265 * BeamK)));
            h = mix(around, h, smoothstep(0.0, AXIS_BLEND, sqrt(pl2)));
            float height = dot(d, axis);
            float tall = MIN_HEIGHT + dist * SpreadTan;
            shape = mix(Ambient, 1.0, h * exp(-height * height / (tall * tall)));
        }
        float att = 1.0 / (1.0 + 0.35 * dist * dist) * (1.0 - smoothstep(range * 0.55, range, dist));
        float strength = Beacons[o + 7] * Gain * att * shape * (SURFACE_MIN + (1.0 - SURFACE_MIN) * facing);
        if (strength < 0.004) continue;
        float visible = 1.0;
        if (Debug < 3.5) {
            if (UseShadows > 0.5) {
                int baseLayer = int(Beacons[o + 23] + 0.5);
                visible = shadowVisibility(p + n * 0.05, bp, baseLayer);
                if (visible < 0.001) {
                    if (Debug > 2.5) light += vec3(0.5, 0.0, 0.0);
                    continue;
                }
            } else {
                vec3 go = vec3At(o + 20);
                int slot = int(Beacons[o + 19] + 0.5);
                if (occluded(p + n * 0.05 - go, bp - go, slot)) {
                    if (Debug > 2.5) light += vec3(0.5, 0.0, 0.0);
                    continue;
                }
            }
        }
        light += vec3At(o + 4) * strength * visible;
    }
    float top = max(light.r, max(light.g, light.b));
    if (top <= 0.0) discard;
    float limited = top / (1.0 + top / Peak);
    vec3 lit = light * (limited / top);
    float cover = limited / Peak;
    if (Compose > 0.5) {
        vec3 scene = texelFetch(Sampler0, ivec2(gl_FragCoord.xy), 0).rgb;
        vec3 base = scene + cover * max(vec3(Floor) - scene, vec3(0.0));
        fragColor = vec4(base * (lit + 1.0 - cover), 1.0);
    } else {
        fragColor = vec4(lit, cover);
    }
}
