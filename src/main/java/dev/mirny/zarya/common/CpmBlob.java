package dev.mirny.zarya.common;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public record CpmBlob(byte[] dataBlock, byte[] overflow, String link) {
    private static final int MAGIC = 0x5A43504D;

    public static byte[] encode(byte[] dataBlock, byte[] overflow, String link) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DataOutputStream data = new DataOutputStream(out);
        data.writeInt(MAGIC);
        data.writeInt(dataBlock.length);
        data.write(dataBlock);
        data.writeInt(overflow.length);
        data.write(overflow);
        byte[] linkBytes = link.getBytes(StandardCharsets.UTF_8);
        data.writeShort(linkBytes.length);
        data.write(linkBytes);
        return out.toByteArray();
    }

    public static CpmBlob decode(byte[] bytes) throws IOException {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes));
        if (in.readInt() != MAGIC) throw new IOException("Not a model upload");
        byte[] dataBlock = readPart(in, bytes.length, ModelLimits.MAX_CPM_DATA_BLOCK);
        byte[] overflow = readPart(in, bytes.length, ModelLimits.MAX_CPM);
        int linkLength = in.readUnsignedShort();
        if (linkLength > ModelLimits.MAX_LINK || linkLength > in.available()) throw new IOException("Bad link");
        byte[] linkBytes = new byte[linkLength];
        in.readFully(linkBytes);
        if (in.available() != 0) throw new IOException("Trailing data");
        String link = new String(linkBytes, StandardCharsets.UTF_8);
        if (dataBlock.length == 0) throw new IOException("No model data");
        if (overflow.length > 0 && link.indexOf(':') <= 0) throw new IOException("Bad link");
        return new CpmBlob(dataBlock, overflow, link);
    }

    private static byte[] readPart(DataInputStream in, int total, int max) throws IOException {
        int length = in.readInt();
        if (length < 0 || length > max || length > in.available()) throw new IOException("Bad part length");
        byte[] part = new byte[length];
        in.readFully(part);
        return part;
    }
}
