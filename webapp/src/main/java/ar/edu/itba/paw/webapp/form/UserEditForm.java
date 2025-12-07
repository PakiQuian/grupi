package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.LocationIdExists;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class UserEditForm {

    @NotNull
    @Size(min = 1, max = 30)
    private String firstName;

    @NotNull
    @Size(min = 1, max = 30)
    private String lastName;

    @LocationIdExists
    private Integer locationId;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(final String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

    public Integer getLocationId() {
        return locationId;
    }

    public void setLocationId(final Integer locationId) {
        this.locationId = locationId;
    }

}
