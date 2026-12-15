package com.pragma.plazoleta.foodcourt.jpa.order;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record OrderDishData(
        @Column(name = "id_plato", nullable = false) Long dishId,
        @Column(name = "cantidad", nullable = false) Integer quantity
) {
}
