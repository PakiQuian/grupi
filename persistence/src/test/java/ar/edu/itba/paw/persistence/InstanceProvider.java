package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.*;

import java.util.Date;

public class InstanceProvider {

    private static final int ALREADY_EXISTS_CATEGORY1_ID = 1;
    private static final String ALREADY_EXISTS_CATEGORY1_NAME = "category1";
    private static final String ALREADY_EXISTS_CATEGORY1_ICON_NAME = "icon1";

    private static final int ALREADY_EXISTS_CATEGORY2_ID = 2;
    private static final String ALREADY_EXISTS_CATEGORY2_NAME = "category2";
    private static final String ALREADY_EXISTS_CATEGORY2_ICON_NAME = "icon2";

    private static final int ALREADY_EXISTS_CATEGORY3_ID = 3;
    private static final String ALREADY_EXISTS_CATEGORY3_NAME = "category3";
    private static final String ALREADY_EXISTS_CATEGORY3_ICON_NAME = "icon3";

    private static final int ALREADY_EXISTS_LOCATION1_ID = 1;
    private static final String ALREADY_EXISTS_LOCATION1_NAME = "location1";

    private static final int ALREADY_EXISTS_LOCATION2_ID = 2;
    private static final String ALREADY_EXISTS_LOCATION2_NAME = "location2";

    private static final int ALREADY_EXISTS_LOCATION3_ID = 3;
    private static final String ALREADY_EXISTS_LOCATION3_NAME = "location3";

    private static final int ALREADY_EXISTS_DOCUMENT1_ID = 1;
    private static final String ALREADY_EXISTS_DOCUMENT1_BYTES = "1111";
    private static final String ALREADY_EXISTS_DOCUMENT1_FILETYPE = "image/png";
    private static final String ALREADY_EXISTS_DOCUMENT1_NAME = "image1";

    private static final int ALREADY_EXISTS_DOCUMENT2_ID = 2;
    private static final String ALREADY_EXISTS_DOCUMENT2_BYTES = "2222";
    private static final String ALREADY_EXISTS_DOCUMENT2_FILETYPE = "image/png";
    private static final String ALREADY_EXISTS_DOCUMENT2_NAME = "image2";

    private static final int ALREADY_EXISTS_DOCUMENT3_ID = 3;
    private static final String ALREADY_EXISTS_DOCUMENT3_BYTES = "3333";
    private static final String ALREADY_EXISTS_DOCUMENT3_FILETYPE = "image/png";
    private static final String ALREADY_EXISTS_DOCUMENT3_NAME = "image3";

    private static final int ALREADY_EXISTS_DOCUMENT4_ID = 4;
    private static final String ALREADY_EXISTS_DOCUMENT4_BYTES = "4444";
    private static final String ALREADY_EXISTS_DOCUMENT4_FILETYPE = "image/png";
    private static final String ALREADY_EXISTS_DOCUMENT4_NAME = "image4";

    private static final int ALREADY_EXISTS_DOCUMENT5_ID = 5;
    private static final String ALREADY_EXISTS_DOCUMENT5_BYTES = "5555";
    private static final String ALREADY_EXISTS_DOCUMENT5_FILETYPE = "image/png";
    private static final String ALREADY_EXISTS_DOCUMENT5_NAME = "image5";

    private static final int ALREADY_EXISTS_DOCUMENT6_ID = 6;
    private static final String ALREADY_EXISTS_DOCUMENT6_BYTES = "6666";
    private static final String ALREADY_EXISTS_DOCUMENT6_FILETYPE = "image/png";
    private static final String ALREADY_EXISTS_DOCUMENT6_NAME = "image6";

    private static final int ALREADY_EXISTS_USER1_ID = 1;
    private static final String ALREADY_EXISTS_USER1_EMAIL = "user1@email.com";
    private static final String ALREADY_EXISTS_USER1_PASSWORD = "password1";
    private static final String ALREADY_EXISTS_USER1_FIRSTNAME = "user1";
    private static final String ALREADY_EXISTS_USER1_LASTNAME = "user1";
    private static final int ALREADY_EXISTS_USER1_LOCATION_ID = 1;
    private static final String ALREADY_EXISTS_USER1_TOKEN = "a";
    private static final boolean ALREADY_EXISTS_USER1_VALIDATED = true;
    private static final boolean ALREADY_EXISTS_USER1_ADMIN = false;
    private static final int ALREADY_EXISTS_USER1_BLOCK_LEVEL = 0;
    private static final Date ALREADY_EXISTS_USER1_BLOCKED_UNTIL = null;

