package com.pragma.plazoleta.foodcourt.consumer.mapper;

import com.pragma.plazoleta.foodcourt.consumer.user.UserResponse;
import com.pragma.plazoleta.foodcourt.model.user.Role;
import com.pragma.plazoleta.foodcourt.model.user.User;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class UserResponseMapperTest {

    @ParameterizedTest
    @EnumSource(Role.class)
    void shouldMapIdRoleAndCellPhoneFromResponseToUser(Role role) {
        UserResponse userResponse = new UserResponse(5L, role.name(), "+573005698325");

        User user = UserResponseMapper.toDomain(userResponse);

        assertThat(user.getId()).isEqualTo(5L);
        assertThat(user.getRole()).isEqualTo(role);
        assertThat(user.getCellPhone()).isEqualTo("+573005698325");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"SUPERVISOR", "owner", ""})
    void shouldLeaveUserWithoutRoleWhenItIsUnknown(String unknownRole) {
        User user = UserResponseMapper.toDomain(new UserResponse(5L, unknownRole, "+573005698325"));

        assertThat(user.getId()).isEqualTo(5L);
        assertThat(user.getRole()).isNull();
    }
}
