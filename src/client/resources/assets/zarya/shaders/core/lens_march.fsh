#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec3 CamPos;
uniform vec3 Right;
uniform vec3 Up;
uniform vec3 Fwd;
uniform vec2 TanHalf;
uniform vec2 ProjZ;
uniform float FrontZ;
uniform float Band;
uniform float HorizonBlocks;
uniform vec4 Box;
uniform float FadeW;
uniform float Time;
uniform float Steps;
uniform float DPhi;
uniform float Inner;
uniform float Outer;
uniform float Level;
uniform float Gain;

in vec2 texCoord;

out vec4 fragColor;

const int MAXSTEPS = 256;
const int MAXC = 4;
const float STRAIGHT_BELOW = 0.1;
const float OPACITY = 0.55;

float linearZ(float depth) {
    return ProjZ.y / min(depth * 2.0 - 1.0 + ProjZ.x, -1.0e-6);
}

float behindWeight(float z) {
    return smoothstep(FrontZ - Band, FrontZ, z);
}

float windowAt(vec2 ndc) {
    float dxLo = Box.x <= -0.999 ? 1.0e3 : ndc.x - Box.x;
    float dyLo = Box.y <= -0.999 ? 1.0e3 : ndc.y - Box.y;
    float dxHi = Box.z >= 0.999 ? 1.0e3 : Box.z - ndc.x;
    float dyHi = Box.w >= 0.999 ? 1.0e3 : Box.w - ndc.y;
    return smoothstep(0.0, FadeW, min(min(dxLo, dxHi), min(dyLo, dyHi)));
}

vec3 lookup(vec2 uv, vec2 dx, vec2 dy) {
    vec2 size = vec2(textureSize(Sampler0, 0));
    float foot = max(length(dx * size), length(dy * size));
    if (foot < 1.5) return texture(Sampler0, uv).rgb;
    float shrink = min(1.0, 40.0 / foot);
    dx *= shrink;
    dy *= shrink;
    vec3 sum = vec3(0.0);
    for (int i = 0; i < 16; i++) {
        vec2 p = fract(vec2(0.5 + 0.7548776662 * float(i), 0.5 + 0.5698402909 * float(i))) - 0.5;
        sum += texture(Sampler0, clamp(uv + dx * p.x + dy * p.y, vec2(0.001), vec2(0.999))).rgb;
    }
    return sum / 16.0;
}

vec3 emission(float r, vec3 p, vec3 td, float streak) {
    float x = (r - Inner) / (Outer - Inner);
    float shape = min(1.0, x / 0.04 + 0.35) * pow(1.0 - x, 1.6);
    float ang = atan(p.z, p.x);
    float beta = min(0.92, sqrt(1.0 / (2.0 * max(r - 1.0, 1.0e-3))));
    float gamma = inversesqrt(1.0 - beta * beta);
    float along = -(-sin(ang) * td.x + cos(ang) * td.z);
    float g = sqrt(max(0.0, 1.0 - 1.0 / r)) / (gamma * (1.0 - beta * along));
    float doppler = clamp(g * g * g, 0.0, 4.0);
    vec3 colour = mix(vec3(1.0, 0.97, 0.9), vec3(0.475, 0.685, 1.0), min(1.0, x * 1.6));
    return colour * (shape * streak * doppler * Gain * Level);
}

float armsAt(float r, vec3 p, float dr_x, float dr_y, vec3 dp_x, vec3 dp_y) {
    float x = (r - Inner) / (Outer - Inner);
    float ang = atan(p.z, p.x);
    float omega = 2.4 * pow(Inner / max(r, Inner), 1.5);
    float phase = 3.0 * (ang - omega * Time) + 7.0 * x;
    float gradR = 4.5 * Time * omega / max(r, Inner) + 7.0 / (Outer - Inner);
    float flat2 = max(p.x * p.x + p.z * p.z, 1.0e-6);
    float dang_x = (p.x * dp_x.z - p.z * dp_x.x) / flat2;
    float dang_y = (p.x * dp_y.z - p.z * dp_y.x) / flat2;
    float change = max(abs(gradR * dr_x + 3.0 * dang_x), abs(gradR * dr_y + 3.0 * dang_y));
    float contrast = 1.0 - smoothstep(2.8, 4.5, change);
    return 0.6 + 0.4 * contrast * sin(phase);
}

float blocking(float r) {
    float x = (r - Inner) / (Outer - Inner);
    float shape = min(1.0, x / 0.04 + 0.35) * pow(1.0 - x, 1.6);
    return OPACITY * Level * clamp(shape * 1.4, 0.0, 1.0);
}