    private static final int ALREADY_EXISTS_USER2_ID = 2;
    private static final String ALREADY_EXISTS_USER2_EMAIL = "user2@email.com";
    private static final String ALREADY_EXISTS_USER2_PASSWORD = "password2";
    private static final String ALREADY_EXISTS_USER2_FIRSTNAME = "user2";
    private static final String ALREADY_EXISTS_USER2_LASTNAME = "user2";
    private static final int ALREADY_EXISTS_USER2_LOCATION_ID = 2;
    private static final String ALREADY_EXISTS_USER2_TOKEN = "b";
    private static final boolean ALREADY_EXISTS_USER2_VALIDATED = true;
    private static final boolean ALREADY_EXISTS_USER2_ADMIN = false;
    private static final int ALREADY_EXISTS_USER2_BLOCK_LEVEL = 0;
    private static final Date ALREADY_EXISTS_USER2_BLOCKED_UNTIL = null;

    private static final int ALREADY_EXISTS_USER3_ID = 3;
    private static final String ALREADY_EXISTS_USER3_EMAIL = "user3@email.com";
    private static final String ALREADY_EXISTS_USER3_PASSWORD = "password3";
    private static final String ALREADY_EXISTS_USER3_FIRSTNAME = "user3";
    private static final String ALREADY_EXISTS_USER3_LASTNAME = "user3";
    private static final int ALREADY_EXISTS_USER3_LOCATION_ID = 3;
    private static final String ALREADY_EXISTS_USER3_TOKEN = "c";
    private static final boolean ALREADY_EXISTS_USER3_VALIDATED = true;
    private static final boolean ALREADY_EXISTS_USER3_ADMIN = false;
    private static final int ALREADY_EXISTS_USER3_BLOCK_LEVEL = 0;
    private static final Date ALREADY_EXISTS_USER3_BLOCKED_UNTIL = null;

    private static final int ALREADY_EXISTS_USER4_ID = 4;
    private static final String ALREADY_EXISTS_USER4_EMAIL = "user4@email.com";
    private static final String ALREADY_EXISTS_USER4_PASSWORD = "password4";
    private static final String ALREADY_EXISTS_USER4_FIRSTNAME = "user4";
    private static final String ALREADY_EXISTS_USER4_LASTNAME = "user4";
    private static final int ALREADY_EXISTS_USER4_LOCATION_ID = 4;
    private static final String ALREADY_EXISTS_USER4_TOKEN = "d";
    private static final boolean ALREADY_EXISTS_USER4_VALIDATED = true;
    private static final boolean ALREADY_EXISTS_USER4_ADMIN = false;
    private static final int ALREADY_EXISTS_USER4_BLOCK_LEVEL = 0;
    private static final Date ALREADY_EXISTS_USER4_BLOCKED_UNTIL = null;

    private static final int ALREADY_EXISTS_USER5_ID = 5;
    private static final String ALREADY_EXISTS_USER5_EMAIL = "user5@email.com";
    private static final String ALREADY_EXISTS_USER5_PASSWORD = "password5";
    private static final String ALREADY_EXISTS_USER5_FIRSTNAME = "user5";
    private static final String ALREADY_EXISTS_USER5_LASTNAME = "user5";
    private static final int ALREADY_EXISTS_USER5_LOCATION_ID = 5;
    private static final String ALREADY_EXISTS_USER5_TOKEN = "e";
    private static final boolean ALREADY_EXISTS_USER5_VALIDATED = false;
    private static final boolean ALREADY_EXISTS_USER5_ADMIN = false;
    private static final int ALREADY_EXISTS_USER5_BLOCK_LEVEL = 0;
    private static final Date ALREADY_EXISTS_USER5_BLOCKED_UNTIL = null;

