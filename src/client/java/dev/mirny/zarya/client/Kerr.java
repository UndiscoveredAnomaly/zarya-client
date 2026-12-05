package dev.mirny.zarya.client;

final class Kerr {
    static final int MAX_CROSSINGS = 8;

    private Kerr() {
    }

    static double horizon(double chi) {
        return 1 + Math.sqrt(1 - chi * chi);
    }

    static double isco(double chi) {
        double z1 = 1 + Math.cbrt(1 - chi * chi) * (Math.cbrt(1 + chi) + Math.cbrt(1 - chi));
        double z2 = Math.sqrt(3 * chi * chi + z1 * z1);
        return 3 + z2 - Math.sqrt((3 - z1) * (3 + z1 + 2 * z2));
    }

    static double photonOrbit(double chi, boolean prograde) {
        return 2 * (1 + Math.cos(2.0 / 3 * Math.acos(prograde ? -chi : chi)));
    }

    static double criticalImpact(double chi, boolean prograde) {
        double r = photonOrbit(chi, prograde);
        double a = chi;
        double delta = r * r - 2 * r + a * a;
        double best = Double.NaN;
        double bestSlope = Double.MAX_VALUE;
        for (int s = -1; s <= 1; s += 2) {
            double b = (r * r + a * a + s * Math.sqrt(delta) * a) / (a + s * Math.sqrt(delta));
            double h = 1e-5;
            double slope = Math.abs(radialPotential(r + h, a, b) - radialPotential(r - h, a, b)) / (2 * h);
            if (slope < bestSlope) {
                bestSlope = slope;
                best = b;
            }
        }
        return best;
    }

    private static double radialPotential(double r, double a, double b) {
        double delta = r * r - 2 * r + a * a;
        double t = r * r + a * a - a * b;
        return t * t - delta * (b - a) * (b - a);
    }

    static double omega(double r, double chi) {
        return 1 / (Math.pow(r, 1.5) + chi);
    }

    static double timeDilation(double r, double chi) {
        double r15 = Math.pow(r, 1.5);
        return (r15 + chi) / (Math.pow(r, 0.75) * Math.sqrt(Math.max(r15 - 3 * Math.sqrt(r) + 2 * chi, 1e-9)));
    }

    static double frequencyRatio(double r, double chi, double tracedAngularMomentum) {
        double l = -tracedAngularMomentum;
        return 1 / (timeDilation(r, chi) * Math.max(1 - omega(r, chi) * l, 1e-6));
    }

    static double radius(double x, double y, double z, double a) {
        double t = x * x + y * y + z * z - a * a;
        return Math.sqrt(0.5 * (t + Math.sqrt(t * t + 4 * a * a * z * z)));
    }

    static void derivative(double[] s, double a, double[] out) {
        double x = s[0], y = s[1], z = s[2], px = s[3], py = s[4], pz = s[5];
        double r = radius(x, y, z, a);
        double r2 = r * r;
        double d1 = r2 + a * a;
        double rho2 = x * x + y * y;
        double fr = -2 * r * rho2 / (d1 * d1) - 2 * z * z / (r2 * r);
        double rx = -(2 * x / d1) / fr;
        double ry = -(2 * y / d1) / fr;
        double rz = -(2 * z / r2) / fr;
        double den = r2 * r2 + a * a * z * z;
        double h = r * r2 / den;
        double lx = (r * x + a * y) / d1;
        double ly = (r * y - a * x) / d1;
        double lz = z / r;
        double sc = 1 + lx * px + ly * py + lz * pz;
        double c = (-r2 * r2 * r2 + 3 * r2 * a * a * z * z) / (den * den);
        double dhx = rx * c;
        double dhy = ry * c;
        double dhz = rz * c - 2 * a * a * z * r * r2 / (den * den);
        double f = 2 * r / (d1 * d1);
        double nx = r * x + a * y;
        double ny = r * y - a * x;
        double dlxdx = (rx * x + r) / d1 - nx * f * rx;
        double dlxdy = (ry * x + a) / d1 - nx * f * ry;
        double dlxdz = (rz * x) / d1 - nx * f * rz;
        double dlydx = (rx * y - a) / d1 - ny * f * rx;
        double dlydy = (ry * y + r) / d1 - ny * f * ry;
        double dlydz = (rz * y) / d1 - ny * f * rz;
        double dlzdx = -z * rx / r2;
        double dlzdy = -z * ry / r2;
        double dlzdz = 1 / r - z * rz / r2;
        out[0] = px - 2 * h * sc * lx;
        out[1] = py - 2 * h * sc * ly;
        out[2] = pz - 2 * h * sc * lz;
        out[3] = dhx * sc * sc + 2 * h * sc * (px * dlxdx + py * dlydx + pz * dlzdx);
        out[4] = dhy * sc * sc + 2 * h * sc * (px * dlxdy + py * dlydy + pz * dlzdy);
        out[5] = dhz * sc * sc + 2 * h * sc * (px * dlxdz + py * dlydz + pz * dlzdz);
    }

