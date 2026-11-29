
package com.phuclong.service;

import com.phuclong.dto.RegisterRequest;
import com.phuclong.entity.Role;
import com.phuclong.entity.User;
import com.phuclong.repository.RoleRepository;
import com.phuclong.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public void deleteUser(Integer id) {
        userRepository.deleteById(id);
    }

    /**
     * Registers a new customer account with BCrypt password hashing and CUSTOMER role.
     */
    @Transactional
    public User registerCustomer(RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim();
        String fullName = Normalizer.normalize(request.getFullName().trim(), Normalizer.Form.NFC);
        String phone = request.getPhone() != null ? request.getPhone().trim() : "";

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new RegistrationException("username", "Tên đăng nhập này đã tồn tại.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new RegistrationException("email", "Email này đã được sử dụng.");
        }

        Role customerRole = roleRepository.findByRoleNameIgnoreCase("CUSTOMER")
                .orElseThrow(() -> new IllegalStateException("Hệ thống chưa cấu hình vai trò CUSTOMER."));

        User user = new User();
        user.setRole(customerRole);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone.isEmpty() ? null : phone);
        user.setIsActive(true);
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    /**
     * Exception thrown when a registration field violates a business rule (e.g., duplicate username/email).
     */
    public static class RegistrationException extends RuntimeException {
        private final String field;

        public RegistrationException(String field, String message) {
            super(message);
            this.field = field;
        }

        public String getField() {
            return field;
        }
    }
}