    private static final int ALREADY_EXISTS_USER6_ID = 6;
    private static final String ALREADY_EXISTS_USER6_EMAIL = "user6@email.com";
    private static final String ALREADY_EXISTS_USER6_PASSWORD = "password6";
    private static final String ALREADY_EXISTS_USER6_FIRSTNAME = "user6";
    private static final String ALREADY_EXISTS_USER6_LASTNAME = "user6";
    private static final int ALREADY_EXISTS_USER6_LOCATION_ID = 6;
    private static final String ALREADY_EXISTS_USER6_TOKEN = "f";
    private static final boolean ALREADY_EXISTS_USER6_VALIDATED = true;
    private static final boolean ALREADY_EXISTS_USER6_ADMIN = true;
    private static final int ALREADY_EXISTS_USER6_BLOCK_LEVEL = 0;
    private static final Date ALREADY_EXISTS_USER6_BLOCKED_UNTIL = null;

    private static final int ALREADY_EXISTS_COMPANY1_ID = 1;
    private static final String ALREADY_EXISTS_COMPANY1_NAME = "company1";
    private static final String ALREADY_EXISTS_COMPANY1_ADDRESS = "address1";
    private static final String ALREADY_EXISTS_COMPANY1_EMAIL = "company1@email.com";
    private static final String ALREADY_EXISTS_COMPANY1_PHONE = "phone1";
    private static final boolean ALREADY_EXISTS_COMPANY1_VALIDATED = true;
    private static final int ALREADY_EXISTS_COMPANY1_OWNER_ID = 1;
    private static final int ALREADY_EXISTS_COMPANY1_DOCUMENT_ID = 1;
    private static final String ALREADY_EXISTS_COMPANY1_CBU = "cbu1";

    private static final int ALREADY_EXISTS_COMPANY2_ID = 2;
    private static final String ALREADY_EXISTS_COMPANY2_NAME = "company2";
    private static final String ALREADY_EXISTS_COMPANY2_ADDRESS = "address2";
    private static final String ALREADY_EXISTS_COMPANY2_EMAIL = "company2@email.com";
    private static final String ALREADY_EXISTS_COMPANY2_PHONE = "phone2";
    private static final boolean ALREADY_EXISTS_COMPANY2_VALIDATED = false;
    private static final int ALREADY_EXISTS_COMPANY2_OWNER_ID = 2;
    private static final int ALREADY_EXISTS_COMPANY2_DOCUMENT_ID = 2;
    private static final String ALREADY_EXISTS_COMPANY2_CBU = "cbu2";

    private static final int ALREADY_EXISTS_PRODUCT1_ID = 1;
    private static final String ALREADY_EXISTS_PRODUCT1_NAME = "product1";
    private static final String ALREADY_EXISTS_PRODUCT1_DESCRIPTION = "description1";
    private static final int ALREADY_EXISTS_PRODUCT1_PRICE = 100;
    private static final int ALREADY_EXISTS_PRODUCT1_COMPANY_ID = 1;
    private static final int ALREADY_EXISTS_PRODUCT1_DOCUMENT_ID = 3;
    private static final int ALREADY_EXISTS_PRODUCT1_CATEGORY_ID = 1;
    private static final boolean ALREADY_EXISTS_PRODUCT1_ACTIVE = true;

    private static final int ALREADY_EXISTS_PRODUCT2_ID = 2;
    private static final String ALREADY_EXISTS_PRODUCT2_NAME = "product2";
    private static final String ALREADY_EXISTS_PRODUCT2_DESCRIPTION = "description2";
    private static final int ALREADY_EXISTS_PRODUCT2_PRICE = 200;
    private static final int ALREADY_EXISTS_PRODUCT2_COMPANY_ID = 1;
    private static final int ALREADY_EXISTS_PRODUCT2_DOCUMENT_ID = 3;
    private static final int ALREADY_EXISTS_PRODUCT2_CATEGORY_ID = 2;
    private static final boolean ALREADY_EXISTS_PRODUCT2_ACTIVE = true;

