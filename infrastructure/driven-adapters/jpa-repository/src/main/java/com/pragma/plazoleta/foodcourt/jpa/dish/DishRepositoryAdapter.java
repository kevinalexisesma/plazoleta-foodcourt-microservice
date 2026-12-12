package com.pragma.plazoleta.foodcourt.jpa.dish;

import com.pragma.plazoleta.foodcourt.jpa.mapper.DishDataMapper;
import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DishRepositoryAdapter implements DishRepository {

    private final DishDataRepository dishDataRepository;

    @Override
    public Dish save(Dish dish) {
        DishData savedDish = dishDataRepository.save(DishDataMapper.toData(dish));
        return DishDataMapper.toDomain(savedDish);
    }

    @Override
    public Optional<Dish> findById(Long id) {
        return dishDataRepository.findById(id)
                .map(DishDataMapper::toDomain);
    }
}
