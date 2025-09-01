package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.LocationNotFoundException;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.webapp.CustomMediaType;
import ar.edu.itba.paw.webapp.dto.UserDto;
import ar.edu.itba.paw.webapp.form.RecoverPasswordEmailForm;
import ar.edu.itba.paw.webapp.form.RecoverPasswordForm;
import ar.edu.itba.paw.webapp.form.UserEditForm;
import ar.edu.itba.paw.webapp.form.UserRegisterForm;
import ar.edu.itba.paw.webapp.utils.ControllerUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.*;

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
    @Path("/{user_id:\\d+}")
    @Produces(CustomMediaType.APPLICATION_USER_JSON)
    public Response getUser(@PathParam("user_id") final int userId, @Context final Request request) {
        final User user = userService.findById(userId).orElseThrow(UserNotFoundException::new);
        return ControllerUtils.buildUsingETag(request, user.hashCode(), () -> UserDto.fromUser(uriInfo, user));
    }

    @POST
    @Consumes(CustomMediaType.APPLICATION_USER_JSON)
    public Response createUser(@Valid @NotNull final UserRegisterForm userForm) {
        final Location location = locationService.findById(userForm.getLocationId()).orElseThrow(LocationNotFoundException::new);
        final User user = userService.create(userForm.getEmail(), userForm.getPassword(), userForm.getFirstName(), userForm.getLastName(), location);
        LOGGER.info("User created: {}", user.getId());
        return Response.created(uriInfo.getBaseUriBuilder().path("api/users").path(String.valueOf(user.getId())).build()).build();
    }

    @PATCH
    @Path("/{user_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_USER_JSON)
    public Response updateUser(
            @PathParam("user_id") final int userId,
            @Valid @NotNull final UserEditForm userForm) {
        final Location location = locationService.findById(userForm.getLocationId()).orElseThrow(LocationNotFoundException::new);
        userService.edit(userId, userForm.getFirstName(), userForm.getLastName(), location);
        LOGGER.info("User updated: {}", userId);
        return Response.noContent().build();
    }

    @POST
    @Consumes(CustomMediaType.APPLICATION_USER_PASSWORD_JSON)
    public Response createRecoverPasswordToken(@Valid @NotNull final RecoverPasswordEmailForm form) {
        userService.sendRecoverPasswordToken(form.getEmail());
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{user_id:\\d+}")
    @Consumes(CustomMediaType.APPLICATION_USER_PASSWORD_JSON)
    public Response recoverPassword(@PathParam("user_id") final int userId, @Valid @NotNull final RecoverPasswordForm form) {
        userService.recoverPassword(userId, form.getPassword());
        return Response.noContent().build();
    }

}
