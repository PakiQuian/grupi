package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.CompanyNotFoundException;
import ar.edu.itba.paw.interfaces.exception.DocumentNotFoundException;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.CompanyService;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.CompanyDto;
import ar.edu.itba.paw.webapp.form.CompanyEditForm;
import ar.edu.itba.paw.webapp.form.CompanyRegisterForm;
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

@Path("/api/companies")
@Component
public class CompanyController {

    private static final Logger LOGGER = LoggerFactory.getLogger(CompanyController.class);
    private final DocumentService documentService;

    @Context
    private UriInfo uriInfo;

    private final CompanyService companyService;
    private final UserService userService;

    @Autowired
    public CompanyController(
            final CompanyService companyService,
            final UserService userService,
            DocumentService documentService) {
        this.companyService = companyService;
        this.userService = userService;
        this.documentService = documentService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listCompanies(
            @QueryParam("search") final String search,
            @QueryParam("owner_id") final Integer ownerId,
            @QueryParam("validated") final Boolean validated,
            @QueryParam("page") @DefaultValue("0") final int page
    ) {
        QueryArguments conditions = new QueryArguments();
        conditions.put("owner_id", ownerId, QueryCondition.EQUALS, false);
        conditions.put("name", search, QueryCondition.ILIKE, true);
        conditions.put("email", search, QueryCondition.ILIKE, false);
        conditions.put("validated", validated, QueryCondition.EQUALS, false);

        Paginator<Company> paginator = companyService.filter(conditions, page);
        List<CompanyDto> companies = paginator.getList().stream().map(CompanyDto.mapper(uriInfo)).toList();
        Response.ResponseBuilder r = Response.ok(new GenericEntity<>(companies) {
                })
                .header("X-Total-Count", String.valueOf(paginator.getTotalItems()))
                .link(uriInfo.getBaseUriBuilder().path("companies").queryParam("page", 0).build(), "first")
                .link(uriInfo.getBaseUriBuilder().path("companies").queryParam("page", String.valueOf(paginator.getLastPage())).build(), "last");

        if (paginator.getPage() > 0)
            r.link(uriInfo.getBaseUriBuilder().path("companies").queryParam("page", String.valueOf(paginator.getPage() - 1)).build(), "prev");
        if (paginator.getPage() < paginator.getLastPage())
            r.link(uriInfo.getBaseUriBuilder().path("companies").queryParam("page", String.valueOf(paginator.getPage() + 1)).build(), "next");

        return r.build();
    }

    @GET
    @Path("/{company_id:\\d+}")
    @Produces(CustomMediaType.APPLICATION_COMPANY_JSON)
    public Response getCompany(@PathParam("company_id") final int companyId) {
        final Company company = companyService.findById(companyId).orElseThrow(CompanyNotFoundException::new);
        return Response.ok(CompanyDto.fromCompany(uriInfo, company)).build();
    }

    @POST
    @Consumes(CustomMediaType.APPLICATION_COMPANY_JSON)
    public Response createCompany(@Valid @NotNull final CompanyRegisterForm form) {
        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);
        final Document document = documentService.findById(form.getImageId()).orElseThrow(DocumentNotFoundException::new);
        final Company company = companyService.create(form.getName(), form.getAddress(), form.getEmail(), form.getPhone(), form.getCbu(), document, user);
        LOGGER.info("Company created: {}", company.getId());
        return Response.created(uriInfo.getBaseUriBuilder().path("api/companies").path(String.valueOf(company.getId())).build()).build();
    }

    @PATCH
    @Path("/{company_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_COMPANY_UPDATE_JSON)
    @PreAuthorize("hasRole('COMPANY_UNVERIFIED') and @accessValidator.isCompanyOwner(principal, #company_id)")
    public Response updateCompany(@PathParam("company_id") final int companyId, @Valid @NotNull final CompanyEditForm form) {
        Document image = null;
        if (form.getImageId() != null)
            image = documentService.findById(form.getImageId()).orElseThrow(DocumentNotFoundException::new);
        companyService.edit(companyId, form.getAddress(), form.getEmail(), form.getPhone(), form.getCbu(), image);
        LOGGER.info("Company updated: {}", companyId);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{company_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_COMPANY_VALIDATION_JSON)
    @PreAuthorize("hasRole('ADMIN')")
    public Response validateCompany(@PathParam("company_id") final int companyId) {
        final Company company = companyService.findById(companyId).orElseThrow(CompanyNotFoundException::new);
        companyService.validate(company.getId());
        return Response.noContent().build();
    }

}
