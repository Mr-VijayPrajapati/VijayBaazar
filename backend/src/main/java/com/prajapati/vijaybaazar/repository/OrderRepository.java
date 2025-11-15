
package com.prajapati.vijaybaazar.repository;

import com.prajapati.vijaybaazar.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    java.util.List<Order> findByUserId(Long userId);
    java.util.List<Order> findByCfOrderId(String cfOrderId);
}
