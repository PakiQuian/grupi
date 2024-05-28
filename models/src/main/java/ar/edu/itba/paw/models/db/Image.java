package ar.edu.itba.paw.models.db;

import javax.persistence.*;

@Entity
@Table(name = "images")
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "image_id_seq")
    @SequenceGenerator(sequenceName = "image_id_seq", name = "image_id_seq", allocationSize = 1)
    private int id;

    @Column(nullable = false)
    private byte[] bytes;

    /* default */ protected Image() {
    }

    public Image(byte[] bytes) {
        this.bytes = bytes;
    }

    public int getId() {
        return id;
    }

    public byte[] getBytes() {
        return bytes;
    }

}
