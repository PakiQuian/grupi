package ar.edu.itba.paw.webapp.dto;

import java.util.Objects;

import ar.edu.itba.paw.models.db.User;

public class ReviewerDto {

    private String email;
    private String firstName;
    private String lastName;

    public static ReviewerDto fromUser(User user) {
        final ReviewerDto dto = new ReviewerDto();
        dto.email = user.getEmail();
        dto.firstName = user.getFirstName();
        dto.lastName = user.getLastName();
        return dto;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, firstName, lastName);
    }

}
