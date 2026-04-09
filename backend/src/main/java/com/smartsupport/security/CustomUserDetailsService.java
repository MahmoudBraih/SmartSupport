package com.smartsupport.security;

import com.smartsupport.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("loadUserByUsername appelé avec : '{}'", email);
        return userRepository.findByEmail(email)
                .map(user -> {
                    log.debug("Utilisateur trouvé : email='{}', role={}, active={}",
                            user.getEmail(), user.getRole(), user.isActive());
                    return (UserDetails) user;
                })
                .orElseThrow(() -> {
                    log.warn("Aucun utilisateur trouvé pour l'email : '{}'", email);
                    return new UsernameNotFoundException(
                            "Utilisateur non trouvé avec l'email: " + email);
                });
    }
}
