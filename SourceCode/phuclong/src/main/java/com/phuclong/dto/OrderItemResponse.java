package com.phuclong.dto;

import java.math.BigDecimal;

public class OrderItemResponse {
    private Integer orderDetailId;
    private Integer productId;
    private String productName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private String size;
    private Integer sugarLevel;
    private Integer iceLevel;

    public OrderItemResponse() {}

    public OrderItemResponse(Integer orderDetailId, Integer productId, String productName,
                             Integer quantity, BigDecimal unitPrice, BigDecimal subtotal,
                             String size, Integer sugarLevel, Integer iceLevel) {
        this.orderDetailId = orderDetailId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
        this.size = size;
        this.sugarLevel = sugarLevel;
        this.iceLevel = iceLevel;
    }

    public Integer getOrderDetailId() { return orderDetailId; }
    public void setOrderDetailId(Integer orderDetailId) { this.orderDetailId = orderDetailId; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public Integer getSugarLevel() { return sugarLevel; }
    public void setSugarLevel(Integer sugarLevel) { this.sugarLevel = sugarLevel; }
    public Integer getIceLevel() { return iceLevel; }
    public void setIceLevel(Integer iceLevel) { this.iceLevel = iceLevel; }
}