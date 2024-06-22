package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.regex.Pattern;

@Component
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Pattern BCRYPT_PATTERN = Pattern.compile("\\A\\$2a?\\$\\d\\d\\$[./0-9A-Za-z]{53}");

    private final UserService userService;

    @Autowired
    public UserDetailsServiceImpl(final UserService userService) {
        this.userService = userService;
    }

    @Override
    public UserDetails loadUserByUsername(final String email) throws UsernameNotFoundException {
        final User user = userService.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("No user for email" + email));

        if (!BCRYPT_PATTERN.matcher(user.getPassword()).matches()) {
            userService.updatePassword(email, user.getPassword());
            return loadUserByUsername(email);
        }

        final Collection<GrantedAuthority> authorities = new HashSet<>();

        if (user.getBlockLevel() == 4 || (user.getBlockLevel() >= 1 && user.getBlockedUntil().after(new Date()))) {
            return new AuthUser(user.getId(), email, user.getPassword(), false, true, true, true, authorities);
        }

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

        return new AuthUser(user.getId(), email, user.getPassword(), authorities);
    }

}
