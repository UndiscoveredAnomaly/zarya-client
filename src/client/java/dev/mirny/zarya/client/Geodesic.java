package dev.mirny.zarya.client;

final class Geodesic {
    static final double CRITICAL_IMPACT = 1.5 * Math.sqrt(3);
    static final double PHOTON_SPHERE = 1.5;
    static final double ISCO = 3.0;
    static final int MAX_CROSSINGS = 8;
    static final double STRAIGHT_BELOW = 0.1;

    private Geodesic() {
    }

    static final class Trace {
        boolean captured;
        boolean escaped;
        double exitX, exitY, exitZ;
        double sweep;
        int steps;
        int crossings;
        final double[] crossR = new double[MAX_CROSSINGS];
        final double[] crossAngle = new double[MAX_CROSSINGS];
        final double[] crossDx = new double[MAX_CROSSINGS];
        final double[] crossDy = new double[MAX_CROSSINGS];
        final double[] crossDz = new double[MAX_CROSSINGS];
    }

    static double angleOffAxis(double b, double d) {
        return Math.asin(Math.min(1, b / d));
    }

    static double shadowAngle(double d) {
        return Math.asin(Math.min(1, CRITICAL_IMPACT * Math.sqrt(1 - 1 / d) / d));
    }

    static Trace trace(double cx, double cy, double cz, double dx, double dy, double dz, double inner, double outer, double dphi, int maxSteps) {
        Trace out = new Trace();
        double d = Math.sqrt(cx * cx + cy * cy + cz * cz);
        double e1x = cx / d, e1y = cy / d, e1z = cz / d;
        double cosPsi = dx * e1x + dy * e1y + dz * e1z;
        double tx = dx - cosPsi * e1x, ty = dy - cosPsi * e1y, tz = dz - cosPsi * e1z;
        double tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
        double e2x, e2y, e2z;
        if (tl > 1e-5) {
            e2x = tx / tl;
            e2y = ty / tl;
            e2z = tz / tl;
        } else if (Math.abs(e1y) < 0.99) {
            double ax = e1z, az = -e1x;
            double al = Math.sqrt(ax * ax + az * az);
            e2x = ax / al;
            e2y = 0;
            e2z = az / al;
        } else {
            e2x = 1;
            e2y = 0;
            e2z = 0;
        }
        if (cosPsi >= 0 && tl < STRAIGHT_BELOW) {
            out.escaped = true;
            out.exitX = dx;
            out.exitY = dy;
            out.exitZ = dz;
            if (outer > 0 && Math.abs(dy) > 1e-5) {
                double t = -cy / dy;
                if (t > 0) {
                    double px = cx + dx * t, pz = cz + dz * t;
                    double r = Math.sqrt(px * px + pz * pz);
                    if (r >= inner && r <= outer) {
                        out.crossings = 1;
                        out.crossR[0] = r;
                        out.crossAngle[0] = Math.atan2(pz, px);
                        out.crossDx[0] = dx;
                        out.crossDy[0] = dy;
                        out.crossDz[0] = dz;
                    }
                }
            }
            return out;
        }
        double b = Math.max(d * tl / Math.sqrt(Math.max(1 - 1 / d, 1e-6)), 1e-4);
        double u = 1 / d;
        double v = Math.sqrt(Math.max(0, 1 / (b * b) - u * u * (1 - u))) * (cosPsi < 0 ? 1 : -1);
        double phi = 0;
        double escapeU = 1 / (4 * d + 50);
        double prevY = cy;
        for (int i = 0; i < maxSteps; i++) {
            double k1u = v, k1v = -u + 1.5 * u * u;
            double u2 = u + 0.5 * dphi * k1u, v2 = v + 0.5 * dphi * k1v;
            double k2u = v2, k2v = -u2 + 1.5 * u2 * u2;
            double u3 = u + 0.5 * dphi * k2u, v3 = v + 0.5 * dphi * k2v;
            double k3u = v3, k3v = -u3 + 1.5 * u3 * u3;
            double u4 = u + dphi * k3u, v4 = v + dphi * k3v;
            double k4u = v4, k4v = -u4 + 1.5 * u4 * u4;
            double nu = u + dphi / 6 * (k1u + 2 * k2u + 2 * k3u + k4u);
            double nv = v + dphi / 6 * (k1v + 2 * k2v + 2 * k3v + k4v);
            double nphi = phi + dphi;
            out.steps = i + 1;
            if (nu >= 1) {
                out.captured = true;
                out.sweep = nphi;
                return out;
            }
            double ny = (Math.cos(nphi) * e1y + Math.sin(nphi) * e2y) / nu;
            if (outer > 0 && out.crossings < MAX_CROSSINGS && prevY * ny < 0) {
                double frac = prevY / (prevY - ny);
                double uc = u + (nu - u) * frac;
                double vc = v + (nv - v) * frac;
                double pc = phi + frac * dphi;
                double r = 1 / uc;
                if (r >= inner && r <= outer) {
                    int k = out.crossings++;
                    double c = Math.cos(pc), s = Math.sin(pc);
                    double px = c * e1x + s * e2x, pz = c * e1z + s * e2z;
                    out.crossR[k] = r;
                    out.crossAngle[k] = Math.atan2(pz, px);
                    direction(out, k, vc, uc, c, s, e1x, e1y, e1z, e2x, e2y, e2z);
                }
            }
            u = nu;
            v = nv;
            phi = nphi;
            prevY = ny;
            if (u < escapeU) {
                out.escaped = true;
                double infinity = v < 0 ? phi - u / v : phi;
                out.sweep = infinity;
                out.exitX = Math.cos(infinity) * e1x + Math.sin(infinity) * e2x;
                out.exitY = Math.cos(infinity) * e1y + Math.sin(infinity) * e2y;
                out.exitZ = Math.cos(infinity) * e1z + Math.sin(infinity) * e2z;
                return out;
            }
        }
        out.captured = true;
        out.sweep = phi;
        return out;
    }

    private static void direction(Trace out, int k, double v, double u, double c, double s, double e1x, double e1y, double e1z, double e2x, double e2y, double e2z) {
        double ex = -(v / u) * (c * e1x + s * e2x) + (-s * e1x + c * e2x);
        double ey = -(v / u) * (c * e1y + s * e2y) + (-s * e1y + c * e2y);
        double ez = -(v / u) * (c * e1z + s * e2z) + (-s * e1z + c * e2z);
        double l = Math.sqrt(ex * ex + ey * ey + ez * ez);
        out.crossDx[k] = ex / l;
        out.crossDy[k] = ey / l;
        out.crossDz[k] = ez / l;
    }

    static double frequencyRatio(double r, double angle, double dx, double dy, double dz) {
        double beta = Math.min(0.92, Math.sqrt(1 / (2 * Math.max(r - 1, 1e-3))));
        double gamma = 1 / Math.sqrt(1 - beta * beta);
        double vx = -Math.sin(angle), vz = Math.cos(angle);
        double along = -(vx * dx + vz * dz);
        return Math.sqrt(Math.max(0, 1 - 1 / r)) / (gamma * (1 - beta * along));
    }

    static double weakDeflection(double b) {
        return weakDeflection(b, -1);
    }

    static double weakDeflection(double b, double cosPsi) {
        return Math.min(3, (1 - cosPsi) * (1 / b + 15 * Math.PI / 32 / (b * b)));
    }
}
