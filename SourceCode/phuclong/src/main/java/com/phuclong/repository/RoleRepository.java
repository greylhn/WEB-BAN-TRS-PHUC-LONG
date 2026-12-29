package com.phuclong.repository;

import com.phuclong.entity.Role;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Values allowed by the Users.Role constraint in the supplied SQL schema. */
@Repository
public class RoleRepository {
    public Optional<Role> findByRoleNameIgnoreCase(String name) {
        if (name == null) return Optional.empty();
        return List.of("CUSTOMER", "STAFF", "MANAGER").stream()
                .filter(role -> role.equalsIgnoreCase(name))
                .findFirst().map(role -> {
                    Role result = new Role();
                    result.setRoleName(role);
                    result.setDescription(role);
                    return result;
                });
    }

    public Role save(Role role) {
        return findByRoleNameIgnoreCase(role.getRoleName())
                .orElseThrow(() -> new IllegalArgumentException("Vai trò không có trong schema"));
    }
}
