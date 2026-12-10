package com.pragma.plazoleta.foodcourt.consumer.mapper;

import com.pragma.plazoleta.foodcourt.consumer.user.UserResponse;
import com.pragma.plazoleta.foodcourt.model.user.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserResponseMapperTest {

    @Test
    void shouldMapIdAndRoleFromResponseToUser() {
        UserResponse userResponse = new UserResponse(5L, "OWNER");

        User user = UserResponseMapper.toDomain(userResponse);

        assertThat(user).usingRecursiveComparison().isEqualTo(userResponse);
    }
}
