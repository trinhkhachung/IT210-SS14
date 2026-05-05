package com.re.session14_03.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId; // ID người săn sale

    private Long productId; // ID sản phẩm săn được

    private Integer quantity; // Thường là 1 trong Flash Sale

    private String status; // SUCCESS, FAILED
}