package ar.edu.itba.paw.models.db;

import javax.persistence.*;

@Entity
@Table(name = "images")
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "images_id_seq")
    @SequenceGenerator(sequenceName = "images_id_seq", name = "images_id_seq", allocationSize = 1)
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
