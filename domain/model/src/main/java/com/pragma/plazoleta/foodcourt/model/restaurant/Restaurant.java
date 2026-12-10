package com.pragma.plazoleta.foodcourt.model.restaurant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Restaurant {

    private Long id;
    private String name;
    private String address;
    private String nit;
    private String phone;
    private String logoUrl;
    private Long ownerId;
}