void main() {
    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 n = normalize(Fwd + Right * (ndc.x * TanHalf.x) + Up * (ndc.y * TanHalf.y));
    vec3 here = texture(Sampler0, texCoord).rgb;
    float depthRaw = texture(Sampler1, texCoord).r;
    float sceneZ = linearZ(depthRaw);
    float behindPixel = behindWeight(sceneZ);
    float d = length(CamPos);
    vec3 e1 = CamPos / d;
    float cosPsi = dot(n, e1);
    vec3 t0 = n - cosPsi * e1;
    float tl = length(t0);

    bool straight = cosPsi >= 0.0 && tl < STRAIGHT_BELOW;
    vec3 colour = vec3(0.0);
    float transmit = 1.0;

    float cR[MAXC];
    vec3 cP[MAXC];
    vec3 cTd[MAXC];
    float cT[MAXC];
    int cN = 0;
    for (int k = 0; k < MAXC; k++) {
        cR[k] = Inner;
        cP[k] = vec3(1.0, 0.0, 0.0);
        cTd[k] = vec3(0.0, 0.0, 1.0);
        cT[k] = 0.0;
    }
    bool escaped = false;
    vec3 exitDir = n;
    if (straight) {
        escaped = true;
        if (Outer > 0.0 && abs(n.y) > 1.0e-5) {
            float t = -CamPos.y / n.y;
            if (t > 0.0) {
                vec3 p = CamPos + n * t;
                float r = length(p);
                if (r >= Inner && r <= Outer && dot((p - CamPos) * HorizonBlocks, Fwd) < sceneZ + 0.25) {
                    cR[cN] = r;
                    cP[cN] = p / r;
                    cTd[cN] = n;
                    cT[cN] = transmit;
                    cN++;
                    transmit *= 1.0 - blocking(r);
                }
            }
        }
    } else {
        vec3 e2 = tl > 1.0e-5 ? t0 / tl : (abs(e1.y) < 0.99 ? normalize(cross(e1, vec3(0.0, 1.0, 0.0))) : vec3(1.0, 0.0, 0.0));
        float b = max(d * tl / sqrt(max(1.0 - 1.0 / d, 1.0e-6)), 1.0e-4);
        float u = 1.0 / d;
        float v = sqrt(max(0.0, 1.0 / (b * b) - u * u * (1.0 - u))) * (cosPsi < 0.0 ? 1.0 : -1.0);
        float phi = 0.0;
        float h = DPhi;
        float ch = cos(h);
        float sh = sin(h);
        vec2 cs = vec2(1.0, 0.0);
        float escapeU = 1.0 / (4.0 * d + 50.0);
        float prevY = CamPos.y;
        for (int i = 0; i < MAXSTEPS; i++) {
            if (float(i) >= Steps) break;
            float k1u = v;
            float k1v = -u + 1.5 * u * u;
            float u2 = u + 0.5 * h * k1u;
            float v2 = v + 0.5 * h * k1v;
            float k2v = -u2 + 1.5 * u2 * u2;
            float u3 = u + 0.5 * h * v2;
            float v3 = v + 0.5 * h * k2v;
            float k3v = -u3 + 1.5 * u3 * u3;
            float u4 = u + h * v3;
            float v4 = v + h * k3v;
            float k4v = -u4 + 1.5 * u4 * u4;
            float nu = u + h / 6.0 * (k1u + 2.0 * v2 + 2.0 * v3 + v4);
            float nv = v + h / 6.0 * (k1v + 2.0 * k2v + 2.0 * k3v + k4v);
            vec2 ncs = vec2(cs.x * ch - cs.y * sh, cs.y * ch + cs.x * sh);
            if (nu >= 1.0) break;
            vec3 pos = ncs.x * e1 + ncs.y * e2;
            float ny = pos.y / nu;
            if (Outer > 0.0 && transmit > 0.01 && prevY * ny < 0.0) {
                float frac = prevY / (prevY - ny);
                float uc = mix(u, nu, frac);
                float vc = mix(v, nv, frac);
                float r = 1.0 / uc;
                if (r >= Inner && r <= Outer) {
                    float pc = phi + frac * h;
                    float cc = cos(pc);
                    float sc = sin(pc);
                    vec3 ph = cc * e1 + sc * e2;
                    vec3 pp = -sc * e1 + cc * e2;
                    if (dot((r * ph - CamPos) * HorizonBlocks, Fwd) < sceneZ + 0.25) {
                        if (cN < MAXC) {
                            cR[cN] = r;
                            cP[cN] = ph;
                            cTd[cN] = normalize(-(vc / uc) * ph + pp);
                            cT[cN] = transmit;
                            cN++;
                        }
                        transmit *= 1.0 - blocking(r);
                    }
                }
            }
            u = nu;
            v = nv;
            phi += h;
            cs = ncs;
            prevY = ny;
            if (u < escapeU) {
                float atInfinity = v < 0.0 ? phi - u / v : phi;
                exitDir = cos(atInfinity) * e1 + sin(atInfinity) * e2;
                escaped = true;
                break;
            }
        }
    }
    for (int k = 0; k < MAXC; k++) {
        float r = cR[k];
        vec3 p = cP[k];
        float drx = dFdx(r);
        float dry = dFdy(r);
        vec3 dpx = dFdx(p);
        vec3 dpy = dFdy(p);
        if (k < cN) colour += cT[k] * emission(r, p, cTd[k], armsAt(r, p, drx, dry, dpx, dpy));
    }
    vec3 dirOut = n;
    if (escaped) {
        vec3 m = mix(n, exitDir, windowAt(ndc));
        dirOut = dot(m, m) > 1.0e-4 ? normalize(m) : exitDir;
    }
    float zOut = dot(dirOut, Fwd);
    float zSafe = max(zOut, 0.02);
    vec2 ndcOut = vec2(dot(dirOut, Right) / (zSafe * TanHalf.x), dot(dirOut, Up) / (zSafe * TanHalf.y));
    vec2 suv = ndcOut * 0.5 + 0.5;
    vec2 dx = dFdx(suv);
    vec2 dy = dFdy(suv);
    vec3 bent = straight ? here : vec3(0.0);
    if (escaped && !straight) {
        float edge = max(abs(ndcOut.x), abs(ndcOut.y));
        float onScreen = zOut > 0.02 ? 1.0 - smoothstep(0.82, 1.0, edge) : 0.0;
        vec2 at = clamp(suv, vec2(0.001), vec2(0.999));
        float behindSource = behindWeight(linearZ(texture(Sampler1, at).r));
        bent = mix(here, lookup(at, dx, dy), onScreen * behindSource);
    }
    vec3 behind = mix(here, bent, behindPixel);
    fragColor = vec4(colour + transmit * behind, 1.0);
}
