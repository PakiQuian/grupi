package ar.edu.itba.paw.webapp;

public abstract class CustomMediaType {

    // USERS
    public static final String APPLICATION_USER_JSON = "application/vnd.grupi.user.v1+json";
    public static final String APPLICATION_USER_PASSWORD_JSON = "application/vnd.grupi.user.password.v1+json";

    // PRODUCTS
    public static final String APPLICATION_PRODUCT_JSON = "application/vnd.grupi.product.v1+json";

    // DOCUMENTS
    public static final String APPLICATION_DOCUMENT_JSON = "application/vnd.grupi.document.v1+json";

    // COMPANIES
    public static final String APPLICATION_COMPANY_JSON = "application/vnd.grupi.company.v1+json";

    // POOLS
    public static final String APPLICATION_POOL_JSON = "application/vnd.grupi.pool.v1+json";
    public static final String APPLICATION_POOL_COPY_JSON = "application/vnd.grupi.pool.copy.v1+json";
    public static final String APPLICATION_POOL_AWAIT_JSON = "application/vnd.grupi.pool.await.v1+json";
    public static final String APPLICATION_POOL_PAUSE_JSON = "application/vnd.grupi.pool.pause.v1+json";
    public static final String APPLICATION_POOL_CANCEL_JSON = "application/vnd.grupi.pool.cancel.v1+json";
    public static final String APPLICATION_POOL_DELIVER_JSON = "application/vnd.grupi.pool.deliver.v1+json";
    public static final String APPLICATION_POOL_FINISH_JSON = "application/vnd.grupi.pool.finish.v1+json";

}
