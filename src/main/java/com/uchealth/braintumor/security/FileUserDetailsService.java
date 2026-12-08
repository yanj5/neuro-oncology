package com.uchealth.braintumor.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class FileUserDetailsService implements UserDetailsService {

    private final UserStore store;

    public FileUserDetailsService(UserStore store) { this.store = store; }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return store.find(username)
                .map(u -> User.withUsername(u.username()).password(u.passwordHash()).roles(u.role()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
    }
}
