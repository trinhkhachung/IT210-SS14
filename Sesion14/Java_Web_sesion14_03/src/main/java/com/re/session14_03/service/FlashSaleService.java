package com.re.session14_03.service;

import com.re.session14_03.model.Product;
import com.re.session14_03.repository.OrderRepository;
import com.re.session14_03.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlashSaleService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional(rollbackFor = Exception.class)
    public void buyNow(Long userId, Long productId, int quantity) throws Exception {

        // Bước 1: Tìm và khóa sản phẩm (Nếu Thread khác đang giữ khóa, Thread này sẽ đợi)
        Product product = productRepository.findByIdWithLock(productId)
                .orElseThrow(() -> new Exception("Sản phẩm không tồn tại!"));

        // Bước 2: Kiểm tra tồn kho
        if (product.getStockQuantity() < quantity) {
            throw new Exception("Hết hàng! iPhone 15 đã được bán hết.");
        }

        // Bước 3: Trừ kho
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        // Bước 4: Tạo đơn hàng
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setStatus("SUCCESS");

        orderRepository.save(order);
    }
}