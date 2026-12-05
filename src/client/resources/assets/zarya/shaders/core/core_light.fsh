#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

uniform vec4 Proj;
uniform vec2 Proj2;
uniform vec3 Right;
uniform vec3 Up;
uniform vec3 Back;
uniform vec3 CorePos;
uniform vec3 CoreRgb;
uniform float CoreLevel;
uniform float CoreRange;
uniform float BallRadius;
uniform float DiskShape;
uniform float DiskInner;
uniform float DiskOuter;
uniform vec3 GridOrigin;
uniform float Grid;
uniform float MaxSteps;
uniform float Gain;
uniform float Peak;
uniform float Floor;
uniform float Debug;

in vec2 texCoord;

out vec4 fragColor;

const int MAX_STEPS = 192;

float solidAt(ivec3 c) {
    int g = int(Grid + 0.5);
    if (c.x < 0 || c.y < 0 || c.z < 0 || c.x >= g || c.y >= g || c.z >= g) return 0.0;
    return texelFetch(Sampler2, ivec2(c.x, c.z * g + c.y), 0).r;
}

bool occluded(vec3 a, vec3 b) {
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
    int maxSteps = int(MaxSteps + 0.5);
    for (int i = 0; i < MAX_STEPS; i++) {
        if (i >= maxSteps) break;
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
        if (cell.x < 0 || cell.y < 0 || cell.z < 0) return false;
        if (cell.x >= int(Grid + 0.5) || cell.y >= int(Grid + 0.5) || cell.z >= int(Grid + 0.5)) return false;
        if (cell == end) return false;
        if (solidAt(cell) > 0.5) return true;
    }
    return false;
}

void main() {
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    vec3 scene = texelFetch(Sampler0, pixel, 0).rgb;
    float depth = texelFetch(Sampler1, pixel, 0).r;
    if (depth >= 1.0) {
        fragColor = vec4(scene, 1.0);
        return;
    }
    float z = Proj2.y / (depth * 2.0 - 1.0 + Proj2.x);
    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 pv = vec3((ndc.x + Proj.z) * z / Proj.x, (ndc.y + Proj.w) * z / Proj.y, -z);
    vec3 p = pv.x * Right + pv.y * Up + pv.z * Back;

    vec3 dx = dFdx(p);
    vec3 dy = dFdy(p);
    vec3 n = cross(dx, dy);
    if (dot(n, n) < 1e-12) {
        fragColor = vec4(scene, 1.0);
        return;
    }
    n = normalize(n);
    if (dot(n, p) > 0.0) n = -n;
    vec3 an = abs(n);
    if (an.x >= an.y && an.x >= an.z) {
        n = vec3(sign(n.x), 0.0, 0.0);
    } else if (an.y >= an.z) {
        n = vec3(0.0, sign(n.y), 0.0);
    } else {
        n = vec3(0.0, 0.0, sign(n.z));
    }

    if (Debug > 0.5 && Debug < 1.5) {
        fragColor = vec4(n * 0.5 + 0.5, 1.0);
        return;
    }

    vec3 emitter = CorePos;
    if (DiskShape > 0.001) {

        vec2 rel = p.xz - CorePos.xz;
        float radial = length(rel);
        vec2 ringDir = radial > 1e-4 ? rel / radial : vec2(1.0, 0.0);
        float ringRadius = clamp(radial, DiskInner, max(DiskInner, DiskOuter));

        float emitRadius = radial < DiskInner ? DiskInner : min(ringRadius, radial - 0.75);
        emitRadius = max(emitRadius, 0.0);
        vec2 ring = CorePos.xz + ringDir * emitRadius;

        float blend = smoothstep(0.0, max(DiskInner, 1e-3), radial);
        emitter = mix(CorePos, vec3(ring.x, CorePos.y, ring.y), DiskShape * blend);
    }

    vec3 d = p - CorePos;
    vec3 toLight = emitter - p;
    float dist = length(d);
    float lightDist = length(toLight);
    float closest = mix(BallRadius * 1.02, 0.05, DiskShape);
    if (lightDist < closest || dist > CoreRange) {
        fragColor = vec4(scene, 1.0);
        return;
    }
    vec3 dir = toLight / lightDist;
    float facing = dot(n, dir);
    if (facing <= 0.0) {
        fragColor = vec4(scene, 1.0);
        return;
    }

    bool shadowed = occluded(p - GridOrigin, emitter - GridOrigin);
    if (Debug > 1.5 && Debug < 2.5) {
        fragColor = vec4(shadowed ? vec3(0.8, 0.1, 0.1) : vec3(0.1, 0.8, 0.1), 1.0);
        return;
    }
    if (shadowed) {
        fragColor = vec4(scene, 1.0);
        return;
    }

    float fade = 1.0 - smoothstep(CoreRange * 0.55, CoreRange, dist);
    float att = fade / (1.0 + 0.35 * dist * dist);
    float surface = 0.35 + 0.65 * facing;
    vec3 raw = CoreRgb * (CoreLevel * Gain * att * surface);

    if (Debug > 2.5) {
        fragColor = vec4(raw, 1.0);
        return;
    }

    float top = max(raw.r, max(raw.g, raw.b));
    if (top <= 0.0) {
        fragColor = vec4(scene, 1.0);
        return;
    }
    float limited = top / (1.0 + top / Peak);
    vec3 lit = raw * (limited / top);
    float cover = limited / Peak;
    vec3 base = scene + cover * max(vec3(Floor) - scene, vec3(0.0));
    fragColor = vec4(base * (lit + 1.0 - cover), 1.0);
}
