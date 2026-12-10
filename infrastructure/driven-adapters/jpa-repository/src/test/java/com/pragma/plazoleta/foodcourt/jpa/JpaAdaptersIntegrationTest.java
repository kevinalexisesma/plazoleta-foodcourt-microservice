package com.pragma.plazoleta.foodcourt.jpa;

import com.pragma.plazoleta.foodcourt.jpa.restaurant.RestaurantData;
import com.pragma.plazoleta.foodcourt.jpa.restaurant.RestaurantRepositoryAdapter;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@Import(RestaurantRepositoryAdapter.class)
@Testcontainers(disabledWithoutDocker = true)
class JpaAdaptersIntegrationTest {

    private static final String SHARED_NIT = "900123456";

    @Container
    @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @Autowired
    private RestaurantRepositoryAdapter restaurantRepositoryAdapter;

    @Autowired
    private EntityManager entityManager;

    private static Restaurant newRestaurant(String name) {
        return Restaurant.builder()
                .name(name)
                .address("Calle 10 # 5-20")
                .nit(SHARED_NIT)
                .phone("+573005698325")
                .logoUrl("https://cdn.example.com/logos/el-sabor.png")
                .ownerId(2L)
                .build();
    }

    @Test
    void shouldSaveRestaurantAndReadItBackFromDatabase() {
        Restaurant restaurant = newRestaurant("Restaurante El Sabor");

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
    void shouldSaveRestaurantsThatShareTheSameNit() {
        Restaurant firstRestaurant = restaurantRepositoryAdapter.save(newRestaurant("El Sabor Centro"));
        Restaurant secondRestaurant = restaurantRepositoryAdapter.save(newRestaurant("El Sabor Norte"));
        entityManager.flush();

        assertThat(secondRestaurant.getId()).isNotEqualTo(firstRestaurant.getId());
        assertThat(secondRestaurant.getNit()).isEqualTo(firstRestaurant.getNit());
    }
}
