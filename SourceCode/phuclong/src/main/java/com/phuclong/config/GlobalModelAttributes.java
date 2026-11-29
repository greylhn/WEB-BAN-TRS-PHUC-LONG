package com.phuclong.config;

import com.phuclong.entity.Employee;
import com.phuclong.entity.User;
import com.phuclong.repository.EmployeeRepository;
import com.phuclong.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Exposes authenticated user info (name, role, employee details) to Thymeleaf views.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final EmployeeRepository employeeRepository;

    public GlobalModelAttributes(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @ModelAttribute
    public void addUserAttributes(Model model, Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails details)) {
            return;
        }

        User user = details.getUser();
        model.addAttribute("currentUsername", user.getUsername());
        model.addAttribute("currentRole", details.getRoleName());
        model.addAttribute("staffName", user.getFullName());
        model.addAttribute("staffRoleDesc", details.getRoleDescription());
        model.addAttribute("staffEmail", user.getEmail());
        model.addAttribute("staffPhone", user.getPhone());

        Employee employee = employeeRepository.findByUser_UserId(user.getUserId()).orElse(null);
        if (employee != null) {
            model.addAttribute("staffCode", employee.getEmployeeCode());
        }
    }
}
