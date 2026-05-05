package com.re.session14_04.service;

import com.re.session14_04.model.Order;
import com.re.session14_04.model.Product;
import com.re.session14_04.repository.OrderRepository;
import com.re.session14_04.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CheckoutService {
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional(rollbackFor = Exception.class)
    public void reserveProduct(Long productId, Integer qty) throws Exception {
        Product product = productRepository.findByIdWithLock(productId)
                .orElseThrow(() -> new Exception("Sản phẩm không tồn tại!"));

        if (product.getStockQuantity() < qty) {
            throw new Exception("Không đủ hàng trong kho!");
        }

        // Trừ kho tạm thời
        product.setStockQuantity(product.getStockQuantity() - qty);
        productRepository.save(product);

        // Tạo đơn hàng tạm giữ
        Order order = new Order();
        order.setProductId(productId);
        order.setQuantity(qty);
        order.setStatus("PENDING");
        order.setExpireAt(LocalDateTime.now().plusMinutes(15));
        orderRepository.save(order);
    }
}