package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.CategoryDao;
import ar.edu.itba.paw.models.db.Category;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CategoryServiceImplTest {

    private static final int CATEGORY_ID = 1;
    private static final String CATEGORY_NAME = "Electronics";
    private static final String ICON_NAME = "electronic-icon";

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Mock
    private CategoryDao categoryDao;

    private Category mockCategory;

    @Before
    public void setUp() {
        mockCategory = new Category(CATEGORY_ID, CATEGORY_NAME, ICON_NAME);
    }

    @Test
    public void testFindById() {
        when(categoryDao.findById(CATEGORY_ID)).thenReturn(Optional.of(mockCategory));

        Optional<Category> result = categoryService.findById(CATEGORY_ID);

        assertTrue(result.isPresent());
        assertEquals(mockCategory, result.get());
        verify(categoryDao, times(1)).findById(CATEGORY_ID);
    }

    @Test
    public void testFindByIdNotFound() {
        when(categoryDao.findById(CATEGORY_ID)).thenReturn(Optional.empty());

        Optional<Category> result = categoryService.findById(CATEGORY_ID);

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetAll() {
        List<Category> categories = Collections.singletonList(mockCategory);
        when(categoryDao.getAll()).thenReturn(categories);

        List<Category> result = categoryService.getAll();

        assertEquals(1, result.size());
        assertEquals(mockCategory, result.getFirst());
        verify(categoryDao, times(1)).getAll();
    }

    @Test
    public void testFilter() {
        QueryArguments conditions = new QueryArguments();
        List<Category> categories = Collections.singletonList(mockCategory);
        when(categoryDao.filter(conditions)).thenReturn(categories);

        List<Category> result = categoryService.filter(conditions);

        assertEquals(1, result.size());
        assertEquals(mockCategory, result.getFirst());
        verify(categoryDao, times(1)).filter(conditions);
    }

}

