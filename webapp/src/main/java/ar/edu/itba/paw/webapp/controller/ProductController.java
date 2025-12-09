package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.*;
import ar.edu.itba.paw.interfaces.service.CategoryService;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.ProductDto;
import ar.edu.itba.paw.webapp.form.ProductCreateForm;
import ar.edu.itba.paw.webapp.form.ProductEditForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;

@Path("/api/products")
@Component
public class ProductController {

    @Context
    private UriInfo uriInfo;

    private final ProductService productService;
    private final CategoryService categoryService;
    private final DocumentService documentService;
    private final UserService userService;

    @Autowired
    public ProductController(final ProductService productService, final CategoryService categoryService, final DocumentService documentService, final UserService userService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.documentService = documentService;
        this.userService = userService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listProducts(
            @QueryParam("search") final String search,
            @QueryParam("category_id") final Integer categoryId,
            @QueryParam("company_id") final Integer companyId,
            @QueryParam("price_min") final Double priceMin,
            @QueryParam("price_max") final Double priceMax,
            @QueryParam("page") @DefaultValue("0") final int page,
            @QueryParam("order_by") @DefaultValue("price") final String orderBy,
            @QueryParam("desc") @DefaultValue("true") final Boolean desc
    ) {
        QueryArguments productsConditions = new QueryArguments();
        productsConditions.put("name", search, QueryCondition.ILIKE, false);
        productsConditions.put("category_id", categoryId, QueryCondition.EQUALS, false);
        productsConditions.put("company_id", companyId, QueryCondition.EQUALS, false);
        productsConditions.put("price", priceMin == null ? null : Math.max(priceMin, 0), QueryCondition.GREATER_EQUALS, false);
        productsConditions.put("price", priceMax == null ? null : Math.max(priceMax, 0), QueryCondition.LESS_EQUALS, false);
        productsConditions.put("active", true, QueryCondition.EQUALS, false);

        Paginator<Product> paginator = productService.filter(productsConditions, page, orderBy, desc);
        List<ProductDto> products = paginator.getList().stream().map(ProductDto.mapper(uriInfo)).toList();
        Response.ResponseBuilder r = Response.ok(new GenericEntity<>(products) {
                })
                .header("X-Total-Count", String.valueOf(paginator.getTotalItems()))
                .link(uriInfo.getBaseUriBuilder().path("products").queryParam("page", 0).build(), "first")
                .link(uriInfo.getBaseUriBuilder().path("products").queryParam("page", String.valueOf(paginator.getLastPage())).build(), "last");

        if (paginator.getPage() > 0)
            r.link(uriInfo.getBaseUriBuilder().path("products").queryParam("page", String.valueOf(paginator.getPage() - 1)).build(), "prev");
        if (paginator.getPage() < paginator.getLastPage())
            r.link(uriInfo.getBaseUriBuilder().path("products").queryParam("page", String.valueOf(paginator.getPage() + 1)).build(), "next");

        return r.build();
    }

    @GET
    @Path("/{product_id:\\d+}")
    @Produces(CustomMediaType.APPLICATION_PRODUCT_JSON)
    public Response getProduct(@PathParam("product_id") final int productId) {
        final Product product = productService.findById(productId).orElseThrow(NotFoundException::new);
        return Response.ok(ProductDto.fromProduct(uriInfo, product)).build();
    }

    @POST
    @Consumes(CustomMediaType.APPLICATION_PRODUCT_JSON)
    public Response createProduct(@Valid @NotNull final ProductCreateForm form) {
        final Category category = categoryService.findById(form.getCategoryId()).orElseThrow(CategoryNotFoundException::new);
        final Document image = documentService.findById(form.getImageId()).orElseThrow(DocumentNotFoundException::new);
        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);
        final Company company = user.getCompany();

        if (company == null)
            throw new CompanyInfoNotFilledException();
        if (!company.isValidated())
            throw new CompanyNotValidatedException();

        final Product product = productService.create(form.getName(), form.getDescription(), form.getPrice(), image, company, category);
        return Response.created(uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(product.getId())).build()).build();
    }

    @PATCH
    @Path("/{product_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_PRODUCT_UPDATE_JSON)
    public Response editProduct(@PathParam("product_id") final int productId, @Valid @NotNull ProductEditForm form) {
        final Category category = categoryService.findById(form.getCategoryId()).orElseThrow(CategoryNotFoundException::new);
        Document image = null;
        if (form.getImageId() != null)
            image = documentService.findById(form.getImageId()).orElseThrow(DocumentNotFoundException::new);
        productService.edit(productId, form.getName(), form.getDescription(), form.getPrice(), image, category);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{product_id:\\d+}")
    public Response deleteProduct(@PathParam("product_id") final int productId) {
        productService.findById(productId).orElseThrow(ProductNotFoundException::new);
        productService.delete(productId);
        return Response.noContent().build();
    }

}
