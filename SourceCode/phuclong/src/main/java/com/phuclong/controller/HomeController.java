
package com.phuclong.controller;

import com.phuclong.service.CategoryService;
import com.phuclong.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public HomeController(
            ProductService productService,
            CategoryService categoryService
    ) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home(Model model) {

        // Lấy danh sách sản phẩm từ database
        model.addAttribute(
                "featuredProducts",
                productService.getAllProducts()
        );

        // Lấy danh sách danh mục từ database
        model.addAttribute(
                "categories",
                categoryService.getAllCategories()
        );

        return "home";
    }
}
