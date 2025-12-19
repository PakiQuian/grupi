package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.DocumentNotFoundException;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.exception.RequestNotFoundException;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.RequestDto;
import ar.edu.itba.paw.webapp.form.EditRequestForm;
import ar.edu.itba.paw.webapp.form.PaymentReceiptForm;
import ar.edu.itba.paw.webapp.form.RequestForm;
import ar.edu.itba.paw.webapp.form.RequestStatusForm;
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
    private final PoolService poolService;
    private final DocumentService documentService;

    @Context
    private UriInfo uriInfo;

    private final RequestService requestService;

    @Autowired
    public RequestController(final RequestService requestService, UserService userService, PoolService poolService, DocumentService documentService) {
        this.requestService = requestService;
        this.userService = userService;
        this.poolService = poolService;
        this.documentService = documentService;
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
    @PreAuthorize("@accessValidator.canCreateRequest(#form.poolId)")
    public Response createRequest(@Valid @NotNull final RequestForm form) {
        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);
        final Pool pool = poolService.findById(form.getPoolId()).orElseThrow(PoolNotFoundException::new);
        final Request request = requestService.create(form.getQuantity(), user, pool);
        LOGGER.info("Request created: {}", request.getId());
        return Response.created(uriInfo.getBaseUriBuilder().path("api/requests").path(String.valueOf(request.getId())).build()).build();
    }

    @PATCH
    @Path("/{request_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_REQUEST_EDIT_JSON)
    @PreAuthorize("hasRole('CLIENT') and @accessValidator.isRequestOwner(principal, #requestId) and @accessValidator.canEditRequest(#requestId)")
    public Response editRequest(@PathParam("request_id") final int requestId, @Valid @NotNull final EditRequestForm form) {
        requestService.edit(requestId, form.getQuantity());
        LOGGER.info("Request edited: {}", requestId);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{request_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_REQUEST_UPLOAD_DOWN_PAYMENT_JSON)
    @PreAuthorize("hasRole('CLIENT') and @accessValidator.isRequestOwner(principal, #requestId)")
    public Response uploadDownPaymentRequest(@PathParam("request_id") final int requestId, @Valid @NotNull final PaymentReceiptForm form) {
        final Document downPayment = documentService.findById(form.getDocumentId()).orElseThrow(DocumentNotFoundException::new);
        requestService.uploadDownPaymentReceipt(requestId, downPayment);
        LOGGER.info("Down payment uploaded for request: {}", requestId);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{request_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_REQUEST_UPLOAD_FINAL_PAYMENT_JSON)
    @PreAuthorize("hasRole('CLIENT') and @accessValidator.isRequestOwner(principal, #requestId)")
    public Response uploadFinalPaymentRequest(@PathParam("request_id") final int requestId, @Valid @NotNull final PaymentReceiptForm form) {
        final Document finalPayment = documentService.findById(form.getDocumentId()).orElseThrow(DocumentNotFoundException::new);
        requestService.uploadFinalPaymentReceipt(requestId, finalPayment);
        LOGGER.info("Final payment uploaded for request: {}", requestId);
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

    @PATCH
    @Path("/{request_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_REQUEST_STATUS_JSON)
    @PreAuthorize("hasRole('COMPANY_VERIFIED') and @accessValidator.isRequestPoolOwner(principal, #requestId) and @accessValidator.canChangeRequestStatus(#requestId, #form.status)")
    public Response updateRequestStatus(@PathParam("request_id") final int requestId, @Valid @NotNull final RequestStatusForm form) {
        final Request.Status newStatus = Request.Status.valueOf(form.getStatus());
        requestService.setStatus(requestId, newStatus);
        LOGGER.info("Request status changed to {}: {}", newStatus, requestId);
        return Response.noContent().build();
    }

}