    private static final int ALREADY_EXISTS_PRODUCT3_ID = 3;
    private static final String ALREADY_EXISTS_PRODUCT3_NAME = "product3";
    private static final String ALREADY_EXISTS_PRODUCT3_DESCRIPTION = "description3";
    private static final int ALREADY_EXISTS_PRODUCT3_PRICE = 300;
    private static final int ALREADY_EXISTS_PRODUCT3_COMPANY_ID = 1;
    private static final int ALREADY_EXISTS_PRODUCT3_DOCUMENT_ID = 3;
    private static final int ALREADY_EXISTS_PRODUCT3_CATEGORY_ID = 3;
    private static final boolean ALREADY_EXISTS_PRODUCT3_ACTIVE = false;

    private static final int ALREADY_EXISTS_POOL1_ID = 1;
    private static final int ALREADY_EXISTS_POOL1_MIN_QUANTITY = 100;
    private static final int ALREADY_EXISTS_POOL1_PRODUCT_ID = 1;
    private static final int ALREADY_EXISTS_POOL1_LOCATION_ID = 1;
    private static final int ALREADY_EXISTS_POOL1_STATUS = 0;
    private static final Date ALREADY_EXISTS_POOL1_CREATED_AT = new Date();
    private static final int ALREADY_EXISTS_POOL1_DOWN_PAYMENT = 0;
    private static final int ALREADY_EXISTS_POOL1_PRICE = 100;

    private static final int ALREADY_EXISTS_POOL2_ID = 2;
    private static final int ALREADY_EXISTS_POOL2_MIN_QUANTITY = 100;
    private static final int ALREADY_EXISTS_POOL2_PRODUCT_ID = 1;
    private static final int ALREADY_EXISTS_POOL2_LOCATION_ID = 1;
    private static final int ALREADY_EXISTS_POOL2_STATUS = 1;
    private static final Date ALREADY_EXISTS_POOL2_CREATED_AT = new Date();
    private static final int ALREADY_EXISTS_POOL2_DOWN_PAYMENT = 5;
    private static final int ALREADY_EXISTS_POOL2_PRICE = 200;

    private static final int ALREADY_EXISTS_POOL3_ID = 3;
    private static final int ALREADY_EXISTS_POOL3_MIN_QUANTITY = 100;
    private static final int ALREADY_EXISTS_POOL3_PRODUCT_ID = 1;
    private static final int ALREADY_EXISTS_POOL3_LOCATION_ID = 1;
    private static final int ALREADY_EXISTS_POOL3_STATUS = 4;
    private static final Date ALREADY_EXISTS_POOL3_CREATED_AT = new Date();
    private static final int ALREADY_EXISTS_POOL3_DOWN_PAYMENT = 10;
    private static final int ALREADY_EXISTS_POOL3_PRICE = 300;

    private static final int ALREADY_EXISTS_REQUEST1_ID = 1;
    private static final int ALREADY_EXISTS_REQUEST1_QUANTITY = 10;
    private static final int ALREADY_EXISTS_REQUEST1_USER_ID = 3;
    private static final int ALREADY_EXISTS_REQUEST1_POOL_ID = 3;
    private static final int ALREADY_EXISTS_REQUEST1_STATUS = 3;
    private static final Integer ALREADY_EXISTS_REQUEST1_DOWN_PAYMENT_DOCUMENT_ID = 3;
    private static final Integer ALREADY_EXISTS_REQUEST1_FINAL_PAYMENT_DOCUMENT_ID = 4;

    private static final int ALREADY_EXISTS_REQUEST2_ID = 2;
    private static final int ALREADY_EXISTS_REQUEST2_QUANTITY = 10;
    private static final int ALREADY_EXISTS_REQUEST2_USER_ID = 4;
    private static final int ALREADY_EXISTS_REQUEST2_POOL_ID = 3;
    private static final int ALREADY_EXISTS_REQUEST2_STATUS = 3;
    private static final Integer ALREADY_EXISTS_REQUEST2_DOWN_PAYMENT_DOCUMENT_ID = 5;
    private static final Integer ALREADY_EXISTS_REQUEST2_FINAL_PAYMENT_DOCUMENT_ID = 6;

