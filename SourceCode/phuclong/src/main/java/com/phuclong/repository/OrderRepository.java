package com.phuclong.repository;

import com.phuclong.entity.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    @EntityGraph(attributePaths = {"orderDetails", "orderDetails.product", "user"})
    List<Order> findAllByOrderByOrderDateDesc();

    @EntityGraph(attributePaths = {"orderDetails", "orderDetails.product", "user"})
    List<Order> findByOrderStatusOrderByOrderDateDesc(String orderStatus);

    @EntityGraph(attributePaths = {"orderDetails", "orderDetails.product", "user"})
    Optional<Order> findWithDetailsByOrderId(Integer orderId);

    @EntityGraph(attributePaths = {"orderDetails", "orderDetails.product", "user"})
    List<Order> findByUser_UserIdOrderByOrderDateDesc(Integer userId);
}