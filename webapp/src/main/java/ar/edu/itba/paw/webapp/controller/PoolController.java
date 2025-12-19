package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.LocationNotFoundException;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.LocationService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.PoolDto;
import ar.edu.itba.paw.webapp.form.EditPoolForm;
import ar.edu.itba.paw.webapp.form.PoolForm;
import ar.edu.itba.paw.webapp.form.PoolStatusForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;

@Path("/api/pools")
@Component
public class PoolController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PoolController.class);

    @Context
    private UriInfo uriInfo;

    private final PoolService poolService;
    private final ProductService productService;
    private final LocationService locationService;

    @Autowired
    public PoolController(
            final PoolService poolService,
            final ProductService productService,
            final LocationService locationService
    ) {
        this.poolService = poolService;
        this.productService = productService;
        this.locationService = locationService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listPools(
            @QueryParam("product_id") final Integer productId,
            @QueryParam("search") final String search,
            @QueryParam("status") final String statusStr,
            @QueryParam("company_id") final Integer companyId,
            @QueryParam("price_min") final Double priceMin,
            @QueryParam("price_max") final Double priceMax,
            @QueryParam("location_id") final Integer locationId,
            @QueryParam("category_id") final Integer categoryId,
            @QueryParam("page") @DefaultValue("0") final int page,
            @QueryParam("order_by") @DefaultValue("products_requested_count") final String orderBy,
            @QueryParam("desc") @DefaultValue("true") final Boolean desc
    ) {
        Paginator<Pool> paginator = poolService.filter(
                productId,
                search,
                statusStr,
                companyId,
                priceMin,
                priceMax,
                locationId,
                categoryId,
                page,
                orderBy,
                desc
        );
        List<PoolDto> pools = paginator.getList().stream().map(PoolDto.mapper(uriInfo)).toList();
        UriBuilder uriBuilder = uriInfo.getRequestUriBuilder();
        Response.ResponseBuilder r = Response.ok(new GenericEntity<>(pools) {})
                .header("X-Total-Count", String.valueOf(paginator.getTotalItems()))
                .link(uriBuilder.clone().replaceQueryParam("page", 0).build(), "first")
                .link(uriBuilder.clone().replaceQueryParam("page", paginator.getLastPage()).build(), "last");

        if (paginator.getPage() > 0)
            r.link(uriBuilder.clone().replaceQueryParam("page", paginator.getPage() - 1).build(), "prev");
        if (paginator.getPage() < paginator.getLastPage())
            r.link(uriBuilder.clone().replaceQueryParam("page", paginator.getPage() + 1).build(), "next");

        return r.build();
    }

    @GET
    @Path("/{pool_id:\\d+}")
    @Produces(CustomMediaType.APPLICATION_POOL_JSON)
    public Response getPool(@PathParam("pool_id") final int poolId, @Context final Request request) {
        final Pool pool = poolService.findById(poolId).orElseThrow(PoolNotFoundException::new);
        return Response.ok(PoolDto.fromPool(uriInfo, pool)).build();
    }

    @POST
    @Consumes(CustomMediaType.APPLICATION_POOL_JSON)
    @PreAuthorize("@accessValidator.isProductOwner(principal, #form.productId)")
    public Response createPool(@Valid @NotNull final PoolForm form) {
        final Product product = productService.findById(form.getProductId()).orElseThrow(ProductNotFoundException::new);
        final Location location = locationService.findById(form.getLocationId())
                .orElseThrow(LocationNotFoundException::new);
        final Pool pool = poolService.create(form.getMinQuantity(), form.getDownPayment(), product, location);
        LOGGER.info("Pool created: {}", pool.getId());
        return Response.created(uriInfo.getBaseUriBuilder().path("api/pools").path(String.valueOf(pool.getId()))
                .build()).build();
    }

    @PATCH
    @Path("/{pool_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_POOL_UPDATE_JSON)
    @PreAuthorize("@accessValidator.canEditPool(#poolId)")
    public Response updatePool(@PathParam("pool_id") final int poolId, @Valid @NotNull final EditPoolForm form) {
        poolService.edit(poolId, form.getMinQuantity());
        LOGGER.info("Pool updated: {}", poolId);
        return Response.noContent().build();
    }

    @POST
    @Path("/{pool_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_POOL_COPY_JSON)
    public Response copyPool(@PathParam("pool_id") final int poolId) {
        final Pool copyPool = poolService.copy(poolId);
        LOGGER.info("Pool copied: {} -> {}", poolId, copyPool.getId());
        return Response.created(uriInfo.getBaseUriBuilder().path("api/pools").path(String.valueOf(copyPool.getId()))
                .build()).build();
    }

    @PATCH
    @Path("/{pool_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_POOL_STATUS_JSON)
    @PreAuthorize("@accessValidator.canChangePoolStatus(#poolId, #form.status)")
    public Response updatePoolStatus(
            @PathParam("pool_id") final int poolId,
            @Valid @NotNull final PoolStatusForm form
    ) {
        final Pool.Status newStatus = Pool.Status.valueOf(form.getStatus());
        poolService.setStatus(poolId, newStatus);
        LOGGER.info("Pool status changed to {}: {}", newStatus, poolId);
        return Response.noContent().build();
    }

}