    private static final int ALREADY_EXISTS_REQUEST3_ID = 3;
    private static final int ALREADY_EXISTS_REQUEST3_QUANTITY = 10;
    private static final int ALREADY_EXISTS_REQUEST3_USER_ID = 3;
    private static final int ALREADY_EXISTS_REQUEST3_POOL_ID = 2;
    private static final int ALREADY_EXISTS_REQUEST3_STATUS = 2;
    private static final Integer ALREADY_EXISTS_REQUEST3_DOWN_PAYMENT_DOCUMENT_ID = 3;
    private static final Integer ALREADY_EXISTS_REQUEST3_FINAL_PAYMENT_DOCUMENT_ID = null;

    private static final int ALREADY_EXISTS_REQUEST4_ID = 4;
    private static final int ALREADY_EXISTS_REQUEST4_QUANTITY = 10;
    private static final int ALREADY_EXISTS_REQUEST4_USER_ID = 4;
    private static final int ALREADY_EXISTS_REQUEST4_POOL_ID = 2;
    private static final int ALREADY_EXISTS_REQUEST4_STATUS = 2;
    private static final Integer ALREADY_EXISTS_REQUEST4_DOWN_PAYMENT_DOCUMENT_ID = 5;
    private static final Integer ALREADY_EXISTS_REQUEST4_FINAL_PAYMENT_DOCUMENT_ID = null;

    private static final int ALREADY_EXISTS_REQUEST5_ID = 5;
    private static final int ALREADY_EXISTS_REQUEST5_QUANTITY = 10;
    private static final int ALREADY_EXISTS_REQUEST5_USER_ID = 3;
    private static final int ALREADY_EXISTS_REQUEST5_POOL_ID = 1;
    private static final int ALREADY_EXISTS_REQUEST5_STATUS = 0;
    private static final Integer ALREADY_EXISTS_REQUEST5_DOWN_PAYMENT_DOCUMENT_ID = null;
    private static final Integer ALREADY_EXISTS_REQUEST5_FINAL_PAYMENT_DOCUMENT_ID = null;

    private static final int ALREADY_EXISTS_REQUEST6_ID = 6;
    private static final int ALREADY_EXISTS_REQUEST6_QUANTITY = 10;
    private static final int ALREADY_EXISTS_REQUEST6_USER_ID = 4;
    private static final int ALREADY_EXISTS_REQUEST6_POOL_ID = 1;
    private static final int ALREADY_EXISTS_REQUEST6_STATUS = 0;
    private static final Integer ALREADY_EXISTS_REQUEST6_DOWN_PAYMENT_DOCUMENT_ID = null;
    private static final Integer ALREADY_EXISTS_REQUEST6_FINAL_PAYMENT_DOCUMENT_ID = null;

    private static final int ALREADY_EXISTS_REPORT1_ID = 1;
    private static final String ALREADY_EXISTS_REPORT1_DESCRIPTION = "description1";
    private static final Date ALREADY_EXISTS_REPORT1_CREATED_AT = new Date();
    private static final boolean ALREADY_EXISTS_REPORT1_USER_REPORTED = true;
    private static final int ALREADY_EXISTS_REPORT1_COMPANY_ID = 1;
    private static final int ALREADY_EXISTS_REPORT1_USER_ID = 3;

    private static final int ALREADY_EXISTS_REPORT2_ID = 2;
    private static final String ALREADY_EXISTS_REPORT2_DESCRIPTION = "description2";
    private static final Date ALREADY_EXISTS_REPORT2_CREATED_AT = new Date();
    private static final boolean ALREADY_EXISTS_REPORT2_USER_REPORTED = true;
    private static final int ALREADY_EXISTS_REPORT2_COMPANY_ID = 1;
    private static final int ALREADY_EXISTS_REPORT2_USER_ID = 4;

    private static final int ALREADY_EXISTS_REVIEW1_ID = 1;
    private static final String ALREADY_EXISTS_REVIEW1_DESCRIPTION = "description1";
    private static final int ALREADY_EXISTS_REVIEW1_RATING = 5;
    private static final int ALREADY_EXISTS_REVIEW1_PRODUCT_ID = 3;
    private static final int ALREADY_EXISTS_REVIEW1_REVIEWER_ID = 3;
    private static final Date ALREADY_EXISTS_REVIEW1_CREATED_AT = new Date();

