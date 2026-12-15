package com.pragma.plazoleta.foodcourt.jpa.order;

import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_cliente", nullable = false)
    private Long clientId;

    @Column(name = "id_restaurante", nullable = false)
    private Long restaurantId;

    @Column(name = "id_chef")
    private Long employeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private OrderStatus status;

    @Column(name = "pin", length = 6)
    private String pin;

    @Column(name = "fecha", nullable = false)
    private Instant createdAt;

    @ElementCollection
    @CollectionTable(name = "pedidos_platos", joinColumns = @JoinColumn(name = "id_pedido"))
    private List<OrderDishData> dishes;
}
