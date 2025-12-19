package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.RequestNotFoundException;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.auth.AccessValidator;
import ar.edu.itba.paw.webapp.dto.RequestDto;
import ar.edu.itba.paw.webapp.form.RequestForm;
import ar.edu.itba.paw.webapp.form.RequestPatchForm;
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

@Path("/api/requests")
@Component
public class RequestController {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestController.class);
    private final UserService userService;
    private final AccessValidator accessValidator;

    @Context
    private UriInfo uriInfo;

    private final RequestService requestService;

    @Autowired
    public RequestController(final RequestService requestService, UserService userService, AccessValidator accessValidator) {
        this.requestService = requestService;
        this.userService = userService;
        this.accessValidator = accessValidator;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listRequests(
            @QueryParam("search") final String search,
            @QueryParam("company_id") final Integer companyId,
            @QueryParam("product_id") final Integer productId,
            @QueryParam("pool_status") final String poolStatusStr,
            @QueryParam("status") final String requestStatusStr,
            @QueryParam("pool_id") final Integer poolId,
            @QueryParam("user_id") final Integer userId,
            @QueryParam("page") @DefaultValue("0") final int page,
            @QueryParam("order_by") @DefaultValue("id") final String orderBy,
            @QueryParam("desc") @DefaultValue("false") final Boolean desc
    ) {

        Paginator<Request> paginator = requestService.filter(search, companyId, productId, poolStatusStr, requestStatusStr, poolId, userId, page, orderBy, desc);
        List<RequestDto> requests = paginator.getList().stream().map(RequestDto.mapper(uriInfo)).toList();
        UriBuilder uriBuilder = uriInfo.getRequestUriBuilder();
        Response.ResponseBuilder r = Response.ok(new GenericEntity<>(requests) {
                })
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
    @Path("/{request_id:\\d+}")
    @Produces(CustomMediaType.APPLICATION_REQUEST_JSON)
    public Response getRequest(@PathParam("request_id") final int requestId, @Context final javax.ws.rs.core.Request request) {
        final Request requestEntity = requestService.findById(requestId).orElseThrow(RequestNotFoundException::new);
        return Response.ok(RequestDto.fromRequest(uriInfo, requestEntity)).build();
    }

    @POST
    @Consumes(CustomMediaType.APPLICATION_REQUEST_JSON)
    public Response createRequest(@Valid @NotNull final RequestForm form) {
        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);
        final Request request = requestService.create(form.getQuantity(), user, form.getPoolUri());
        LOGGER.info("Request created: {}", request.getId());
        return Response.created(uriInfo.getBaseUriBuilder().path("api/requests").path(String.valueOf(request.getId())).build()).build();
    }

    @PATCH
    @Path("/{request_id:\\d+}")
    @Consumes(MediaType.APPLICATION_JSON)
    @PreAuthorize("isAuthenticated()")
    public Response patchRequest(@PathParam("request_id") final int requestId, @Valid @NotNull final RequestPatchForm form) {
        final ar.edu.itba.paw.webapp.auth.AuthUser currentUser = (ar.edu.itba.paw.webapp.auth.AuthUser) org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        final Request request = requestService.findById(requestId).orElseThrow(RequestNotFoundException::new);

        if (form.getDownPaymentUri() != null) {
            if (!accessValidator.isRequestOwner(currentUser, String.valueOf(requestId))) {
                throw new org.springframework.security.access.AccessDeniedException("Only request owner can upload down payment");
            }
        }

        if (form.getFinalPaymentUri() != null) {
            if (!accessValidator.isRequestOwner(currentUser, String.valueOf(requestId))) {
                throw new org.springframework.security.access.AccessDeniedException("Only request owner can upload final payment");
            }
        }

        if (form.getQuantity() != null) {
            if (!accessValidator.isRequestOwner(currentUser, String.valueOf(requestId))) {
                throw new org.springframework.security.access.AccessDeniedException("Only request owner can change quantity");
            }
            if (!accessValidator.canEditRequest(String.valueOf(requestId))) {
                throw new IllegalStateException("Request cannot be edited in current state");
            }
        }

        if (form.getStatus() != null) {
            if (!accessValidator.isRequestPoolOwner(currentUser, String.valueOf(requestId))) {
                throw new org.springframework.security.access.AccessDeniedException("Only pool owner can change request status");
            }
            if (!accessValidator.canChangeRequestStatus(String.valueOf(requestId), form.getStatus())) {
                throw new IllegalStateException("Invalid status transition");
            }
        }

        requestService.patchRequest(requestId, form.getQuantity(), form.getStatus(), form.getDownPaymentUri(), form.getFinalPaymentUri());
        LOGGER.info("Request patched: {}", requestId);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{request_id:\\d+}")
    public Response deleteRequest(@PathParam("request_id") final int requestId) {
        requestService.findById(requestId).orElseThrow(RequestNotFoundException::new);
        requestService.delete(requestId);
        LOGGER.info("Request deleted: {}", requestId);
        return Response.noContent().build();
    }

}
