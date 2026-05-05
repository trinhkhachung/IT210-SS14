package com.re.session14_04;

import com.re.session14_04.model.Order;
import com.re.session14_04.repository.OrderRepository;
import com.re.session14_04.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@EnableScheduling
public class StockCleanupTask {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    // Chạy mỗi phút một lần
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void releaseExpiredStock() {
        List<Order> expiredOrders = orderRepository
                .findAllByStatusAndExpireAtBefore("PENDING", LocalDateTime.now());

        for (Order order : expiredOrders) {
            try {
                // Hoàn kho
                productRepository.findById(order.getProductId()).ifPresent(product -> {
                    product.setStockQuantity(product.getStockQuantity() + order.getQuantity());
                    productRepository.save(product);
                });

                // Đổi trạng thái đơn hàng để không bị quét lại
                order.setStatus("CANCELLED_TIMEOUT");
                orderRepository.save(order);

                System.out.println("Đã hoàn kho cho đơn hàng: " + order.getId());
            } catch (Exception e) {
                // Log lỗi và để lần quét sau xử lý tiếp nếu fail
                System.err.println("Lỗi hoàn kho đơn " + order.getId() + ": " + e.getMessage());
            }
        }
    }
}