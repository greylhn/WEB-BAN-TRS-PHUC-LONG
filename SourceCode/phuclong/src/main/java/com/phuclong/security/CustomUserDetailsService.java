package com.phuclong.security;

import com.phuclong.entity.User;
import com.phuclong.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Loads user accounts and their database roles for Spring Security.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String identifier = username != null ? username.trim() : "";
        if (identifier.isEmpty()) {
            throw new UsernameNotFoundException("Vui lòng nhập tên đăng nhập hoặc email.");
        }
        User user = userRepository.findByUsernameOrEmailWithRole(identifier)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + identifier));
        return new CustomUserDetails(user);
    }
}
