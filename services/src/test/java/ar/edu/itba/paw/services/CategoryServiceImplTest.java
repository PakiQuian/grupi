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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// TODO: reimplementar estos tests
//@RunWith(MockitoJUnitRunner.class)
//public class CategoryServiceImplTest {
//
//    private static final int ID = 1;
//    private static final String NAME = "name";
//    private static final String ICON_NAME = "iconName";
//
//    @InjectMocks
//    private CategoryServiceImpl categoryService;
//
//    @Mock
//    private CategoryDao mockDao;
//
//    @Test
//    public void testFindById() {
//        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new Category(ID, NAME, ICON_NAME)));
//
//        Optional<Category> maybeCategory = categoryService.findById(ID);
//
//        Assert.assertNotNull(maybeCategory);
//        Assert.assertTrue(maybeCategory.isPresent());
//        Assert.assertEquals(ID, maybeCategory.get().getId());
//        Assert.assertEquals(NAME, maybeCategory.get().getName());
//        Assert.assertEquals(ICON_NAME, maybeCategory.get().getIconName());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());
//
//        Optional<Category> maybeCategory = categoryService.findById(ID);
//
//        Assert.assertNotNull(maybeCategory);
//        Assert.assertFalse(maybeCategory.isPresent());
//    }
//
//    @Test
//    public void testGetAll() {
//        List<Category> categories = new ArrayList<>();
//        categories.add(new Category(ID, NAME, ICON_NAME));
//
//        Mockito.when(mockDao.getAll()).thenReturn(categories);
//
//        List<Category> maybeCategories = categoryService.getAll();
//
//        Assert.assertNotNull(maybeCategories);
//        Assert.assertEquals(1, maybeCategories.size());
//        Assert.assertEquals(ID, maybeCategories.getFirst().getId());
//        Assert.assertEquals(NAME, maybeCategories.getFirst().getName());
//        Assert.assertEquals(ICON_NAME, maybeCategories.getFirst().getIconName());
//    }
//
//    @Test
//    public void testGetAllEmpty() {
//        List<Category> categories = new ArrayList<>();
//
//        Mockito.when(mockDao.getAll()).thenReturn(categories);
//
//        List<Category> maybeCategories = categoryService.getAll();
//
//        Assert.assertNotNull(maybeCategories);
//        Assert.assertTrue(maybeCategories.isEmpty());
//    }
//}
