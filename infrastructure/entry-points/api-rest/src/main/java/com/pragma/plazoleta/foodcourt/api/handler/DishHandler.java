package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.dto.ChangeDishStatusRequest;
import com.pragma.plazoleta.foodcourt.api.dto.CreateDishRequest;
import com.pragma.plazoleta.foodcourt.api.dto.UpdateDishRequest;
import com.pragma.plazoleta.foodcourt.api.error.ApiErrorMessage;
import com.pragma.plazoleta.foodcourt.api.mapper.DishRestMapper;
import com.pragma.plazoleta.foodcourt.api.router.DishRouterRest;
import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.usecase.changedishstatus.ChangeDishStatusUseCase;
import com.pragma.plazoleta.foodcourt.usecase.createdish.CreateDishUseCase;
import com.pragma.plazoleta.foodcourt.usecase.listdishes.ListDishesUseCase;
import com.pragma.plazoleta.foodcourt.usecase.updatedish.UpdateDishUseCase;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;

@Component
@RequiredArgsConstructor
public class DishHandler {

    private final CreateDishUseCase createDishUseCase;
    private final UpdateDishUseCase updateDishUseCase;
    private final ChangeDishStatusUseCase changeDishStatusUseCase;
    private final ListDishesUseCase listDishesUseCase;
    private final RequestBodyReader requestBodyReader;

    public ServerResponse createDish(ServerRequest request) throws ServletException, IOException {
        Long userId = AuthenticatedUserReader.readUserId(request);
        Long restaurantId = PathVariableReader.readId(
                request, DishRouterRest.RESTAURANT_ID_VARIABLE, ApiErrorMessage.INVALID_RESTAURANT_ID);
        CreateDishRequest createDishRequest = requestBodyReader.readBody(request, CreateDishRequest.class);
        Dish savedDish = createDishUseCase.createDish(
                DishRestMapper.toDomain(restaurantId, createDishRequest), userId);

        return ServerResponse.created(dishLocation(savedDish.getId()))
                .body(DishRestMapper.toResponse(savedDish));
    }

    public ServerResponse updateDish(ServerRequest request) throws ServletException, IOException {
        Long userId = AuthenticatedUserReader.readUserId(request);
        Long dishId = PathVariableReader.readId(
                request, DishRouterRest.DISH_ID_VARIABLE, ApiErrorMessage.INVALID_DISH_ID);
        UpdateDishRequest updateDishRequest = requestBodyReader.readBody(request, UpdateDishRequest.class);
        Dish updatedDish = updateDishUseCase.updateDish(dishId, DishRestMapper.toDomain(updateDishRequest), userId);

        return ServerResponse.ok()
                .body(DishRestMapper.toResponse(updatedDish));
    }

    public ServerResponse changeDishStatus(ServerRequest request) throws ServletException, IOException {
        Long userId = AuthenticatedUserReader.readUserId(request);
        Long dishId = PathVariableReader.readId(
                request, DishRouterRest.DISH_ID_VARIABLE, ApiErrorMessage.INVALID_DISH_ID);
        ChangeDishStatusRequest changeDishStatusRequest = requestBodyReader.readBody(
                request, ChangeDishStatusRequest.class);
        Dish updatedDish = changeDishStatusUseCase.changeDishStatus(dishId, changeDishStatusRequest.active(), userId);

        return ServerResponse.ok()
                .body(DishRestMapper.toResponse(updatedDish));
    }

    public ServerResponse listDishes(ServerRequest request) {
        Long restaurantId = PathVariableReader.readId(
                request, DishRouterRest.RESTAURANT_ID_VARIABLE, ApiErrorMessage.INVALID_RESTAURANT_ID);
        Long categoryId = readCategoryId(request);
        PageQuery pageQuery = PageQueryReader.readPageQuery(request);
        PageResult<Dish> dishes = listDishesUseCase.listDishes(restaurantId, categoryId, pageQuery);

        return ServerResponse.ok()
                .body(DishRestMapper.toPageResponse(dishes, pageQuery));
    }

    private static Long readCategoryId(ServerRequest request) {
        try {
            return request.param(DishRouterRest.CATEGORY_ID_PARAMETER)
                    .map(Long::valueOf)
                    .orElse(null);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, ApiErrorMessage.INVALID_CATEGORY_ID.getMessage(), exception);
        }
    }

    private static URI dishLocation(Long dishId) {
        return UriComponentsBuilder.fromPath(DishRouterRest.DISH_BY_ID_PATH)
                .buildAndExpand(dishId)
                .toUri();
    }
}
