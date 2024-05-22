package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.db.Image;

import java.util.Optional;

public interface ImageDao {

    Image create(final byte[] bytes);

    Optional<Image> findById(final int id);

}
