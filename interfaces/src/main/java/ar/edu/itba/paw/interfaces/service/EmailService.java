package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.*;

import java.util.List;
import java.util.Locale;

public interface EmailService {

    void sendUserRegisterEmail(final User to, final Locale locale);

    void sendUserPasswordResetEmail(final User to, final Locale locale);

    void sendCompanyRegisterEmail(final Company to, final User owner, final Locale locale);

    void sendValidationTokenEmail(final User to, final Locale locale);

    void sendRequestMadeEmail(final User to, final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale);

    void sendRequestDeletedEmail(final User to, final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale);

    void sendRequestAcceptedEmail(final User to, final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale);

    void sendRequestRejectedEmail(final User to, final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale);

    void sendRequestDeliveredEmail(final User to, final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale);

    void sendPoolFullEmail(final Pool pool, final Product product, final Company company, final User owner, final List<User> requesters, final Category category, final Location location, final Locale locale);

    void sendPoolStartsDeliveringEmail(final Pool pool, final Product product, final Company company, final User owner, final List<User> requesters, final Category category, final Location location, final Locale locale);

    void sendPoolFinishedEmail(final Pool pool, final Product product, final Company company, final User owner, final List<User> requesters, final Category category, final Location location, final Locale locale);

    void sendPoolCancelledEmail(final Pool pool, final Product product, final Company company, final User owner, final List<User> requesters, final Category category, final Location location, final Locale locale);

    void sendProductRetiredEmail(final User to, final Product product, final Category category, final Locale locale);

}
