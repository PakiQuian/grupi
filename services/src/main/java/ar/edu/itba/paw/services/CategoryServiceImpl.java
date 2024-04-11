package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CategoryDao;
import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.models.Category;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryDao categoryDao;

    @Override
    public Optional<Category> findById(final long id) {
        return categoryDao.findById(id);
    }

    @Override
    public Optional<Category> findByName(final String name) {
        return categoryDao.findByName(name);
    }

    @Override
    public List<Category> getAll() {
        return categoryDao.getAll();
    }

}
