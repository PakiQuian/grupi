package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.CustomerService;
import ar.edu.itba.paw.models.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.regex.Pattern;

@Component
public class CustomerUserDetailsService implements UserDetailsService {

    @Autowired
    private CustomerService customerService;

    private final Pattern BCRYPT_PATTERN = Pattern.compile("\\A\\$2a?\\$\\d\\d\\$[./0-9A-Za-z]{53}");

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        final Customer customer = customerService.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("No user for email" + email));

        if (!BCRYPT_PATTERN.matcher(customer.getPassword()).matches()) {
            // TODO: manejar la lógica de migración de contraseñas
            customerService.updatePassword(email, customer.getPassword());
            return loadUserByUsername(email);
        }

        // TODO: manejar la lógica de los roles
        final Collection<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_EDITOR"));
        authorities.add(new SimpleGrantedAuthority("ROLE_USE_ADMIN"));

        return new CustomerAuthUser(email, customer.getPassword(), authorities);
    }

}
