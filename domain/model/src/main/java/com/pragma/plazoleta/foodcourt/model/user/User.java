package com.pragma.plazoleta.foodcourt.model.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder(toBuilder = true)
public class User {

    private Long id;
    private Role role;
    private String cellPhone;
}
