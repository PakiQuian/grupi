package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.LocationNotFoundException;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.PoolDto;
import ar.edu.itba.paw.webapp.form.EditPoolForm;
import ar.edu.itba.paw.webapp.form.PoolForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import javax.ws.rs.core.Request;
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
            @QueryParam("order_by") @DefaultValue("p.productsRequestedCount") final String orderBy,
            @QueryParam("desc") @DefaultValue("true") final Boolean desc
    ) {
        QueryArguments poolsConditions = new QueryArguments();
        poolsConditions.put("p.product_id", productId, QueryCondition.EQUALS, false);
        poolsConditions.put("product.name", search, QueryCondition.ILIKE, false);
        poolsConditions.put("product.company_id", companyId, QueryCondition.EQUALS, false);
        poolsConditions.put("p.price", priceMin == null ? null : Math.max(priceMin, 0), QueryCondition.GREATER_EQUALS, false);
        poolsConditions.put("p.price", priceMax == null ? null : Math.max(priceMax, 0), QueryCondition.LESS_EQUALS, false);
        poolsConditions.put("p.location_id", locationId, QueryCondition.EQUALS, false);
        poolsConditions.put("product.category_id", categoryId, QueryCondition.EQUALS, false);
        if (statusStr != null && !statusStr.isEmpty()) {
            try {
                Pool.Status statusEnum = Pool.Status.valueOf(statusStr);
                int statusInt = statusEnum.ordinal();

                poolsConditions.put("p.status", statusInt, QueryCondition.EQUALS, false);

            } catch (IllegalArgumentException e) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid status value provided")
                        .build();
            }
        }
        Paginator<Pool> paginator = poolService.filter(poolsConditions, page, orderBy, desc);
        List<PoolDto> pools = paginator.getList().stream().map(PoolDto.mapper(uriInfo)).toList();
        Response.ResponseBuilder r = Response.ok(new GenericEntity<>(pools) {
                })
                .header("X-Total-Count", String.valueOf(paginator.getTotalItems()))
                .link(uriInfo.getBaseUriBuilder().path("pools").queryParam("page", 0).build(), "first")
                .link(uriInfo.getBaseUriBuilder().path("pools").queryParam("page", String.valueOf(paginator.getLastPage())).build(), "last");

        if (paginator.getPage() > 0)
            r.link(uriInfo.getBaseUriBuilder().path("pools").queryParam("page", String.valueOf(paginator.getPage() - 1)).build(), "prev");
        if (paginator.getPage() < paginator.getLastPage())
            r.link(uriInfo.getBaseUriBuilder().path("pools").queryParam("page", String.valueOf(paginator.getPage() + 1)).build(), "next");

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
        final Location location = locationService.findById(form.getLocationId()).orElseThrow(LocationNotFoundException::new);
        final Pool pool = poolService.create(form.getMinQuantity(), form.getDownPayment(), product, location);
        LOGGER.info("Pool created: {}", pool.getId());
        return Response.created(uriInfo.getBaseUriBuilder().path("api/pools").path(String.valueOf(pool.getId())).build()).build();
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
        return Response.created(uriInfo.getBaseUriBuilder().path("api/pools").path(String.valueOf(copyPool.getId())).build()).build();
    }

    @PATCH
    @Path("/{pool_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_POOL_AWAIT_JSON)
    @PreAuthorize("@accessValidator.canAwaitPool(#poolId)")
    public Response awaitPool(@PathParam("pool_id") final int poolId) {
        poolService.setStatus(poolId, Pool.Status.AVAILABLE);
        LOGGER.info("Pool status changed to AVAILABLE: {}", poolId);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{pool_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_POOL_PAUSE_JSON)
    @PreAuthorize("@accessValidator.canPausePool(#poolId)")
    public Response pausePool(@PathParam("pool_id") final int poolId) {
        poolService.setStatus(poolId, Pool.Status.PAUSED);
        LOGGER.info("Pool status changed to PAUSED: {}", poolId);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{pool_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_POOL_CANCEL_JSON)
    @PreAuthorize("@accessValidator.canCancelPool(#poolId)")
    public Response cancelPool(@PathParam("pool_id") final int poolId) {
        poolService.setStatus(poolId, Pool.Status.CANCELLED);
        LOGGER.info("Pool status changed to CANCELLED: {}", poolId);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{pool_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_POOL_DELIVER_JSON)
    @PreAuthorize("@accessValidator.canDeliverPool(#poolId)")
    public Response deliverPool(@PathParam("pool_id") final int poolId) {
        poolService.setStatus(poolId, Pool.Status.DELIVERING);
        LOGGER.info("Pool status changed to DELIVERING: {}", poolId);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{pool_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_POOL_FINISH_JSON)
    @PreAuthorize("@accessValidator.canFinishPool(#poolId)")
    public Response finishPool(@PathParam("pool_id") final int poolId) {
        poolService.setStatus(poolId, Pool.Status.FINISHED);
        LOGGER.info("Pool status changed to FINISHED: {}", poolId);
        return Response.noContent().build();
    }

}
