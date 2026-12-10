package com.pragma.plazoleta.foodcourt.consumer.user;

import com.pragma.plazoleta.foodcourt.consumer.mapper.UserResponseMapper;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
import com.pragma.plazoleta.foodcourt.model.user.User;
import com.pragma.plazoleta.foodcourt.model.user.gateways.UserGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserRestConsumer implements UserGateway {

    private static final String USER_BY_ID_PATH = "/api/v1/users/{id}";

    private final RestClient userRestClient;

    @Override
    public Optional<User> findById(Long id) {
        try {
            UserResponse userResponse = userRestClient.get()
                    .uri(USER_BY_ID_PATH, id)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(UserResponse.class);
            return Optional.ofNullable(userResponse)
                    .map(UserResponseMapper::toDomain);
        } catch (HttpClientErrorException.NotFound exception) {
            return Optional.empty();
        } catch (RestClientException exception) {
            throw new ExternalServiceException(ErrorMessage.USER_SERVICE_UNAVAILABLE.format(), exception);
        }
    }
}
