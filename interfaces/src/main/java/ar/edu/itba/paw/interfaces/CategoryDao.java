package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDao {

    Category create(final String name);

    Optional<Category> findById(final long id);

    Optional<Category> findByName(final String name);

    List<Category> getAll();

}
