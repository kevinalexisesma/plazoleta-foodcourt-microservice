package com.pragma.plazoleta.foodcourt.api.error;

import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.InvalidStatusChangeException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponse;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.net.URI;

@Slf4j
@Component
public class GlobalErrorHandler {

    public ServerResponse handle(Throwable error, ServerRequest request) {
        ProblemDetail problemDetail = toProblemDetail(error, request);
        problemDetail.setInstance(URI.create(request.path()));

        return ServerResponse.status(problemDetail.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemDetail);
    }

    private static ProblemDetail toProblemDetail(Throwable error, ServerRequest request) {
        return switch (error) {
            case DomainValidationException exception -> problem(HttpStatus.BAD_REQUEST, exception.getMessage());
            case AlreadyExistsException exception -> problem(HttpStatus.CONFLICT, exception.getMessage());
            case InvalidStatusChangeException exception -> problem(HttpStatus.CONFLICT, exception.getMessage());
            case NotFoundException exception -> problem(HttpStatus.NOT_FOUND, exception.getMessage());
            case ForbiddenOperationException exception -> problem(HttpStatus.FORBIDDEN, exception.getMessage());
            case ExternalServiceException exception -> serviceUnavailable(exception, request);
            case HttpMessageNotReadableException _ ->
                    problem(HttpStatus.BAD_REQUEST, ApiErrorMessage.MALFORMED_BODY.getMessage());
            case ErrorResponse errorResponse -> errorResponse.getBody();
            default -> unexpectedError(error, request);
        };
    }

    private static ProblemDetail serviceUnavailable(ExternalServiceException exception, ServerRequest request) {
        log.warn("External service unavailable processing {} {}", request.method(), request.path(), exception);
        return problem(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage());
    }

    private static ProblemDetail unexpectedError(Throwable error, ServerRequest request) {
        log.error("Unexpected error processing {} {}", request.method(), request.path(), error);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, ApiErrorMessage.UNEXPECTED_ERROR.getMessage());
    }

    private static ProblemDetail problem(HttpStatus status, String detail) {
        return ProblemDetail.forStatusAndDetail(status, detail);
    }
}
