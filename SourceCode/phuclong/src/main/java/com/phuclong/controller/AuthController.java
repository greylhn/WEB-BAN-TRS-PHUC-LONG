package com.phuclong.controller;

import com.phuclong.config.CustomAuthenticationSuccessHandler;
import com.phuclong.dto.RegisterRequest;
import com.phuclong.service.UserService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (isAuthenticated(authentication)) {
            return "redirect:" + CustomAuthenticationSuccessHandler.resolveTargetUrl(authentication);
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication authentication, Model model) {
        if (isAuthenticated(authentication)) {
            return "redirect:" + CustomAuthenticationSuccessHandler.resolveTargetUrl(authentication);
        }
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Authentication authentication
    ) {
        if (isAuthenticated(authentication)) {
            return "redirect:" + CustomAuthenticationSuccessHandler.resolveTargetUrl(authentication);
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.registerCustomer(registerRequest);
        } catch (UserService.RegistrationException ex) {
            bindingResult.rejectValue(ex.getField(), "duplicate", ex.getMessage());
            return "register";
        } catch (DataIntegrityViolationException ex) {
            bindingResult.reject("registrationError", "Tên đăng nhập hoặc email đã tồn tại trong hệ thống.");
            return "register";
        } catch (IllegalStateException ex) {
            bindingResult.reject("registrationError", ex.getMessage());
            return "register";
        }

        redirectAttributes.addFlashAttribute("registerSuccess", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        return "redirect:/login";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "403";
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
