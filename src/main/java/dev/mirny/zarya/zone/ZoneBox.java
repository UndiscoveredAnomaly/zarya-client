package dev.mirny.zarya.zone;

public record ZoneBox(String dimension, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
    public static ZoneBox of(String dimension, int ax, int ay, int az, int bx, int by, int bz) {
        return new ZoneBox(dimension, Math.min(ax, bx), Math.min(ay, by), Math.min(az, bz),
                Math.max(ax, bx), Math.max(ay, by), Math.max(az, bz));
    }

    public boolean contains(String dimension, int x, int y, int z) {
        return this.dimension.equals(dimension)
                && x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    public int sizeX() {
        return maxX - minX + 1;
    }

    public int sizeY() {
        return maxY - minY + 1;
    }

    public int sizeZ() {
        return maxZ - minZ + 1;
    }

    public long volume() {
        return (long) sizeX() * sizeY() * sizeZ();
    }
}
