package com.pragma.plazoleta.foodcourt.model.user.gateways;

import com.pragma.plazoleta.foodcourt.model.user.User;

import java.util.Optional;

public interface UserGateway {

    Optional<User> findById(Long id);
}
