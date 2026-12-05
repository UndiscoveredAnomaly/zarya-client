package dev.mirny.zarya.client.monitor;

final class ShiftCanvas implements Canvas {
    private final Canvas inner;
    private final float shift;

    ShiftCanvas(Canvas inner, float shift) {
        this.inner = inner;
        this.shift = shift;
    }

    @Override
    public void layer(int layer) {
        inner.layer(layer);
    }

    @Override
    public void rect(float x, float y, float w, float h, int argb) {
        inner.rect(x + shift, y, w, h, argb);
    }

    @Override
    public void tri(float x0, float y0, float x1, float y1, float x2, float y2, int argb) {
        inner.tri(x0 + shift, y0, x1 + shift, y1, x2 + shift, y2, argb);
    }

    @Override
    public void text(String text, float x, float y, float scale, int argb) {
        inner.text(text, x + shift, y, scale, argb);
    }

    @Override
    public float textWidth(String text, float scale) {
        return inner.textWidth(text, scale);
    }
}
