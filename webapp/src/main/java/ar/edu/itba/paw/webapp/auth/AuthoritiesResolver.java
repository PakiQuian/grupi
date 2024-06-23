package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.models.db.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

public abstract class AuthoritiesResolver {

    public static List<GrantedAuthority> getAuthoritiesForUser(final User user) {
        final List<GrantedAuthority> authorities = new ArrayList<>();

        if (user.isValidated()) {
            if (user.isAdmin()) {
                authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            } else if (user.getCompany() != null) {
                if (user.getCompany().getValidated()) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_COMPANY_PRODUCT_VIEW"));
                    authorities.add(new SimpleGrantedAuthority("ROLE_COMPANY_PRODUCT_CREATE"));
                    authorities.add(new SimpleGrantedAuthority("ROLE_COMPANY_PRODUCT_EDIT"));
                    authorities.add(new SimpleGrantedAuthority("ROLE_COMPANY_PRODUCT_DELETE"));

                    authorities.add(new SimpleGrantedAuthority("ROLE_COMPANY_POOL_VIEW"));
                    authorities.add(new SimpleGrantedAuthority("ROLE_COMPANY_POOL_CREATE"));
                    authorities.add(new SimpleGrantedAuthority("ROLE_COMPANY_POOL_EDIT"));
                    authorities.add(new SimpleGrantedAuthority("ROLE_COMPANY_POOL_DELETE"));

                    authorities.add(new SimpleGrantedAuthority("ROLE_COMPANY_REQUEST_VIEW"));
                    authorities.add(new SimpleGrantedAuthority("ROLE_COMPANY_REQUEST_EDIT"));
                }
            } else {
                authorities.add(new SimpleGrantedAuthority("ROLE_USER_REQUEST_VIEW"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER_REQUEST_CREATE"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER_REQUEST_EDIT"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER_REQUEST_DELETE"));

                authorities.add(new SimpleGrantedAuthority("ROLE_USER_REVIEW_VIEW"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER_REVIEW_CREATE"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER_REVIEW_EDIT"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER_REVIEW_DELETE"));
            }
        }

        return authorities;
    }

}
