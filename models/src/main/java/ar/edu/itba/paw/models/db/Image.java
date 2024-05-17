package ar.edu.itba.paw.models.db;

public class Image {

    private final int id;
    private final byte[] bytes;

    public Image(int id, byte[] bytes) {
        this.id = id;
        this.bytes = bytes;
    }

    public int getId() {
        return id;
    }

    public byte[] getBytes() {
        return bytes;
    }

}
