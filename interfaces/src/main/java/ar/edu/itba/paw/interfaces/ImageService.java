package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Image;

import java.util.Optional;

public interface ImageService {

    Image create(final byte[] bytes);

    Optional<Image> findById(final long id);

}