    private static final int ALREADY_EXISTS_REVIEW2_ID = 2;
    private static final String ALREADY_EXISTS_REVIEW2_DESCRIPTION = "description2";
    private static final int ALREADY_EXISTS_REVIEW2_RATING = 4;
    private static final int ALREADY_EXISTS_REVIEW2_PRODUCT_ID = 3;
    private static final int ALREADY_EXISTS_REVIEW2_REVIEWER_ID = 4;
    private static final Date ALREADY_EXISTS_REVIEW2_CREATED_AT = new Date();

    private InstanceProvider() {
        throw new AssertionError();
    }

    public static User getUser1() {
        return new User(ALREADY_EXISTS_USER1_EMAIL, ALREADY_EXISTS_USER1_PASSWORD, ALREADY_EXISTS_USER1_FIRSTNAME, ALREADY_EXISTS_USER1_LASTNAME, getLocation1(), ALREADY_EXISTS_USER1_VALIDATED, ALREADY_EXISTS_USER1_TOKEN, ALREADY_EXISTS_USER1_ADMIN, ALREADY_EXISTS_USER1_BLOCK_LEVEL, ALREADY_EXISTS_USER1_BLOCKED_UNTIL);
    }

    public static User getUser2() {
        return new User(ALREADY_EXISTS_USER2_EMAIL, ALREADY_EXISTS_USER2_PASSWORD, ALREADY_EXISTS_USER2_FIRSTNAME, ALREADY_EXISTS_USER2_LASTNAME, getLocation2(), ALREADY_EXISTS_USER2_VALIDATED, ALREADY_EXISTS_USER2_TOKEN, ALREADY_EXISTS_USER2_ADMIN, ALREADY_EXISTS_USER2_BLOCK_LEVEL, ALREADY_EXISTS_USER2_BLOCKED_UNTIL);
    }

    public static User getUser3() {
        return new User(ALREADY_EXISTS_USER3_EMAIL, ALREADY_EXISTS_USER3_PASSWORD, ALREADY_EXISTS_USER3_FIRSTNAME, ALREADY_EXISTS_USER3_LASTNAME, getLocation3(), ALREADY_EXISTS_USER3_VALIDATED, ALREADY_EXISTS_USER3_TOKEN, ALREADY_EXISTS_USER3_ADMIN, ALREADY_EXISTS_USER3_BLOCK_LEVEL, ALREADY_EXISTS_USER3_BLOCKED_UNTIL);
    }

    public static User getUser4() {
        return new User(ALREADY_EXISTS_USER4_EMAIL, ALREADY_EXISTS_USER4_PASSWORD, ALREADY_EXISTS_USER4_FIRSTNAME, ALREADY_EXISTS_USER4_LASTNAME, getLocation1(), ALREADY_EXISTS_USER4_VALIDATED, ALREADY_EXISTS_USER4_TOKEN, ALREADY_EXISTS_USER4_ADMIN, ALREADY_EXISTS_USER4_BLOCK_LEVEL, ALREADY_EXISTS_USER4_BLOCKED_UNTIL);
    }

    public static User getUser5() {
        return new User(ALREADY_EXISTS_USER5_EMAIL, ALREADY_EXISTS_USER5_PASSWORD, ALREADY_EXISTS_USER5_FIRSTNAME, ALREADY_EXISTS_USER5_LASTNAME, getLocation2(), ALREADY_EXISTS_USER5_VALIDATED, ALREADY_EXISTS_USER5_TOKEN, ALREADY_EXISTS_USER5_ADMIN, ALREADY_EXISTS_USER5_BLOCK_LEVEL, ALREADY_EXISTS_USER5_BLOCKED_UNTIL);
    }

    public static User getUser6() {
        return new User(ALREADY_EXISTS_USER6_EMAIL, ALREADY_EXISTS_USER6_PASSWORD, ALREADY_EXISTS_USER6_FIRSTNAME, ALREADY_EXISTS_USER6_LASTNAME, getLocation3(), ALREADY_EXISTS_USER6_VALIDATED, ALREADY_EXISTS_USER6_TOKEN, ALREADY_EXISTS_USER6_ADMIN, ALREADY_EXISTS_USER6_BLOCK_LEVEL, ALREADY_EXISTS_USER6_BLOCKED_UNTIL);
    }

