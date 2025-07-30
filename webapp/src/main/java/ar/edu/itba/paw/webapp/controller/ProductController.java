package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.net.URI;

@Path("/products-api")
@Component
public class ProductController {

    private ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listProducts(@QueryParam("page") @DefaultValue("1") final int page) {
        Paginator<Product> products = productService.filter(new QueryArguments(), page, null, false);
        return Response.ok(new GenericEntity<>(products.getList()) {})
                .link(URI.create(""), "prev").link(URI.create(""), "next")
                .link(URI.create(""), "first").link(URI.create(""), "last")
                .build();
    }

}
