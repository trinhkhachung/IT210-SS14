package com.re.session14_04.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "products")
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;

    // Ánh xạ đúng theo câu hỏi trắc nghiệm của bạn
    @Column(name = "product_price")
    private Double price;

    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    private String status; // ACTIVE, INACTIVE

    // Dùng cho bài toán Flash Sale (Optimistic Lock)
    @Version
    private Long version;
}