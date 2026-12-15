package com.pragma.plazoleta.foodcourt.consumer.mapper;

import com.pragma.plazoleta.foodcourt.consumer.user.UserResponse;
import com.pragma.plazoleta.foodcourt.model.user.Role;
import com.pragma.plazoleta.foodcourt.model.user.User;

import java.util.Arrays;

public final class UserResponseMapper {

    private UserResponseMapper() {}

    public static User toDomain(UserResponse userResponse) {
        return User.builder()
                .id(userResponse.id())
                .role(toRole(userResponse.role()))
                .cellPhone(userResponse.cellPhone())
                .build();
    }

    private static Role toRole(String roleName) {
        return Arrays.stream(Role.values())
                .filter(role -> role.name().equals(roleName))
                .findFirst()
                .orElse(null);
    }
}
