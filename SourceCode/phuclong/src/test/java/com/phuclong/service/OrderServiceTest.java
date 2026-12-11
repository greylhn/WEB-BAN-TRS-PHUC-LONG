package com.phuclong.service;

import com.phuclong.dto.OrderItemRequest;
import com.phuclong.dto.OrderRequest;
import com.phuclong.dto.OrderResponse;
import com.phuclong.entity.Order;
import com.phuclong.entity.OrderStatus;
import com.phuclong.entity.Product;
import com.phuclong.entity.User;
import com.phuclong.exception.BadRequestException;
import com.phuclong.exception.ResourceNotFoundException;
import com.phuclong.repository.OrderRepository;
import com.phuclong.repository.ProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private Product milkTea;
    private Product peachTea;

    @BeforeEach
    void setUp() {
        User mockUser = new User();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        mockUser,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
                )
        );

        milkTea = new Product();
        milkTea.setProductId(1);
        milkTea.setProductName("Trà sữa truyền thống");
        milkTea.setPrice(new BigDecimal("45000.00"));
        milkTea.setIsAvailable(true);

        peachTea = new Product();
        peachTea.setProductId(3);
        peachTea.setProductName("Trà đào");
        peachTea.setPrice(new BigDecimal("42000.00"));
        peachTea.setIsAvailable(true);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("TC04 & TC07: Tạo đơn hợp lệ với 2 món, tự tính subtotal và totalAmount từ giá DB")
    void createOrder_ValidItems_CalculatesTotalFromDbPrice() {
        OrderRequest request = new OrderRequest();
        request.setOrderType("DELIVERY");
        request.setDeliveryAddress("Thu Duc, TP. Ho Chi Minh");
        request.setNote("Ít đá, ít đường");
        request.setItems(List.of(
                new OrderItemRequest(1, 2, "L", 70, 50), // 2 * 45,000 = 90,000
                new OrderItemRequest(3, 1, "M", 100, 100) // 1 * 42,000 = 42,000
        ));

        when(productRepository.findById(1)).thenReturn(Optional.of(milkTea));
        when(productRepository.findById(3)).thenReturn(Optional.of(peachTea));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order saved = invocation.getArgument(0);
            saved.setOrderId(101);
            return saved;
        });

        OrderResponse response = orderService.createOrder(request);

        assertNotNull(response);
        assertEquals(101, response.getOrderId());
        assertEquals("PENDING", response.getOrderStatus());
        assertEquals("Chờ xác nhận", response.getStatusLabel());
        assertEquals(new BigDecimal("132000.00"), response.getTotalAmount());
        assertEquals(2, response.getItems().size());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("TC05: Từ chối đơn hàng rỗng hoặc số lượng <= 0")
    void createOrder_EmptyOrZeroQuantity_ThrowsBadRequest() {
        OrderRequest emptyRequest = new OrderRequest();
        emptyRequest.setItems(List.of());
        assertThrows(BadRequestException.class, () -> orderService.createOrder(emptyRequest));

        OrderRequest zeroQtyRequest = new OrderRequest();
        zeroQtyRequest.setDeliveryAddress("Thu Duc");
        zeroQtyRequest.setItems(List.of(new OrderItemRequest(1, 0)));

        assertThrows(BadRequestException.class, () -> orderService.createOrder(zeroQtyRequest));
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("TC06: Từ chối khi productId không tồn tại trong DB")
    void createOrder_ProductNotFound_ThrowsNotFound() {
        OrderRequest request = new OrderRequest();
        request.setDeliveryAddress("Thu Duc");
        request.setItems(List.of(new OrderItemRequest(999, 1)));

        when(productRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.createOrder(request));
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("TC09: Chuyển trạng thái hợp lệ từ PENDING sang CONFIRMED")
    void updateOrderStatus_PendingToConfirmed_Success() {
        Order existingOrder = new Order();
        existingOrder.setOrderId(101);
        existingOrder.setOrderStatus(OrderStatus.PENDING.name());
        existingOrder.setTotalAmount(new BigDecimal("90000.00"));

        when(orderRepository.findWithDetailsByOrderId(101)).thenReturn(Optional.of(existingOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.updateOrderStatus(101, "CONFIRMED");

        assertEquals("CONFIRMED", response.getOrderStatus());
        assertEquals("Đã xác nhận", response.getStatusLabel());
    }

    @Test
    @DisplayName("TC10: Từ chối chuyển nhảy cóc từ PENDING sang COMPLETED")
    void updateOrderStatus_PendingToCompleted_ThrowsBadRequest() {
        Order existingOrder = new Order();
        existingOrder.setOrderId(101);
        existingOrder.setOrderStatus(OrderStatus.PENDING.name());

        when(orderRepository.findWithDetailsByOrderId(101)).thenReturn(Optional.of(existingOrder));

        assertThrows(BadRequestException.class,
                () -> orderService.updateOrderStatus(101, "COMPLETED"));
        verify(orderRepository, never()).save(any());
    }
}