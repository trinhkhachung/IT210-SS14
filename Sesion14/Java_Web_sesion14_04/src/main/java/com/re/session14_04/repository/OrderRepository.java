package com.re.session14_04.repository;

import com.re.session14_04.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByStatusAndExpireAtBefore(String status, LocalDateTime now);

}