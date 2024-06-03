package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.db.Document;

import java.util.Optional;

public interface DocumentDao {

    Document create(final String name, final String fileType, final byte[] bytes);

    Optional<Document> findById(final int id);

}
