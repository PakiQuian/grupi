package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Location;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Objects;
import java.util.function.Function;

public class LocationDto {

    private int id;
    private String name;
    private int poolsCount;

    private URI self;
    private URI pools;
    private URI users;

    public static Function<Location, LocationDto> mapper(UriInfo uriInfo) {
        return l -> fromLocation(uriInfo, l);
    }

    public static LocationDto fromLocation(UriInfo uriInfo, Location location) {
        final LocationDto dto = new LocationDto();

        dto.id = location.getId();
        dto.name = location.getName();
        dto.poolsCount = location.getPoolsCount();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/locations").path(String.valueOf(location.getId())).build();
        dto.pools = uriInfo.getBaseUriBuilder().path("api/pools").queryParam("location_id", String.valueOf(location.getId())).build();
        dto.users = uriInfo.getBaseUriBuilder().path("api/users").queryParam("location_id", String.valueOf(location.getId())).build();

        return dto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPoolsCount() {
        return poolsCount;
    }

    public void setPoolsCount(int poolsCount) {
        this.poolsCount = poolsCount;
    }

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    public URI getPools() {
        return pools;
    }

    public void setPools(URI pools) {
        this.pools = pools;
    }

    public URI getUsers() {
        return users;
    }

    public void setUsers(URI users) {
        this.users = users;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, poolsCount, self, pools, users);
    }

}
