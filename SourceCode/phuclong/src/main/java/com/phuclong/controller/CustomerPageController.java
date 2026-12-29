package com.phuclong.controller;

import com.phuclong.entity.Category;
import com.phuclong.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class CustomerPageController {

    private final CategoryService categoryService;

    public CustomerPageController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Trang thực đơn
    @GetMapping("/products")
    public String menu(Model model) {

        List<Category> categories = categoryService
                .getAllCategories()
                .stream()
                .filter(category ->
                        Boolean.TRUE.equals(category.getIsActive()))
                .toList();

        model.addAttribute("categories", categories);

        return "customer/menu";
    }

    // Trang giỏ hàng
    @GetMapping("/cart")
    public String cart() {
        return "customer/cart";
    }

    // Trang thanh toán
    @GetMapping("/checkout")
    public String checkout() {
        return "customer/checkout";
    }
}