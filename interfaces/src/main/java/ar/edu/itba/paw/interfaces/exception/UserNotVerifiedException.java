package ar.edu.itba.paw.interfaces.exception;

import ar.edu.itba.paw.interfaces.exception.base.CustomRuntimeException;
import ar.edu.itba.paw.interfaces.exception.utils.ExceptionUtils;

public class UserNotVerifiedException extends CustomRuntimeException {

    public UserNotVerifiedException() {
        super(ExceptionUtils.SC_NOT_VERIFIED, "exceptions.user.notVerified");
    }

}
