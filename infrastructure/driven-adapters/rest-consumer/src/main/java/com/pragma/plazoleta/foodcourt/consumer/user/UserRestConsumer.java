package com.pragma.plazoleta.foodcourt.consumer.user;

import com.pragma.plazoleta.foodcourt.consumer.config.RestConsumerConfig;
import com.pragma.plazoleta.foodcourt.consumer.mapper.UserResponseMapper;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
import com.pragma.plazoleta.foodcourt.model.user.User;
import com.pragma.plazoleta.foodcourt.model.user.gateways.UserGateway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@Component
public class UserRestConsumer implements UserGateway {

    private static final String ID_PATH = "/{id}";

    private final RestClient userRestClient;
    private final String usersPath;

    public UserRestConsumer(@Qualifier(RestConsumerConfig.USER_REST_CLIENT) RestClient userRestClient,
                            @Value("${adapter.users.users-path}") String usersPath) {
        this.userRestClient = userRestClient;
        this.usersPath = usersPath;
    }

    @Override
    public Optional<User> findById(Long id) {
        try {
            UserResponse userResponse = userRestClient.get()
                    .uri(usersPath + ID_PATH, id)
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
