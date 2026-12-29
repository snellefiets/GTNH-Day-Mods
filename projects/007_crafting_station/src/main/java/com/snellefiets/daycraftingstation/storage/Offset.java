package com.snellefiets.daycraftingstation.storage;

/** Where a block stands, as seen from the station. Never more than two blocks away. */
public final class Offset {

    /** One byte each for x, y and z. This is how it is saved and sent. */
    public static final int BYTES = 3;

    public final int x;
    public final int y;
    public final int z;

    public Offset(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static Offset fromBytes(byte[] bytes) {
        return new Offset(bytes[0], bytes[1], bytes[2]);
    }

    public byte[] toBytes() {
        return new byte[] { (byte) x, (byte) y, (byte) z };
    }

    /** In steps along the axes: 1 = next to it, 2 = across an edge, 3 = across a corner. */
    int distance() {
        return Math.abs(x) + Math.abs(y) + Math.abs(z);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Offset offset && offset.x == x && offset.y == y && offset.z == z;
    }

    @Override
    public int hashCode() {
        return (x * 31 + y) * 31 + z;
    }

    @Override
    public String toString() {
        return x + ", " + y + ", " + z;
    }
}
