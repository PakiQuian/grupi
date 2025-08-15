package ar.edu.itba.paw.webapp;

public final class CustomMediaType {

    public static final String APPLICATION_USER = "application/vnd.grupi.user.v1+json";

    private CustomMediaType() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

}
