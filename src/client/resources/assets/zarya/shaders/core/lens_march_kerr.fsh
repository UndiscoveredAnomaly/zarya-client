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
uniform float Spin;
uniform float Inner;
uniform float Outer;
uniform float Level;
uniform float Gain;

in vec2 texCoord;

out vec4 fragColor;

const int MAXSTEPS = 400;
const float STEP = 0.05;
const float STEP_FAR = 0.12;
const float FAR = 12.0;
const float TWO_M = 2.0;
#define INNER_M (Inner * TWO_M)
#define OUTER_M (Outer * TWO_M)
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

float radiusBL(vec3 x, float a) {
    float t = dot(x, x) - a * a;
    return sqrt(0.5 * (t + sqrt(t * t + 4.0 * a * a * x.z * x.z)));
}

void kerrDerivative(vec3 x, vec3 p, float a, out vec3 dx, out vec3 dp) {
    float r = radiusBL(x, a);
    float r2 = r * r;
    float d1 = r2 + a * a;
    float rho2 = x.x * x.x + x.y * x.y;
    float fr = -2.0 * r * rho2 / (d1 * d1) - 2.0 * x.z * x.z / (r2 * r);
    vec3 gr = -vec3(2.0 * x.x / d1, 2.0 * x.y / d1, 2.0 * x.z / r2) / fr;
    float den = r2 * r2 + a * a * x.z * x.z;
    float h = r * r2 / den;
    vec3 l = vec3((r * x.x + a * x.y) / d1, (r * x.y - a * x.x) / d1, x.z / r);
    float sc = 1.0 + dot(l, p);
    float c = (-r2 * r2 * r2 + 3.0 * r2 * a * a * x.z * x.z) / (den * den);
    vec3 dh = gr * c;
    dh.z -= 2.0 * a * a * x.z * r * r2 / (den * den);
    float f = 2.0 * r / (d1 * d1);
    float nx = r * x.x + a * x.y;
    float ny = r * x.y - a * x.x;
    vec3 dlx = vec3((gr.x * x.x + r) / d1 - nx * f * gr.x, (gr.y * x.x + a) / d1 - nx * f * gr.y, (gr.z * x.x) / d1 - nx * f * gr.z);
    vec3 dly = vec3((gr.x * x.y - a) / d1 - ny * f * gr.x, (gr.y * x.y + r) / d1 - ny * f * gr.y, (gr.z * x.y) / d1 - ny * f * gr.z);
    vec3 dlz = vec3(-x.z * gr.x / r2, -x.z * gr.y / r2, 1.0 / r - x.z * gr.z / r2);
    dx = p - 2.0 * h * sc * l;
    dp = dh * sc * sc + 2.0 * h * sc * vec3(dot(p, vec3(dlx.x, dly.x, dlz.x)), dot(p, vec3(dlx.y, dly.y, dlz.y)), dot(p, vec3(dlx.z, dly.z, dlz.z)));
}

vec3 emission(float r, vec3 p, float streak, float lp) {
    float x = (r - INNER_M) / (OUTER_M - INNER_M);
    float shape = min(1.0, x / 0.04 + 0.35) * pow(1.0 - x, 1.6);
    float r15 = r * sqrt(r);
    float ut = (r15 + Spin) / (pow(r, 0.75) * sqrt(max(r15 - 3.0 * sqrt(r) + 2.0 * Spin, 1.0e-9)));
    float omegaK = 1.0 / (r15 + Spin);
    float g = 1.0 / (ut * max(1.0 + omegaK * lp, 1.0e-6));
    float doppler = clamp(g * g * g, 0.0, 4.0);
    vec3 colour = mix(vec3(1.0, 0.97, 0.9), vec3(0.475, 0.685, 1.0), min(1.0, x * 1.6));
    return colour * (shape * streak * doppler * Gain * Level);
}

float armsAt(float r, vec3 p, float dr_x, float dr_y, vec3 dp_x, vec3 dp_y) {
    float x = (r - INNER_M) / (OUTER_M - INNER_M);
    float ang = atan(p.z, p.x);
    float r15 = r * sqrt(r);
    float omega = 2.4 * (1.0 / (r15 + Spin)) / (1.0 / (INNER_M * sqrt(INNER_M) + Spin));
    float phase = 3.0 * (ang - omega * Time) + 7.0 * x;
    float gradR = 4.5 * Time * omega * sqrt(r) / (r15 + Spin) + 7.0 / (OUTER_M - INNER_M);
    float flat2 = max(p.x * p.x + p.z * p.z, 1.0e-6);
    float dang_x = (p.x * dp_x.z - p.z * dp_x.x) / flat2;
    float dang_y = (p.x * dp_y.z - p.z * dp_y.x) / flat2;
    float change = max(abs(gradR * dr_x + 3.0 * dang_x), abs(gradR * dr_y + 3.0 * dang_y));
    float contrast = 1.0 - smoothstep(2.8, 4.5, change);
    return 0.6 + 0.4 * contrast * sin(phase);
}

