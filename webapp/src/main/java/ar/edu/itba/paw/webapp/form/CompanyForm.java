package ar.edu.itba.paw.webapp.form;

import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class CompanyForm {

    @Size(min = 1, max = 30)
    private String name;

    @Size(min = 1, max = 100)
    private String address;

    @Size(min = 1, max = 30)
    private String email;

    @Pattern(regexp = "15(-[0-9]{4}){2}")
    @Size(min = 1, max = 15)
    private String phone;

    @NotNull
    private MultipartFile image;

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(final String phone) {
        this.phone = phone;
    }

    public MultipartFile getImage() {
        return image;
    }

    public void setImage(final MultipartFile image) {
        this.image = image;
    }

}
