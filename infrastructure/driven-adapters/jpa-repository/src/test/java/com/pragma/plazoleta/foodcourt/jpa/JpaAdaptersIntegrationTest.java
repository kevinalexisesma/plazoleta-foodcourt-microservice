package com.pragma.plazoleta.foodcourt.jpa;

import com.pragma.plazoleta.foodcourt.jpa.restaurant.RestaurantData;
import com.pragma.plazoleta.foodcourt.jpa.restaurant.RestaurantRepositoryAdapter;
import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@Import(RestaurantRepositoryAdapter.class)
@Testcontainers(disabledWithoutDocker = true)
class JpaAdaptersIntegrationTest {

    @Container
    @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @Autowired
    private RestaurantRepositoryAdapter restaurantRepositoryAdapter;

    @Autowired
    private EntityManager entityManager;

    private static Restaurant newRestaurant(String name, String nit) {
        return Restaurant.builder()
                .name(name)
                .address("Calle 10 # 5-20")
                .nit(nit)
                .phone("+573005698325")
                .logoUrl("https://cdn.example.com/logos/el-sabor.png")
                .ownerId(2L)
                .build();
    }

    @Test
    void shouldSaveRestaurantAndReadItBackFromDatabase() {
        Restaurant restaurant = newRestaurant("Restaurante El Sabor", "900123456");

        Restaurant savedRestaurant = restaurantRepositoryAdapter.save(restaurant);
        entityManager.flush();
        entityManager.clear();

        assertThat(savedRestaurant.getId()).isNotNull();
        assertThat(savedRestaurant).usingRecursiveComparison().ignoringFields("id").isEqualTo(restaurant);
        assertThat(entityManager.find(RestaurantData.class, savedRestaurant.getId()))
                .usingRecursiveComparison()
                .isEqualTo(savedRestaurant);
    }

    @Test
    void shouldThrowAlreadyExistsWhenNitIsAlreadySaved() {
        restaurantRepositoryAdapter.save(newRestaurant("El Sabor Centro", "900123457"));
        Restaurant restaurantWithSameNit = newRestaurant("El Sabor Norte", "900123457");

        assertThatThrownBy(() -> restaurantRepositoryAdapter.save(restaurantWithSameNit))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage(ErrorMessage.NIT_ALREADY_EXISTS.format())
                .hasCauseInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldTellWhetherNitIsAlreadySaved() {
        restaurantRepositoryAdapter.save(newRestaurant("El Sabor Sur", "900123458"));
        entityManager.flush();

        assertThat(restaurantRepositoryAdapter.existsByNit("900123458")).isTrue();
        assertThat(restaurantRepositoryAdapter.existsByNit("900123459")).isFalse();
    }
}
