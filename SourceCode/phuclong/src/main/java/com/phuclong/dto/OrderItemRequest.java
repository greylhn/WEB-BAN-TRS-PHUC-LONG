package com.phuclong.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class OrderItemRequest {

    @NotNull(message = "Mã sản phẩm (productId) không được để trống")
    private Integer productId;

    @NotNull(message = "Số lượng (quantity) không được để trống")
    @Min(value = 1, message = "Số lượng sản phẩm phải lớn hơn 0")
    private Integer quantity;

    @Size(max = 20, message = "Kích cỡ (size) tối đa 20 ký tự")
    private String size;

    @Min(value = 0, message = "Mức đường tối thiểu là 0%")
    @Max(value = 100, message = "Mức đường tối đa là 100%")
    private Integer sugarLevel;

    @Min(value = 0, message = "Mức đá tối thiểu là 0%")
    @Max(value = 100, message = "Mức đá tối đa là 100%")
    private Integer iceLevel;

    public OrderItemRequest() {}

    public OrderItemRequest(Integer productId, Integer quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public OrderItemRequest(Integer productId, Integer quantity, String size, Integer sugarLevel, Integer iceLevel) {
        this.productId = productId;
        this.quantity = quantity;
        this.size = size;
        this.sugarLevel = sugarLevel;
        this.iceLevel = iceLevel;
    }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public Integer getSugarLevel() { return sugarLevel; }
    public void setSugarLevel(Integer sugarLevel) { this.sugarLevel = sugarLevel; }
    public Integer getIceLevel() { return iceLevel; }
    public void setIceLevel(Integer iceLevel) { this.iceLevel = iceLevel; }
}