package com.pragma.plazoleta.foodcourt.jpa.category;

import com.pragma.plazoleta.foodcourt.model.category.gateways.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final CategoryDataRepository categoryDataRepository;

    @Override
    public boolean existsById(Long id) {
        return categoryDataRepository.existsById(id);
    }
}
