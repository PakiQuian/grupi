package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.LocationNotFoundException;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.LocationService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.ReviewerDto;
import ar.edu.itba.paw.webapp.dto.UserDto;
import ar.edu.itba.paw.webapp.form.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.util.List;

@Path("/api/users")
@Component
public class UserController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserController.class);

    @Context
    private UriInfo uriInfo;

    private final UserService userService;
    private final LocationService locationService;

    @Autowired
    public UserController(
            final UserService userService,
            final LocationService locationService
    ) {
        this.userService = userService;
        this.locationService = locationService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listUsers(
            @QueryParam("search") final String search,
            @QueryParam("validated") final Boolean validated,
            @QueryParam("page") @DefaultValue("0") final int page
    ) {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("validated", validated, QueryCondition.EQUALS, false);
        conditions.put("full_name", search, QueryCondition.ILIKE, true);
        conditions.put("email", search, QueryCondition.ILIKE, false);

        Paginator<User> paginator = userService.filter(conditions, page);
        List<UserDto> users = paginator.getList().stream().map(UserDto.mapper(uriInfo)).toList();
        UriBuilder uriBuilder = uriInfo.getRequestUriBuilder();
        Response.ResponseBuilder r = Response.ok(new GenericEntity<>(users) {

                }).header("X-Total-Count", paginator.getTotalItems())
                .link(uriBuilder.clone().replaceQueryParam("page", 0).build(), "first")
                .link(uriBuilder.clone().replaceQueryParam("page", paginator.getLastPage()).build(), "last");

        if (paginator.getPage() > 0)
            r.link(uriBuilder.clone().replaceQueryParam("page", paginator.getPage() - 1).build(), "prev");
        if (paginator.getPage() < paginator.getLastPage())
            r.link(uriBuilder.clone().replaceQueryParam("page", paginator.getPage() + 1).build(), "next");

        return r.build();
    }

    @HEAD
    @Produces(CustomMediaType.APPLICATION_USER_JSON)
    public Response headUsers() {
        return Response.noContent().build();
    }

    @GET
    @Path("/{user_id:\\d+}")
    @Produces(CustomMediaType.APPLICATION_USER_JSON)
    @PreAuthorize("hasRole('ADMIN') or hasRole('COMPANY_VERIFIED') or (hasRole('CLIENT') and @accessValidator.isUserSelf(principal, #userId))")
    public Response getUser(@PathParam("user_id") final int userId, @Context final Request request) {
        final User user = userService.findById(userId).orElseThrow(UserNotFoundException::new);
        return Response.ok(UserDto.fromUser(uriInfo, user)).build();
    }

    @GET
    @Path("/{user_id:\\d+}")
    @Produces(CustomMediaType.APPLICATION_USER_REVIEWER_JSON)
    public Response getReviewer(@PathParam("user_id") final int userId) {
        final User user = userService.findById(userId).orElseThrow(UserNotFoundException::new);
        return Response.ok(ReviewerDto.fromUser(user)).build();
    }

    @POST
    @Consumes(CustomMediaType.APPLICATION_USER_JSON)
    public Response createUser(@Valid @NotNull final UserRegisterForm form) {
        final Location location = locationService.findById(form.getLocationId()).orElseThrow(LocationNotFoundException::new);
        String requestedLang = form.getPreferredLanguage();
        if (requestedLang == null || !(requestedLang.equals("es") || requestedLang.equals("en")))
            requestedLang = LocaleContextHolder.getLocale().getLanguage();
        if (!(requestedLang.equals("es") || requestedLang.equals("en")))
            requestedLang = "en";
        final User user = userService.create(form.getEmail(), form.getPassword(), form.getFirstName(), form.getLastName(), location, form.getIsCompany(), requestedLang);
        LOGGER.info("User created: {}", user.getId());
        return Response.created(uriInfo.getBaseUriBuilder().path("api/users").path(String.valueOf(user.getId())).build()).build();
    }

    @PATCH
    @Path("/{user_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_USER_UPDATE_JSON)
    @PreAuthorize("hasRole('CLIENT') and @accessValidator.isUserSelf(principal, #userId)")
    public Response updateUser(@PathParam("user_id") final int userId, @Valid @NotNull final UserEditForm userForm) {
        final Location location = locationService.findById(userForm.getLocationId()).orElseThrow(LocationNotFoundException::new);
        userService.edit(userId, userForm.getFirstName(), userForm.getLastName(), location);
        LOGGER.info("User updated: {}", userId);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{user_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_USER_CHANGE_PASSWORD_JSON)
    @PreAuthorize("isAuthenticated() and @accessValidator.isUserSelf(principal, #userId)")
    public Response changePassword(@PathParam("user_id") final int userId, @Valid @NotNull final ChangePasswordForm form) {
        userService.changePassword(userId, form.getOldPassword(), form.getNewPassword());
        LOGGER.info("User password changed: {}", userId);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{user_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_USER_LANGUAGE_JSON)
    @PreAuthorize("isAuthenticated() and @accessValidator.isUserSelf(principal, #userId)")
    public Response changeLanguage(@PathParam("user_id") final int userId, @Valid @NotNull final UserLanguageForm form) {
        userService.updatePreferredLanguage(userId, form.getLanguage());
        LOGGER.info("User language changed: {} -> {}", userId, form.getLanguage());
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{user_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_USER_VALIDATION_JSON)
    @PreAuthorize("isAuthenticated() and @accessValidator.isUserSelf(principal, #userId)")
    public Response resendValidationEmail(@PathParam("user_id") final int userId) {
        userService.resendValidationEmail(userId);
        return Response.noContent().build();
    }

    @PATCH
    @Consumes(CustomMediaType.APPLICATION_USER_RECOVER_PASSWORD_JSON)
    public Response sendRecoverPasswordToken(@Valid @NotNull final RecoverPasswordEmailForm form) {
        userService.sendRecoverPasswordToken(form.getEmail());
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{user_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_USER_RECOVER_PASSWORD_JSON)
    public Response recoverPassword(@PathParam("user_id") final int userId, @Valid @NotNull final RecoverPasswordForm form) {
        userService.recoverPassword(userId, form.getPassword());
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{user_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_USER_BLOCK_JSON)
    @PreAuthorize("hasRole('ADMIN')")
    public Response blockUser(@PathParam("user_id") final int userId) {
        userService.blockUser(userId);
        return Response.noContent().build();
    }

}
