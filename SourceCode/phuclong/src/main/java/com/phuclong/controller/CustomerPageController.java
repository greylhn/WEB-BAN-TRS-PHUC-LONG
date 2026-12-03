package com.phuclong.controller;

import com.phuclong.entity.Category;
import com.phuclong.entity.Product;
import com.phuclong.service.CategoryService;
import com.phuclong.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class CustomerPageController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public CustomerPageController(
            ProductService productService,
            CategoryService categoryService
    ) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/products")
    public String menu(Model model) {

        List<Category> categories = categoryService
                .getAllCategories()
                .stream()
                .filter(category ->
                        Boolean.TRUE.equals(category.getIsActive()))
                .toList();

        List<Product> products = productService
                .getAllProducts()
                .stream()
                .filter(product ->
                        Boolean.TRUE.equals(product.getIsAvailable()))
                .toList();

        model.addAttribute("categories", categories);

        model.addAttribute("products", products);

        return "customer/menu";
    }
    @GetMapping("/cart")
    public String cart() {
        return "customer/cart";
    }
    // TRANG THANH TOÁN
    @GetMapping("/checkout")
    public String checkout() {
        return "customer/checkout";
    }
}
