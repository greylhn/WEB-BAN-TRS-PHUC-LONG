package com.phuclong.service;

import com.phuclong.dto.OrderItemRequest;
import com.phuclong.dto.OrderItemResponse;
import com.phuclong.dto.OrderRequest;
import com.phuclong.dto.OrderResponse;
import com.phuclong.entity.Order;
import com.phuclong.entity.OrderDetail;
import com.phuclong.entity.OrderStatus;
import com.phuclong.entity.Product;
import com.phuclong.entity.User;
import com.phuclong.exception.BadRequestException;
import com.phuclong.exception.ResourceNotFoundException;
import com.phuclong.repository.OrderRepository;
import com.phuclong.repository.ProductRepository;
import com.phuclong.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("Đơn hàng phải có ít nhất 1 sản phẩm");
        }
        Order order = new Order();
        User user = currentUser();
        order.setUser(user);
        order.setCustomerName(request.getCustomerName() != null && !request.getCustomerName().isBlank()
                ? request.getCustomerName().trim() : user.getFullName());
        order.setPhone(request.getPhone() != null && !request.getPhone().isBlank()
                ? request.getPhone().trim() : user.getPhone());
        LocalDateTime now = LocalDateTime.now();
        order.setOrderDate(now);
        order.setCreatedAt(now);
        order.setOrderType(request.getOrderType() == null || request.getOrderType().isBlank()
                ? "DELIVERY" : request.getOrderType().trim().toUpperCase());
        order.setOrderStatus(OrderStatus.PENDING.name());
        order.setDeliveryAddress(request.getDeliveryAddress() == null ? "" : request.getDeliveryAddress());
        order.setNote(request.getNote());

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest item : request.getItems()) {
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new BadRequestException("Số lượng sản phẩm phải lớn hơn 0");
            }
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm: " + item.getProductId()));
            if (!Boolean.TRUE.equals(product.getIsAvailable())) {
                throw new BadRequestException("Sản phẩm hiện không khả dụng: " + product.getProductName());
            }
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            OrderDetail detail = new OrderDetail();
            detail.setProduct(product);
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(product.getPrice());
            detail.setBasePrice(product.getPrice());
            detail.setSubtotal(subtotal);
            detail.setSize(item.getSize());
            detail.setSugarLevel(item.getSugarLevel());
            detail.setIceLevel(item.getIceLevel());
            order.addOrderDetail(detail);
            total = total.add(subtotal);
        }
        order.setTotalAmount(total);
        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {
        return orderRepository.findByUser_UserIdOrderByOrderDateDesc(currentUser().getUserId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderForCustomer(Integer id) {
        Order order = findOrder(id);
        if (order.getUser() == null || !order.getUser().getUserId().equals(currentUser().getUserId())) {
            throw new ResourceNotFoundException("Không tìm thấy đơn hàng");
        }
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersForStaff(String status) {
        List<Order> orders = status == null || status.isBlank()
                ? orderRepository.findAllByOrderByOrderDateDesc()
                : orderRepository.findByOrderStatusOrderByOrderDateDesc(status.trim().toUpperCase());
        return orders.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Integer id) {
        return toResponse(findOrder(id));
    }

    @Transactional
    public OrderResponse updateOrderStatus(Integer id, String status) {
        Order order = findOrder(id);
        OrderStatus current;
        OrderStatus next;
        try {
            current = OrderStatus.valueOf(order.getOrderStatus());
            next = OrderStatus.valueOf(status.trim().toUpperCase());
        } catch (RuntimeException ex) {
            throw new BadRequestException("Trạng thái đơn hàng không hợp lệ");
        }
        if (!current.canTransitionTo(next)) {
            throw new BadRequestException("Không thể chuyển trạng thái từ " + current + " sang " + next);
        }
        order.setOrderStatus(next.name());
        return toResponse(orderRepository.save(order));
    }

    private Order findOrder(Integer id) {
        return orderRepository.findWithDetailsByOrderId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
    }

    private User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BadRequestException("Vui lòng đăng nhập để thực hiện thao tác");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails details) return details.getUser();
        if (principal instanceof User user) return user;
        throw new BadRequestException("Không xác định được tài khoản hiện tại");
    }

    private OrderResponse toResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getOrderId());
        User user = order.getUser();
        if (user != null) {
            response.setUserId(user.getUserId());
            response.setCustomerName(user.getFullName());
            response.setPhone(user.getPhone());
        }
        if (order.getCustomerName() != null) response.setCustomerName(order.getCustomerName());
        if (order.getPhone() != null) response.setPhone(order.getPhone());
        response.setOrderType(order.getOrderType());
        response.setDeliveryAddress(order.getDeliveryAddress());
        response.setOrderDate(order.getOrderDate());
        response.setCreatedAt(order.getCreatedAt() != null ? order.getCreatedAt() : order.getOrderDate());
        response.setOrderStatus(order.getOrderStatus());
        try { response.setStatusLabel(OrderStatus.valueOf(order.getOrderStatus()).getDisplayName()); }
        catch (RuntimeException ignored) { response.setStatusLabel(order.getOrderStatus()); }
        response.setTotalAmount(order.getTotalAmount());
        response.setNote(order.getNote());
        response.setItems(order.getOrderDetails().stream().map(detail -> new OrderItemResponse(
                detail.getOrderDetailId(), detail.getProduct().getProductId(), detail.getProduct().getProductName(),
                detail.getQuantity(), detail.getUnitPrice(), detail.getSubtotal(), detail.getSize(),
                detail.getSugarLevel(), detail.getIceLevel())).toList());
        return response;
    }
}
