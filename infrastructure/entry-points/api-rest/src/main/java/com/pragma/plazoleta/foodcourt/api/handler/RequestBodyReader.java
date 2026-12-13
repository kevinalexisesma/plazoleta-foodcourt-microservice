package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.error.ApiErrorMessage;
import jakarta.servlet.ServletException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.servlet.function.ServerRequest;

import java.io.IOException;

public final class RequestBodyReader {

    private RequestBodyReader() {}

    public static <T> T readBody(ServerRequest request, Class<T> bodyType) throws ServletException, IOException {
        T body = request.body(bodyType);
        if (body == null) {
            throw new HttpMessageNotReadableException(
                    ApiErrorMessage.MISSING_BODY.getMessage(),
                    new ServletServerHttpRequest(request.servletRequest())
            );
        }
        return body;
    }
}
