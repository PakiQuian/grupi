package ar.edu.itba.paw.webapp.form.utils;

public class Error {

    private boolean error = false;

    public Error() {}

    public Error(boolean error) {
        this.error = error;
    }

    public boolean getError() {
        return error;
    }

}
