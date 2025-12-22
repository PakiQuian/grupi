package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.interfaces.exception.CategoryNotFoundException;
import ar.edu.itba.paw.interfaces.exception.DocumentNotFoundException;
import ar.edu.itba.paw.interfaces.exception.InvalidDocumentVisibilityException;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class ProductServiceImplTest {

    @Mock
    private ProductDao productDao;

    @Mock
    private DocumentService documentService;

    @Mock
    private CategoryService categoryService;

    @Mock
    private PoolService poolService;

    @Mock
    private EmailService emailService;

    @Mock
    private UserService userService;

    @InjectMocks
    private ProductServiceImpl productService;

    // Tests for create
    @Test
    public void testCreateProductSuccessfully() {
        String name = "Test Product";
        String description = "Product description";
        double price = 1000.0;
        String imageUri = "/api/documents/1";
        Company company = Mockito.mock(Company.class);
        String categoryUri = "/api/categories/2";
        Document image = Mockito.mock(Document.class);
        Category category = Mockito.mock(Category.class);
        Product product = Mockito.mock(Product.class);

        Mockito.when(image.isPublic()).thenReturn(true);
        Mockito.when(documentService.findById(1)).thenReturn(Optional.of(image));
        Mockito.when(categoryService.findById(2)).thenReturn(Optional.of(category));
        Mockito.when(productDao.create(name, description, price, image, company, category)).thenReturn(product);

        Product result = productService.create(name, description, price, imageUri, company, categoryUri);

        Assert.assertNotNull(result);
        Assert.assertEquals(product, result);
        Mockito.verify(documentService, Mockito.times(1)).findById(1);
        Mockito.verify(categoryService, Mockito.times(1)).findById(2);
        Mockito.verify(productDao, Mockito.times(1)).create(name, description, price, image, company, category);
    }

    @Test
    public void testCreateProductWithNonExistentDocument() {
        String name = "Test Product";
        String description = "Product description";
        double price = 1000.0;
        String imageUri = "/api/documents/999";
        Company company = Mockito.mock(Company.class);
        String categoryUri = "/api/categories/2";

        Mockito.when(documentService.findById(999)).thenReturn(Optional.empty());

        Assert.assertThrows(DocumentNotFoundException.class, () ->
                productService.create(name, description, price, imageUri, company, categoryUri)
        );
        Mockito.verify(documentService, Mockito.times(1)).findById(999);
    }

    @Test
    public void testCreateProductWithPrivateDocument() {
        String name = "Test Product";
        String description = "Product description";
        double price = 1000.0;
        String imageUri = "/api/documents/1";
        Company company = Mockito.mock(Company.class);
        String categoryUri = "/api/categories/2";
        Document image = Mockito.mock(Document.class);

        Mockito.when(image.isPublic()).thenReturn(false);
        Mockito.when(documentService.findById(1)).thenReturn(Optional.of(image));

        Assert.assertThrows(InvalidDocumentVisibilityException.class, () ->
                productService.create(name, description, price, imageUri, company, categoryUri)
        );
    }

    @Test
    public void testCreateProductWithNonExistentCategory() {
        String name = "Test Product";
        String description = "Product description";
        double price = 1000.0;
        String imageUri = "/api/documents/1";
        Company company = Mockito.mock(Company.class);
        String categoryUri = "/api/categories/999";
        Document image = Mockito.mock(Document.class);

        Mockito.when(image.isPublic()).thenReturn(true);
        Mockito.when(documentService.findById(1)).thenReturn(Optional.of(image));
        Mockito.when(categoryService.findById(999)).thenReturn(Optional.empty());

        Assert.assertThrows(CategoryNotFoundException.class, () ->
                productService.create(name, description, price, imageUri, company, categoryUri)
        );
    }

    // Tests for edit
    @Test
    public void testEditProductSuccessfully() {
        int productId = 1;
        String name = "Updated Product";
        String description = "Updated description";
        double price = 2000.0;
        Document image = Mockito.mock(Document.class);
        Category category = Mockito.mock(Category.class);
        Product existingProduct = Mockito.mock(Product.class);

        Mockito.when(image.isPublic()).thenReturn(true);
        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(existingProduct));

        productService.edit(productId, name, description, price, image, category);

        Mockito.verify(productDao, Mockito.times(1)).findById(productId);
        Mockito.verify(productDao, Mockito.times(1)).edit(productId, name, description, price, image, category);
    }

    @Test
    public void testEditProductWithNullImage() {
        int productId = 1;
        String name = "Updated Product";
        String description = "Updated description";
        double price = 2000.0;
        Category category = Mockito.mock(Category.class);
        Product existingProduct = Mockito.mock(Product.class);
        Document existingImage = Mockito.mock(Document.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(existingProduct));
        Mockito.when(existingProduct.getImage()).thenReturn(existingImage);
        Mockito.when(existingImage.isPublic()).thenReturn(true);

        productService.edit(productId, name, description, price, null, category);

        Mockito.verify(productDao, Mockito.times(1)).edit(productId, name, description, price, existingImage, category);
    }

    @Test
    public void testEditProductWithPrivateImage() {
        int productId = 1;
        String name = "Updated Product";
        String description = "Updated description";
        double price = 2000.0;
        Document image = Mockito.mock(Document.class);
        Category category = Mockito.mock(Category.class);
        Product existingProduct = Mockito.mock(Product.class);

        Mockito.when(image.isPublic()).thenReturn(false);
        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(existingProduct));

        Assert.assertThrows(InvalidDocumentVisibilityException.class, () ->
                productService.edit(productId, name, description, price, image, category)
        );
    }

    @Test
    public void testEditNonExistentProduct() {
        int productId = 999;
        String name = "Updated Product";
        String description = "Updated description";
        double price = 2000.0;
        Document image = Mockito.mock(Document.class);
        Category category = Mockito.mock(Category.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.empty());

        Assert.assertThrows(ProductNotFoundException.class, () ->
                productService.edit(productId, name, description, price, image, category)
        );
    }

    // Tests for patchProduct
    @Test
    public void testPatchProductWithAllFields() {
        int productId = 1;
        String name = "Patched Product";
        String description = "Patched description";
        double price = 3000.0;
        String imageUri = "/api/documents/2";
        String categoryUri = "/api/categories/3";
        Product existingProduct = Mockito.mock(Product.class);
        Document newImage = Mockito.mock(Document.class);
        Category newCategory = Mockito.mock(Category.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(existingProduct));
        Mockito.when(documentService.findById(2)).thenReturn(Optional.of(newImage));
        Mockito.when(newImage.isPublic()).thenReturn(true);
        Mockito.when(categoryService.findById(3)).thenReturn(Optional.of(newCategory));

        productService.patchProduct(productId, name, description, price, imageUri, categoryUri);

        Mockito.verify(productDao, Mockito.times(1)).edit(productId, name, description, price, newImage, newCategory);
    }

    @Test
    public void testPatchProductWithNullFields() {
        int productId = 1;
        Product existingProduct = Mockito.mock(Product.class);
        Document existingImage = Mockito.mock(Document.class);
        Category existingCategory = Mockito.mock(Category.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(existingProduct));
        Mockito.when(existingProduct.getName()).thenReturn("Existing Name");
        Mockito.when(existingProduct.getDescription()).thenReturn("Existing Description");
        Mockito.when(existingProduct.getPrice()).thenReturn(1500.0);
        Mockito.when(existingProduct.getImage()).thenReturn(existingImage);
        Mockito.when(existingProduct.getCategory()).thenReturn(existingCategory);

        productService.patchProduct(productId, null, null, null, null, null);

        Mockito.verify(productDao, Mockito.times(1)).edit(productId, "Existing Name", "Existing Description", 1500.0, existingImage, existingCategory);
    }

    @Test
    public void testPatchProductWithPrivateImage() {
        int productId = 1;
        String imageUri = "/api/documents/2";
        Product existingProduct = Mockito.mock(Product.class);
        Document newImage = Mockito.mock(Document.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(existingProduct));
        Mockito.when(documentService.findById(2)).thenReturn(Optional.of(newImage));
        Mockito.when(newImage.isPublic()).thenReturn(false);

        Assert.assertThrows(InvalidDocumentVisibilityException.class, () ->
                productService.patchProduct(productId, null, null, null, imageUri, null)
        );
    }

    // Tests for delete
    @Test
    public void testDeleteProductSuccessfully() {
        int productId = 1;
        Product product = Mockito.mock(Product.class);
        Pool pool1 = Mockito.mock(Pool.class);
        Pool pool2 = Mockito.mock(Pool.class);
        Set<Pool> pools = new HashSet<>(Arrays.asList(pool1, pool2));

        Mockito.when(pool1.getId()).thenReturn(10);
        Mockito.when(pool2.getId()).thenReturn(20);
        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getPools()).thenReturn(pools);

        productService.delete(productId);

        Mockito.verify(poolService, Mockito.times(1)).delete(10);
        Mockito.verify(poolService, Mockito.times(1)).delete(20);
        Mockito.verify(productDao, Mockito.times(1)).delete(productId);
        Mockito.verify(emailService, Mockito.times(1)).sendProductDeletedEmail(Mockito.eq(product), Mockito.any());
    }

    @Test
    public void testDeleteNonExistentProduct() {
        int productId = 999;
        Mockito.when(productDao.findById(productId)).thenReturn(Optional.empty());

        Assert.assertThrows(ProductNotFoundException.class, () ->
                productService.delete(productId)
        );
    }

    // Tests for findById
    @Test
    public void testFindByIdExists() {
        int productId = 1;
        Product product = Mockito.mock(Product.class);
        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));

        Optional<Product> result = productService.findById(productId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(product, result.get());
        Mockito.verify(productDao, Mockito.times(1)).findById(productId);
    }

    @Test
    public void testFindByIdNotExists() {
        int productId = 999;
        Mockito.when(productDao.findById(productId)).thenReturn(Optional.empty());

        Optional<Product> result = productService.findById(productId);

        Assert.assertFalse(result.isPresent());
        Mockito.verify(productDao, Mockito.times(1)).findById(productId);
    }

    // Tests for filter
    @Test
    public void testFilterWithAllParameters() {
        String search = "test";
        Integer categoryId = 1;
        Integer companyId = 2;
        Double priceMin = 100.0;
        Double priceMax = 1000.0;
        int page = 0;
        String orderBy = "price";
        boolean desc = false;
        Product product = Mockito.mock(Product.class);
        Paginator<Product> paginator = new Paginator<>(Collections.singletonList(product), page, 12, 1);

        Mockito.when(productDao.filter(search, categoryId, companyId, priceMin, priceMax, page, orderBy, desc))
                .thenReturn(paginator);

        Paginator<Product> result = productService.filter(search, categoryId, companyId, priceMin, priceMax, page, orderBy, desc);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.getList().size());
        Mockito.verify(productDao, Mockito.times(1)).filter(search, categoryId, companyId, priceMin, priceMax, page, orderBy, desc);
    }

    @Test
    public void testFilterWithNullParameters() {
        int page = 0;
        Paginator<Product> paginator = new Paginator<>();

        Mockito.when(productDao.filter(Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.eq(page), Mockito.isNull(), Mockito.anyBoolean()))
                .thenReturn(paginator);

        Paginator<Product> result = productService.filter(null, null, null, null, null, page, null, true);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getList().size());
        Mockito.verify(productDao, Mockito.times(1)).filter(Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.eq(page), Mockito.isNull(), Mockito.anyBoolean());
    }

    @Test
    public void testFilterWithNegativePage() {
        int page = -5;
        Paginator<Product> paginator = new Paginator<>();

        Mockito.when(productDao.filter(Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.eq(0), Mockito.isNull(), Mockito.anyBoolean()))
                .thenReturn(paginator);

        Paginator<Product> result = productService.filter(null, null, null, null, null, page, null, true);

        Assert.assertNotNull(result);
        Mockito.verify(productDao, Mockito.times(1)).filter(Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.isNull(), Mockito.eq(0), Mockito.isNull(), Mockito.anyBoolean());
    }

    // Tests for canDelete
    @Test
    public void testCanDeleteWhenAllPoolsCancelled() {
        int productId = 1;
        Product product = Mockito.mock(Product.class);
        Pool pool1 = Mockito.mock(Pool.class);
        Pool pool2 = Mockito.mock(Pool.class);
        Set<Pool> pools = new HashSet<>(Arrays.asList(pool1, pool2));

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getPools()).thenReturn(pools);
        Mockito.when(pool1.getStatus()).thenReturn(Pool.Status.CANCELLED);
        Mockito.when(pool2.getStatus()).thenReturn(Pool.Status.CANCELLED);

        boolean result = productService.canDelete(productId);

        Assert.assertTrue(result);
    }

    @Test
    public void testCanDeleteWhenAllPoolsFinished() {
        int productId = 1;
        Product product = Mockito.mock(Product.class);
        Pool pool1 = Mockito.mock(Pool.class);
        Pool pool2 = Mockito.mock(Pool.class);
        Set<Pool> pools = new HashSet<>(Arrays.asList(pool1, pool2));

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getPools()).thenReturn(pools);
        Mockito.when(pool1.getStatus()).thenReturn(Pool.Status.FINISHED);
        Mockito.when(pool2.getStatus()).thenReturn(Pool.Status.FINISHED);

        boolean result = productService.canDelete(productId);

        Assert.assertTrue(result);
    }

    @Test
    public void testCanDeleteWithMixedCancelledAndFinished() {
        int productId = 1;
        Product product = Mockito.mock(Product.class);
        Pool pool1 = Mockito.mock(Pool.class);
        Pool pool2 = Mockito.mock(Pool.class);
        Set<Pool> pools = new HashSet<>(Arrays.asList(pool1, pool2));

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getPools()).thenReturn(pools);
        Mockito.when(pool1.getStatus()).thenReturn(Pool.Status.CANCELLED);
        Mockito.when(pool2.getStatus()).thenReturn(Pool.Status.FINISHED);

        boolean result = productService.canDelete(productId);

        Assert.assertTrue(result);
    }

    @Test
    public void testCanDeleteWhenPoolsAvailable() {
        int productId = 1;
        Product product = Mockito.mock(Product.class);
        Pool pool = Mockito.mock(Pool.class);
        Set<Pool> pools = Collections.singleton(pool);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getPools()).thenReturn(pools);
        Mockito.when(pool.getStatus()).thenReturn(Pool.Status.AVAILABLE);

        boolean result = productService.canDelete(productId);

        Assert.assertFalse(result);
    }

    @Test
    public void testCanDeleteWhenProductNotFound() {
        int productId = 999;
        Mockito.when(productDao.findById(productId)).thenReturn(Optional.empty());

        boolean result = productService.canDelete(productId);

        Assert.assertFalse(result);
    }

    // Tests for isProductOwner
    @Test
    public void testIsProductOwnerWhenUserIsOwner() {
        int productId = 1;
        int userId = 10;
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);
        User user = Mockito.mock(User.class);
        Company userCompany = Mockito.mock(Company.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(company.getId()).thenReturn(5);
        Mockito.when(userService.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(user.getCompany()).thenReturn(userCompany);
        Mockito.when(userCompany.getId()).thenReturn(5);

        boolean result = productService.isProductOwner(productId, userId);

        Assert.assertTrue(result);
    }

    @Test
    public void testIsProductOwnerWhenUserIsNotOwner() {
        int productId = 1;
        int userId = 10;
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);
        User user = Mockito.mock(User.class);
        Company userCompany = Mockito.mock(Company.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(company.getId()).thenReturn(5);
        Mockito.when(userService.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(user.getCompany()).thenReturn(userCompany);
        Mockito.when(userCompany.getId()).thenReturn(99);

        boolean result = productService.isProductOwner(productId, userId);

        Assert.assertFalse(result);
    }

    @Test
    public void testIsProductOwnerWhenUserHasNoCompany() {
        int productId = 1;
        int userId = 10;
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);
        User user = Mockito.mock(User.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(userService.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(user.getCompany()).thenReturn(null);

        boolean result = productService.isProductOwner(productId, userId);

        Assert.assertFalse(result);
    }

    @Test
    public void testIsProductOwnerWhenProductNotFound() {
        int productId = 999;
        int userId = 10;

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.empty());

        boolean result = productService.isProductOwner(productId, userId);

        Assert.assertFalse(result);
    }

    @Test
    public void testIsProductOwnerWhenUserNotFound() {
        int productId = 1;
        int userId = 999;
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(userService.findById(userId)).thenReturn(Optional.empty());

        boolean result = productService.isProductOwner(productId, userId);

        Assert.assertFalse(result);
    }

    // Tests for isProductCompanyOwner
    @Test
    public void testIsProductCompanyOwnerWhenMatches() {
        int productId = 1;
        int companyId = 5;
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(company.getId()).thenReturn(5);

        boolean result = productService.isProductCompanyOwner(productId, companyId);

        Assert.assertTrue(result);
    }

    @Test
    public void testIsProductCompanyOwnerWhenDoesNotMatch() {
        int productId = 1;
        int companyId = 5;
        Product product = Mockito.mock(Product.class);
        Company company = Mockito.mock(Company.class);

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(product.getCompany()).thenReturn(company);
        Mockito.when(company.getId()).thenReturn(99);

        boolean result = productService.isProductCompanyOwner(productId, companyId);

        Assert.assertFalse(result);
    }

    @Test
    public void testIsProductCompanyOwnerWhenProductNotFound() {
        int productId = 999;
        int companyId = 5;

        Mockito.when(productDao.findById(productId)).thenReturn(Optional.empty());

        boolean result = productService.isProductCompanyOwner(productId, companyId);

        Assert.assertFalse(result);
    }
}
