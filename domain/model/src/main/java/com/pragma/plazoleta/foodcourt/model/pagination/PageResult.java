package com.pragma.plazoleta.foodcourt.model.pagination;

import java.util.List;

public record PageResult<T>(List<T> content, long totalElements, int totalPages) {
}
