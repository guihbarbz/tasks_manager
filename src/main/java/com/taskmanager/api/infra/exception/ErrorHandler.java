package com.taskmanager.api.infra.exception;

import com.taskmanager.api.domain.BusinessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ErrorHandler {

    // Cria um formato JSON limpo para a mensagem de erro
    public record ErrorResponseDTO(String erro) {}

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponseDTO> handleBusinessException(BusinessException ex) {
        // Pega a mensagem da nossa exceção e coloca dentro do JSON com status 400 Bad Request
        return ResponseEntity.badRequest().body(new ErrorResponseDTO(ex.getMessage()));
    }

    // BÔNUS SÊNIOR: Trata também os erros de @Valid (como o @NotBlank e @Future dos nossos DTOs)
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationException(org.springframework.web.bind.MethodArgumentNotValidException ex) {
        var errorMsg = ex.getFieldError().getDefaultMessage();
        return ResponseEntity.badRequest().body(new ErrorResponseDTO(errorMsg));
    }
}