package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.CategoryDao;
import ar.edu.itba.paw.models.db.Category;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class CategoryServiceImplTest {

    @Mock
    private CategoryDao categoryDao;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    // Tests for findById
    @Test
    public void testFindByIdExists() {
        int categoryId = 1;
        Category category = Mockito.mock(Category.class);
        Mockito.when(categoryDao.findById(categoryId)).thenReturn(Optional.of(category));

        Optional<Category> result = categoryService.findById(categoryId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(category, result.get());
        Mockito.verify(categoryDao, Mockito.times(1)).findById(categoryId);
    }

    @Test
    public void testFindByIdNotExists() {
        int categoryId = 1;
        Mockito.when(categoryDao.findById(categoryId)).thenReturn(Optional.empty());

        Optional<Category> result = categoryService.findById(categoryId);

        Assert.assertFalse(result.isPresent());
        Mockito.verify(categoryDao, Mockito.times(1)).findById(categoryId);
    }

    @Test
    public void testFindByIdWithDifferentId() {
        int categoryId = 42;
        Category category = Mockito.mock(Category.class);
        Mockito.when(categoryDao.findById(categoryId)).thenReturn(Optional.of(category));

        Optional<Category> result = categoryService.findById(categoryId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(category, result.get());
        Mockito.verify(categoryDao, Mockito.times(1)).findById(categoryId);
    }

    // Tests for getAll
    @Test
    public void testGetAllWithMultipleCategories() {
        Category category1 = Mockito.mock(Category.class);
        Category category2 = Mockito.mock(Category.class);
        Category category3 = Mockito.mock(Category.class);
        List<Category> categories = Arrays.asList(category1, category2, category3);
        Mockito.when(categoryDao.getAll()).thenReturn(categories);

        List<Category> result = categoryService.getAll();

        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        Assert.assertEquals(category1, result.get(0));
        Assert.assertEquals(category2, result.get(1));
        Assert.assertEquals(category3, result.get(2));
        Mockito.verify(categoryDao, Mockito.times(1)).getAll();
    }

    @Test
    public void testGetAllWithEmptyList() {
        List<Category> categories = Collections.emptyList();
        Mockito.when(categoryDao.getAll()).thenReturn(categories);

        List<Category> result = categoryService.getAll();

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
        Assert.assertTrue(result.isEmpty());
        Mockito.verify(categoryDao, Mockito.times(1)).getAll();
    }

    @Test
    public void testGetAllWithSingleCategory() {
        Category category = Mockito.mock(Category.class);
        List<Category> categories = Collections.singletonList(category);
        Mockito.when(categoryDao.getAll()).thenReturn(categories);

        List<Category> result = categoryService.getAll();

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(category, result.getFirst());
        Mockito.verify(categoryDao, Mockito.times(1)).getAll();
    }
}