    public static Category getCategory1() {
        return new Category(ALREADY_EXISTS_CATEGORY1_NAME, ALREADY_EXISTS_CATEGORY1_ICON_NAME);
    }

    public static Category getCategory2() {
        return new Category(ALREADY_EXISTS_CATEGORY2_NAME, ALREADY_EXISTS_CATEGORY2_ICON_NAME);
    }

    public static Category getCategory3() {
        return new Category(ALREADY_EXISTS_CATEGORY3_NAME, ALREADY_EXISTS_CATEGORY3_ICON_NAME);
    }

    public static Location getLocation1() {
        return new Location(ALREADY_EXISTS_LOCATION1_NAME);
    }

    public static Location getLocation2() {
        return new Location(ALREADY_EXISTS_LOCATION2_NAME);
    }

    public static Location getLocation3() {
        return new Location(ALREADY_EXISTS_LOCATION3_NAME);
    }

    public static Document getDocument1() {
        return new Document(ALREADY_EXISTS_DOCUMENT1_NAME, ALREADY_EXISTS_DOCUMENT1_FILETYPE, ALREADY_EXISTS_DOCUMENT1_BYTES.getBytes());
    }

    public static Document getDocument2() {
        return new Document(ALREADY_EXISTS_DOCUMENT2_NAME, ALREADY_EXISTS_DOCUMENT2_FILETYPE, ALREADY_EXISTS_DOCUMENT2_BYTES.getBytes());
    }

    public static Document getDocument3() {
        return new Document(ALREADY_EXISTS_DOCUMENT3_NAME, ALREADY_EXISTS_DOCUMENT3_FILETYPE, ALREADY_EXISTS_DOCUMENT3_BYTES.getBytes());
    }

    public static Document getDocument4() {
        return new Document(ALREADY_EXISTS_DOCUMENT4_NAME, ALREADY_EXISTS_DOCUMENT4_FILETYPE, ALREADY_EXISTS_DOCUMENT4_BYTES.getBytes());
    }

    public static Document getDocument5() {
        return new Document(ALREADY_EXISTS_DOCUMENT5_NAME, ALREADY_EXISTS_DOCUMENT5_FILETYPE, ALREADY_EXISTS_DOCUMENT5_BYTES.getBytes());
    }

    public static Document getDocument6() {
        return new Document(ALREADY_EXISTS_DOCUMENT6_NAME, ALREADY_EXISTS_DOCUMENT6_FILETYPE, ALREADY_EXISTS_DOCUMENT6_BYTES.getBytes());
    }

    public static Company getCompany1() {
        return new Company(ALREADY_EXISTS_COMPANY1_NAME, ALREADY_EXISTS_COMPANY1_ADDRESS, ALREADY_EXISTS_COMPANY1_EMAIL, ALREADY_EXISTS_COMPANY1_PHONE, ALREADY_EXISTS_COMPANY1_VALIDATED, ALREADY_EXISTS_COMPANY1_CBU, ALREADY_EXISTS_COMPANY1_DOCUMENT_ID, getUser1());
    }

    public static Company getCompany2() {
        return new Company(ALREADY_EXISTS_COMPANY2_NAME, ALREADY_EXISTS_COMPANY2_ADDRESS, ALREADY_EXISTS_COMPANY2_EMAIL, ALREADY_EXISTS_COMPANY2_PHONE, ALREADY_EXISTS_COMPANY2_VALIDATED, ALREADY_EXISTS_COMPANY2_CBU, ALREADY_EXISTS_COMPANY2_DOCUMENT_ID, getUser2());
    }

    public static Product getProduct1() {
        return new Product(ALREADY_EXISTS_PRODUCT1_NAME, ALREADY_EXISTS_PRODUCT1_DESCRIPTION, ALREADY_EXISTS_PRODUCT1_PRICE, ALREADY_EXISTS_PRODUCT1_DOCUMENT_ID, getCompany1(), getCategory1());
    }