    static double hamiltonian(double[] s, double a) {
        double x = s[0], y = s[1], z = s[2], px = s[3], py = s[4], pz = s[5];
        double r = radius(x, y, z, a);
        double d1 = r * r + a * a;
        double h = r * r * r / (r * r * r * r + a * a * z * z);
        double sc = 1 + (r * x + a * y) / d1 * px + (r * y - a * x) / d1 * py + z / r * pz;
        return 0.5 * (-1 + px * px + py * py + pz * pz - 2 * h * sc * sc);
    }

    static double[] initialMomentum(double cx, double cy, double cz, double dx, double dy, double dz, double a) {
        double d = Math.sqrt(cx * cx + cy * cy + cz * cz);
        double e1x = cx / d, e1y = cy / d, e1z = cz / d;
        double cosPsi = dx * e1x + dy * e1y + dz * e1z;
        double tx = dx - cosPsi * e1x, ty = dy - cosPsi * e1y, tz = dz - cosPsi * e1z;
        double sinPsi = Math.sqrt(tx * tx + ty * ty + tz * tz);
        double e2x = 0, e2y = 0, e2z = 0;
        if (sinPsi > 1e-12) {
            e2x = tx / sinPsi;
            e2y = ty / sinPsi;
            e2z = tz / sinPsi;
        }
        double r = radius(cx, cy, cz, a);
        double d1 = r * r + a * a;
        double h = r * r * r / (r * r * r * r + a * a * cz * cz);
        double lx = (r * cx + a * cy) / d1, ly = (r * cy - a * cx) / d1, lz = cz / r;
        double lr = lx * e1x + ly * e1y + lz * e1z;
        double lt = lx * e2x + ly * e2y + lz * e2z;
        double across = sinPsi / Math.sqrt(Math.max(1 - 2 / d, 1e-6));
        double w = 1 + lt * across;
        double qa = 1 - 2 * h * lr * lr;
        double qb = -4 * h * lr * w;
        double qc = across * across - 1 - 2 * h * w * w;
        double disc = Math.sqrt(Math.max(qb * qb - 4 * qa * qc, 0));
        double pr = (-qb - disc) / (2 * qa);
        for (int sign = -1; sign <= 1; sign += 2) {
            double cand = (-qb + sign * disc) / (2 * qa);
            double s = 1 + lr * cand + lt * across;
            double along = cand - 2 * h * s * lr;
            if (along * cosPsi >= 0) {
                pr = cand;
                break;
            }
        }
        return new double[]{pr * e1x + across * e2x, pr * e1y + across * e2y, pr * e1z + across * e2z};
    }

    static final class Trace {
        boolean captured;
        boolean escaped;
        double exitX, exitY, exitZ;
        int steps;
        int crossings;
        double angularMomentum;
        double worstNullDrift;
        double worstMomentumDrift;
        final double[] crossR = new double[MAX_CROSSINGS];
        final double[] crossAngle = new double[MAX_CROSSINGS];
        final double[] crossDx = new double[MAX_CROSSINGS];
        final double[] crossDy = new double[MAX_CROSSINGS];
        final double[] crossDz = new double[MAX_CROSSINGS];
    }

    static final double STEP = 0.05;
    static final double FAR = 12;
    static final double STEP_FAR = 0.12;

    static double stepFor(double r) {
        return (r > FAR ? STEP_FAR : STEP) * Math.max(r, 2);
    }