float blocking(float r) {
    float x = (r - INNER_M) / (OUTER_M - INNER_M);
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
    vec3 cK = CamPos.xzy * TWO_M;
    vec3 nK = n.xzy;
    float a = -Spin;
    float rPlus = 1.0 + sqrt(max(1.0 - Spin * Spin, 0.0));
    float d = length(cK);
    vec3 e1 = cK / d;
    float cosPsi = dot(nK, e1);
    vec3 tK = nK - cosPsi * e1;
    bool straight = cosPsi >= 0.0 && length(tK) < STRAIGHT_BELOW;
    vec3 colour = vec3(0.0);
    float transmit = 1.0;

    float cR[MAXC];
    vec3 cP[MAXC];
    float cT[MAXC];
    int cN = 0;
    for (int k = 0; k < MAXC; k++) {
        cR[k] = INNER_M;
        cP[k] = vec3(1.0, 0.0, 0.0);
        cT[k] = 0.0;
    }
    bool escaped = false;
    vec3 exitDir = n;
    float lp = cK.x * nK.y - cK.y * nK.x;
    if (straight) {
        escaped = true;
        if (Outer > 0.0 && abs(n.y) > 1.0e-5) {
            float t = -CamPos.y / n.y;
            if (t > 0.0) {
                vec3 p = CamPos + n * t;
                float r = sqrt(max(dot(p.xz, p.xz) * TWO_M * TWO_M - a * a, 0.0));
                if (r >= INNER_M && r <= OUTER_M && dot((p - CamPos) * HorizonBlocks, Fwd) < sceneZ + 0.25) {
                    cR[cN] = r;
                    cP[cN] = normalize(vec3(p.x, 0.0, p.z));
                    cT[cN] = transmit;
                    cN++;
                    transmit *= 1.0 - blocking(r);
                }
            }
        }
    } else {

        vec3 t0 = nK - cosPsi * e1;
        float sinPsi = length(t0);
        float across = sinPsi / sqrt(max(1.0 - 2.0 / d, 1.0e-6));
        vec3 e2 = sinPsi > 1.0e-6 ? t0 / sinPsi : (abs(e1.z) < 0.99 ? normalize(cross(e1, vec3(0.0, 0.0, 1.0))) : vec3(1.0, 0.0, 0.0));
        float r0 = radiusBL(cK, a);
        float d0 = r0 * r0 + a * a;
        float h0 = r0 * r0 * r0 / (r0 * r0 * r0 * r0 + a * a * cK.z * cK.z);
        vec3 l0 = vec3((r0 * cK.x + a * cK.y) / d0, (r0 * cK.y - a * cK.x) / d0, cK.z / r0);
        float lr = dot(l0, e1);
        float lt = dot(l0, e2);
        float w = 1.0 + lt * across;
        float qa = 1.0 - 2.0 * h0 * lr * lr;
        float qb = -4.0 * h0 * lr * w;
        float qc = across * across - 1.0 - 2.0 * h0 * w * w;
        float disc = sqrt(max(qb * qb - 4.0 * qa * qc, 0.0));
        float prA = (-qb - disc) / (2.0 * qa);
        float prB = (-qb + disc) / (2.0 * qa);
        float alongA = prA - 2.0 * h0 * (1.0 + lr * prA + lt * across) * lr;
        float alongB = prB - 2.0 * h0 * (1.0 + lr * prB + lt * across) * lr;
        float pr = (alongA * cosPsi < 0.0 && alongB * cosPsi >= 0.0) ? prB : prA;
        vec3 xs = cK;
        vec3 ps = pr * e1 + across * e2;
        lp = cK.x * ps.y - cK.y * ps.x;
        float escapeR = 4.0 * d + 100.0;
        for (int i = 0; i < MAXSTEPS; i++) {
            if (float(i) >= Steps) break;
            float r = radiusBL(xs, a);
            float h = (r > FAR ? STEP_FAR : STEP) * max(r, 2.0);
            vec3 k1x, k1p, k2x, k2p, k3x, k3p, k4x, k4p;
            kerrDerivative(xs, ps, a, k1x, k1p);
            kerrDerivative(xs + 0.5 * h * k1x, ps + 0.5 * h * k1p, a, k2x, k2p);
            kerrDerivative(xs + 0.5 * h * k2x, ps + 0.5 * h * k2p, a, k3x, k3p);
            kerrDerivative(xs + h * k3x, ps + h * k3p, a, k4x, k4p);
            vec3 nx = xs + h / 6.0 * (k1x + 2.0 * k2x + 2.0 * k3x + k4x);
            vec3 np = ps + h / 6.0 * (k1p + 2.0 * k2p + 2.0 * k3p + k4p);
            float rn = radiusBL(nx, a);
            if (rn < 1.02 * rPlus) break;
            if (Outer > 0.0 && transmit > 0.01 && xs.z * nx.z < 0.0) {
                float frac = xs.z / (xs.z - nx.z);
                vec3 xc = mix(xs, nx, frac);
                float rc = sqrt(max(xc.x * xc.x + xc.y * xc.y - a * a, 0.0));
                if (rc >= INNER_M && rc <= OUTER_M) {
                    vec3 posGame = vec3(xc.x, 0.0, xc.y) / TWO_M;
                    if (dot((posGame - CamPos) * HorizonBlocks, Fwd) < sceneZ + 0.25) {
                        if (cN < MAXC) {
                            cR[cN] = rc;
                            cP[cN] = normalize(vec3(xc.x, 0.0, xc.y));
                            cT[cN] = transmit;
                            cN++;
                        }
                        transmit *= 1.0 - blocking(rc);
                    }
                }
            }
            xs = nx;
            ps = np;
            if (rn > escapeR) {
                vec3 vx, vp;
                kerrDerivative(xs, ps, a, vx, vp);
                vec3 e = normalize(vx);
                exitDir = vec3(e.x, e.z, e.y);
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
        if (k < cN) colour += cT[k] * emission(r, p, armsAt(r, p, drx, dry, dpx, dpy), lp);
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
