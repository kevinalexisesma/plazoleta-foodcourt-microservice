package com.pragma.plazoleta.foodcourt.consumer.user;

public record UserResponse(
        Long id,
        String role,
        String cellPhone
) {
}