    public static Product getProduct2() {
        return new Product(ALREADY_EXISTS_PRODUCT2_NAME, ALREADY_EXISTS_PRODUCT2_DESCRIPTION, ALREADY_EXISTS_PRODUCT2_PRICE, ALREADY_EXISTS_PRODUCT2_DOCUMENT_ID, getCompany1(), getCategory2());
    }

    public static Product getProduct3() {
        return new Product(ALREADY_EXISTS_PRODUCT3_NAME, ALREADY_EXISTS_PRODUCT3_DESCRIPTION, ALREADY_EXISTS_PRODUCT3_PRICE, ALREADY_EXISTS_PRODUCT3_DOCUMENT_ID, getCompany1(), getCategory3());
    }

    public static Pool getPool1() {
        return new Pool(ALREADY_EXISTS_POOL1_MIN_QUANTITY, Pool.Status.AVAILABLE, ALREADY_EXISTS_POOL1_DOWN_PAYMENT, ALREADY_EXISTS_POOL1_PRICE, getProduct1(), getLocation1(), ALREADY_EXISTS_POOL1_CREATED_AT);
    }

    public static Pool getPool2() {
        return new Pool(ALREADY_EXISTS_POOL2_MIN_QUANTITY, Pool.Status.DELIVERING, ALREADY_EXISTS_POOL2_DOWN_PAYMENT, ALREADY_EXISTS_POOL2_PRICE, getProduct1(), getLocation1(), ALREADY_EXISTS_POOL2_CREATED_AT);
    }

    public static Pool getPool3() {
        return new Pool(ALREADY_EXISTS_POOL3_MIN_QUANTITY, Pool.Status.FINISHED, ALREADY_EXISTS_POOL3_DOWN_PAYMENT, ALREADY_EXISTS_POOL3_PRICE, getProduct1(), getLocation1(), ALREADY_EXISTS_POOL3_CREATED_AT);
    }

    public static Request getRequest1() {
        return new Request(ALREADY_EXISTS_REQUEST1_QUANTITY, Request.Status.DELIVERED, getUser3(), getPool3());
    }

    public static Request getRequest2() {
        return new Request(ALREADY_EXISTS_REQUEST2_QUANTITY, Request.Status.DELIVERED, getUser4(), getPool3());
    }

    public static Request getRequest3() {
        return new Request(ALREADY_EXISTS_REQUEST3_QUANTITY, Request.Status.ACCEPTED, getUser3(), getPool2());
    }

    public static Request getRequest4() {
        return new Request(ALREADY_EXISTS_REQUEST4_QUANTITY, Request.Status.ACCEPTED, getUser4(), getPool2());
    }

    public static Request getRequest5() {
        return new Request(ALREADY_EXISTS_REQUEST5_QUANTITY, Request.Status.PENDING, getUser3(), getPool1());
    }

    public static Request getRequest6() {
        return new Request(ALREADY_EXISTS_REQUEST6_QUANTITY, Request.Status.PENDING, getUser4(), getPool1());
    }

    private static Report getReport1() {
        return new Report(ALREADY_EXISTS_REPORT1_DESCRIPTION, ALREADY_EXISTS_REPORT1_CREATED_AT, ALREADY_EXISTS_REPORT1_USER_REPORTED, getCompany1(), getUser3());
    }

    private static Report getReport2() {
        return new Report(ALREADY_EXISTS_REPORT2_DESCRIPTION, ALREADY_EXISTS_REPORT2_CREATED_AT, ALREADY_EXISTS_REPORT2_USER_REPORTED, getCompany1(), getUser4());
    }

    private static Review getReview1() {
        return new Review(getUser3(), getProduct3(), ALREADY_EXISTS_REVIEW1_DESCRIPTION, ALREADY_EXISTS_REVIEW1_RATING, ALREADY_EXISTS_REVIEW1_CREATED_AT);
    }

    private static Review getReview2() {
        return new Review(getUser4(), getProduct3(), ALREADY_EXISTS_REVIEW2_DESCRIPTION, ALREADY_EXISTS_REVIEW2_RATING, ALREADY_EXISTS_REVIEW2_CREATED_AT);
    }

}