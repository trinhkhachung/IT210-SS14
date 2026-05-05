package com.re.session14_02;

import jakarta.websocket.Session;
import org.hibernate.Transaction;
import org.springframework.data.jpa.provider.HibernateUtils;

public void cancelOrder(Long orderId) {
    Session session = HibernateUtils.getSessionFactory().openSession();

    // [TECH LEAD CHÚ Ý]: Khai báo Transaction ở ngoài khối try
    // để có thể truy cập được nó trong khối catch
    Transaction tx = null;

    try {
        // Khởi tạo Transaction ở đây
        tx = session.beginTransaction();

        Order order = session.get(Order.class, orderId);
        if (order == null) {
            throw new Exception("Đơn hàng không tồn tại!");
        }

        // Bước 1: Hủy đơn hàng
        order.setStatus("CANCELLED");
        session.update(order);

        // Bước 2: Hoàn kho (Giả sử đơn hàng có 1 sản phẩm chính)
        Product product = session.get(Product.class, order.getProductId());

        // Cẩn thận: Nên check null cho Product trước khi update stock
        if (product != null) {
            product.setStock(product.getStock() + order.getQuantity());
            session.update(product);
        } else {
            throw new Exception("Không tìm thấy sản phẩm để hoàn kho!");
        }

        // Xác nhận hoàn tất tất cả các bước trên
        tx.commit();
        System.out.println("Hủy đơn và hoàn kho thành công!");

    } catch (Exception e) {
        // Xử lý để khôi phục dữ liệu nếu bước "Hoàn kho" thất bại
        if (tx != null) {
            tx.rollback(); // Lệnh Quay Xe: Hủy bỏ việc cập nhật trạng thái CANCELLED trước đó
            System.out.println("Phát hiện lỗi! Đã Rollback toàn bộ dữ liệu về trạng thái ban đầu.");
        }
        System.out.println("Lỗi hệ thống: " + e.getMessage());
    } finally {
        session.close();
    }
}