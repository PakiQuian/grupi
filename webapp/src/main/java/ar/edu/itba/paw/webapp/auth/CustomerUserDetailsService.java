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

@Component
public class CustomerUserDetailsService implements UserDetailsService {

    @Autowired
    private CustomerService customerService;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        final Customer customer = customerService.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("No user for email" + email));

        // TODO: manejar la lógica de los roles
        final Collection<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_EDITOR"));
        authorities.add(new SimpleGrantedAuthority("ROLE_USE_ADMIN"));

        return new CustomerAuthUser(email, customer.getPassword(), authorities);
    }

}
