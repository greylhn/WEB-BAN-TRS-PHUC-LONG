package com.phuclong.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public class OrderRequest {

    @Size(max = 20, message = "Loại đơn hàng tối đa 20 ký tự")
    private String orderType; // DELIVERY (mặc định) hoặc PICKUP

    @Size(max = 500, message = "Địa chỉ giao hàng tối đa 500 ký tự")
    private String deliveryAddress;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
    private String note;

    // Tùy chọn nếu frontend có gửi kèm để hiển thị/ghi chú
    private String customerName;
    private String phone;

    @NotEmpty(message = "Đơn hàng phải có ít nhất 1 sản phẩm")
    @Valid
    private List<OrderItemRequest> items;

    public OrderRequest() {}

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public List<OrderItemRequest> getItems() { return items; }
    public void setItems(List<OrderItemRequest> items) { this.items = items; }
}