    static Trace trace(double cx, double cy, double cz, double dx, double dy, double dz, double chi, double inner, double outer, int maxSteps) {
        Trace out = new Trace();
        double a = -chi;
        double d = Math.sqrt(cx * cx + cy * cy + cz * cz);
        double cosPsi = (dx * cx + dy * cy + dz * cz) / d;
        double sinAway = Math.sqrt(Math.max(0, 1 - cosPsi * cosPsi));
        if (cosPsi >= 0 && sinAway < Geodesic.STRAIGHT_BELOW) {
            out.escaped = true;
            out.exitX = dx;
            out.exitY = dy;
            out.exitZ = dz;
            if (outer > 0 && Math.abs(dz) > 1e-9) {
                double t = -cz / dz;
                if (t > 0) {
                    double px = cx + dx * t, py = cy + dy * t;
                    double rho2 = px * px + py * py;
                    double r = Math.sqrt(Math.max(rho2 - a * a, 0));
                    if (r >= inner && r <= outer) {
                        out.crossings = 1;
                        out.crossR[0] = r;
                        out.crossAngle[0] = Math.atan2(py, px);
                        out.crossDx[0] = dx;
                        out.crossDy[0] = dy;
                        out.crossDz[0] = dz;
                    }
                }
            }
            return out;
        }
        double[] p0 = initialMomentum(cx, cy, cz, dx, dy, dz, a);
        double[] s = {cx, cy, cz, p0[0], p0[1], p0[2]};
        out.angularMomentum = cx * p0[1] - cy * p0[0];
        double rCapture = 1.02 * horizon(chi);
        double escapeR = 4 * d + 100;
        double[] k1 = new double[6], k2 = new double[6], k3 = new double[6], k4 = new double[6], tmp = new double[6], next = new double[6];
        double prevZ = s[2];
        for (int i = 0; i < maxSteps; i++) {
            double r = radius(s[0], s[1], s[2], a);
            double h = stepFor(r);
            derivative(s, a, k1);
            for (int j = 0; j < 6; j++) tmp[j] = s[j] + 0.5 * h * k1[j];
            derivative(tmp, a, k2);
            for (int j = 0; j < 6; j++) tmp[j] = s[j] + 0.5 * h * k2[j];
            derivative(tmp, a, k3);
            for (int j = 0; j < 6; j++) tmp[j] = s[j] + h * k3[j];
            derivative(tmp, a, k4);
            for (int j = 0; j < 6; j++) next[j] = s[j] + h / 6 * (k1[j] + 2 * k2[j] + 2 * k3[j] + k4[j]);
            out.steps = i + 1;
            double rn = radius(next[0], next[1], next[2], a);
            out.worstNullDrift = Math.max(out.worstNullDrift, Math.abs(hamiltonian(next, a)));
            out.worstMomentumDrift = Math.max(out.worstMomentumDrift, Math.abs(next[0] * next[4] - next[1] * next[3] - out.angularMomentum));
            if (rn < rCapture) {
                out.captured = true;
                return out;
            }
            if (outer > 0 && out.crossings < MAX_CROSSINGS && prevZ * next[2] < 0) {
                double frac = prevZ / (prevZ - next[2]);
                double xc = s[0] + (next[0] - s[0]) * frac;
                double yc = s[1] + (next[1] - s[1]) * frac;
                double rc = Math.sqrt(Math.max(xc * xc + yc * yc - a * a, 0));
                if (rc >= inner && rc <= outer) {
                    double[] mid = new double[6];
                    for (int j = 0; j < 6; j++) mid[j] = s[j] + (next[j] - s[j]) * frac;
                    double[] v = new double[6];
                    derivative(mid, a, v);
                    double l = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
                    int k = out.crossings++;
                    out.crossR[k] = rc;
                    out.crossAngle[k] = Math.atan2(yc, xc);
                    out.crossDx[k] = v[0] / l;
                    out.crossDy[k] = v[1] / l;
                    out.crossDz[k] = v[2] / l;
                }
            }
            System.arraycopy(next, 0, s, 0, 6);
            prevZ = s[2];
            if (rn > escapeR) {
                out.escaped = true;
                double[] v = new double[6];
                derivative(s, a, v);
                double l = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
                out.exitX = v[0] / l;
                out.exitY = v[1] / l;
                out.exitZ = v[2] / l;
                return out;
            }
        }
        out.captured = true;
        return out;
    }
}
