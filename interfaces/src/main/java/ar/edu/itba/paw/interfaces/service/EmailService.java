package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.*;

import java.util.Locale;

public interface EmailService {

    void sendUserRegisterEmail(final User to, final Locale locale);

    void sendUserPasswordResetEmail(final User to, final Locale locale);

    void sendCompanyRegisterEmail(final Company to, final Locale locale);

    void sendValidationTokenEmail(final User to, final Locale locale);

    void sendRequestMadeEmail(final Request request, final Locale locale);

    void sendRequestDeletedEmail(final Request request, final Locale locale);

    void sendRequestAcceptedEmail(final Request request, final Locale locale);

    void sendRequestRejectedEmail(final Request request, final Locale locale);

    void sendRequestDeliveredEmail(final Request request, final Locale locale);

    void sendPoolFullEmail(final Pool pool, final Locale locale);

    void sendPoolStartsDeliveringEmail(final Pool pool, final Locale locale);

    void sendPoolFinishedEmail(final Pool pool, final Locale locale);

    void sendPoolCancelledEmail(final Pool pool, final Locale locale);

    void sendProductDeletedEmail(final Product product, final Locale locale);

}
