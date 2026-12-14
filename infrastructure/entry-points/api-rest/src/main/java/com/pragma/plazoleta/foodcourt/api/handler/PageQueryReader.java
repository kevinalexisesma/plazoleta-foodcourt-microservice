package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.error.ApiErrorMessage;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;

import java.util.Optional;

public final class PageQueryReader {

    public static final String PAGE_PARAMETER = "page";
    public static final int DEFAULT_PAGE = 0;
    public static final int MIN_PAGE = 0;
    public static final int MAX_PAGE = 1_000_000;

    public static final String SIZE_PARAMETER = "size";
    public static final int DEFAULT_SIZE = 10;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 50;

    private PageQueryReader() {}

    public static PageQuery readPageQuery(ServerRequest request) {
        return new PageQuery(
                readNumber(request, PAGE_PARAMETER, DEFAULT_PAGE, MIN_PAGE, MAX_PAGE),
                readNumber(request, SIZE_PARAMETER, DEFAULT_SIZE, MIN_SIZE, MAX_SIZE)
        );
    }

    private static int readNumber(ServerRequest request, String name, int defaultValue, int min, int max) {
        Optional<String> value = request.param(name);
        if (value.isEmpty()) {
            return defaultValue;
        }

        try {
            int number = Integer.parseInt(value.get());
            if (number < min || number > max) {
                throw invalidNumber(name, min, max);
            }
            return number;
        } catch (NumberFormatException _) {
            throw invalidNumber(name, min, max);
        }
    }

    private static ResponseStatusException invalidNumber(String name, int min, int max) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST, ApiErrorMessage.INVALID_PAGE_PARAMETER.getMessage().formatted(name, min, max));
    }
}
