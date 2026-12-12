package com.pragma.plazoleta.foodcourt.model.user;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RoleTest {

    @Test
    void shouldKeepTheRolesSharedWithOtherSystems() {
        assertThat(Role.values())
                .extracting(Role::name)
                .containsExactlyInAnyOrder("ADMIN", "OWNER", "EMPLOYEE", "CLIENT");
    }
}
