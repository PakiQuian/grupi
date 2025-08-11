package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.LocationNotFoundException;
import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.webapp.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriInfo;
import java.util.Optional;

@Path("/api/users")
@Component
public class UserController {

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

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createUser(final UserDto userDto) {
        final Location location = locationService.findById(userDto.getLocationId()).orElseThrow(LocationNotFoundException::new);
        final User user = userService.create(userDto.getEmail(), userDto.getPassword(), userDto.getFirstName(), userDto.getFirstName(), location);
        return Response.created(uriInfo.getBaseUriBuilder().path("users").path(String.valueOf(user.getId())).build()).build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUser(@PathParam("id") final int id) {
        Optional<UserDto> user = userService.findById(id).map(UserDto.mapper(uriInfo));
        if (user.isEmpty())
            return Response.status(Status.NOT_FOUND).build();
        return Response.ok(user.get()).build();
    }

}
