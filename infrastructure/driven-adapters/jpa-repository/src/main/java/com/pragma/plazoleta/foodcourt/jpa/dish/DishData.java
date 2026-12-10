package com.pragma.plazoleta.foodcourt.jpa.dish;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "platos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DishData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String name;

    @Column(name = "id_categoria", nullable = false)
    private Long categoryId;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String description;

    @Column(name = "precio", nullable = false)
    private Integer price;

    @Column(name = "id_restaurante", nullable = false)
    private Long restaurantId;

    @Column(name = "url_imagen", nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "activo", nullable = false)
    private Boolean active;
}
