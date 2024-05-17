package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Image;

import java.util.Optional;

public interface ImageService {

    Image create(final byte[] bytes);

    Optional<Image> findById(final int id);

}
