package dev.mirny.zarya.client;

import dev.mirny.zarya.panel.Station;

final class StationPose {
    private StationPose() {
    }

    static float[] move(Station station, Station.Spot spot, Station.Part part, float value, float[] data) {
        if (value == 0) return data;
        Station.Plane plane = station.plane(spot.onDeck());
        float[] out = data.clone();
        float[] pivot = part.pivot();
        if (part.motion() == Station.Motion.PUSH) {
            for (int q = 0; q + PanelModel.QUAD <= out.length; q += PanelModel.QUAD) {
                for (int v = 0; v < 4; v++) {
                    out[q + v * 5 + 1] += value * plane.cos();
                    out[q + v * 5 + 2] -= value * plane.sin();
                }
            }
            return out;
        }
        boolean turn = part.motion() == Station.Motion.TURN;
        float ax = turn ? 0 : 1;
        float ay = turn ? plane.cos() : 0;
        float az = turn ? -plane.sin() : 0;
        float c = (float) Math.cos(Math.toRadians(value));
        float s = (float) Math.sin(Math.toRadians(value));
        for (int q = 0; q + PanelModel.QUAD <= out.length; q += PanelModel.QUAD) {
            for (int v = 0; v < 4; v++) spin(out, q + v * 5, pivot, ax, ay, az, c, s);
            spin(out, q + 20, ZERO, ax, ay, az, c, s);
        }
        return out;
    }

    private static final float[] ZERO = new float[3];

    private static void spin(float[] d, int i, float[] o, float ax, float ay, float az, float c, float s) {
        float x = d[i] - o[0];
        float y = d[i + 1] - o[1];
        float z = d[i + 2] - o[2];
        float k = (ax * x + ay * y + az * z) * (1 - c);
        d[i] = o[0] + x * c + (ay * z - az * y) * s + ax * k;
        d[i + 1] = o[1] + y * c + (az * x - ax * z) * s + ay * k;
        d[i + 2] = o[2] + z * c + (ax * y - ay * x) * s + az * k;
    }
}
