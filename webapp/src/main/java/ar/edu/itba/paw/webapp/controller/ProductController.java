package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.ProductDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;

@Path("/api/products")
@Component
public class ProductController {

    @Context
    private UriInfo uriInfo;

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listProducts(@QueryParam("page") @DefaultValue("0") final int page) {
        Paginator<Product> paginator = productService.filter(new QueryArguments(), page, null, false);
        List<ProductDto> products = paginator.getList().stream().map(ProductDto.mapper(uriInfo)).toList();
        Response.ResponseBuilder r = Response.ok(new GenericEntity<>(products) {})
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
    @Produces(CustomMediaType.APPLICATION_PRODUCT)
    public Response getProduct(@PathParam("product_id") final int productId) {
        final Product product = productService.findById(productId).orElseThrow(NotFoundException::new);
        return Response.ok(ProductDto.fromProduct(uriInfo, product)).build();
    }

}
