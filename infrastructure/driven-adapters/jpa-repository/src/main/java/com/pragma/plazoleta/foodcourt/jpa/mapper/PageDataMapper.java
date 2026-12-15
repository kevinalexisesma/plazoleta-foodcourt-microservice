package com.pragma.plazoleta.foodcourt.jpa.mapper;

import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

public final class PageDataMapper {

    private PageDataMapper() {}

    public static PageRequest toPageRequest(PageQuery pageQuery, Sort sort) {
        return PageRequest.of(pageQuery.page(), pageQuery.size(), sort);
    }

    public static <T> PageResult<T> toPageResult(Page<T> page) {
        return new PageResult<>(page.getContent(), page.getTotalElements(), page.getTotalPages());
    }
}
