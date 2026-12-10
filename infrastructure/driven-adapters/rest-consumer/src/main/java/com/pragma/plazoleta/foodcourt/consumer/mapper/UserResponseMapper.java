package com.pragma.plazoleta.foodcourt.consumer.mapper;

import com.pragma.plazoleta.foodcourt.consumer.user.UserResponse;
import com.pragma.plazoleta.foodcourt.model.user.User;

public final class UserResponseMapper {

    private UserResponseMapper() {}

    public static User toDomain(UserResponse userResponse) {
        return User.builder()
                .id(userResponse.id())
                .role(userResponse.role())
                .build();
    }
}
