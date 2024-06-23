package ar.edu.itba.paw.webapp.form;

import org.springframework.lang.Nullable;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class ReportForm {

    @NotNull
    @Size(min = 1, max = 1024)
    private String description;

    @Nullable
    private String nextURL;

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    @Nullable
    public String getNextURL() {
        return nextURL;
    }

    public void setNextURL(final String nextURL) {
        this.nextURL = nextURL;
    }

}
