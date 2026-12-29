package com.phuclong.controller;

import com.phuclong.service.ProductService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductApiController {

    private final ProductService productService;

    // Khởi tạo ProductService
    public ProductApiController(ProductService productService) {
        this.productService = productService;
    }

    // Dữ liệu sản phẩm trả về cho giao diện
    public record ProductResponse(
            Integer productId,
            String productName,
            String description,
            BigDecimal price,
            String imageUrl,
            Integer categoryId,
            String categoryName
    ) {}

    // Lấy danh sách sản phẩm đang bán
    @GetMapping
    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts() {

        return productService.getAllProducts()
                .stream()

                // Chỉ lấy sản phẩm đang bán
                .filter(product ->
                        Boolean.TRUE.equals(
                                product.getIsAvailable()
                        )
                )

                // Chỉ lấy danh mục đang hoạt động
                .filter(product ->
                        product.getCategory() != null &&
                        Boolean.TRUE.equals(
                                product.getCategory().getIsActive()
                        )
                )

                // Chuyển dữ liệu sang ProductResponse
                .map(product -> new ProductResponse(
                        product.getProductId(),
                        product.getProductName(),
                        product.getDescription(),
                        product.getPrice(),
                        product.getImageUrl(),
                        product.getCategory().getCategoryId(),
                        product.getCategory().getCategoryName()
                ))

                .toList();
    }
}