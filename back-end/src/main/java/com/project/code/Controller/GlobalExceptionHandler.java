package com.project.code.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

//  Anota la clase con @RestControllerAdvice para manejar excepciones globalmente
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja las excepciones de tipo HttpMessageNotReadableException.
     * Se ejecuta típicamente cuando el cuerpo de la solicitud tiene una sintaxis JSON inválida.
     * 
     * @param ex Excepción capturada por Spring
     * @return Mapa con el mensaje de error estructurado
     */
    // Tipo de Excepción: Usa @ExceptionHandler para interceptar errores de lectura de mensajes HTTP
    @ExceptionHandler(HttpMessageNotReadableException.class)
    // Estado HTTP: Especifica que la respuesta tendrá un estado HTTP de 400 Bad Request
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleJsonParseException(HttpMessageNotReadableException ex) {
        Map<String, Object> response = new HashMap<>();
        
        // Clave de Retorno: Mensaje de error descriptivo con el valor exacto solicitado
        response.put("message", "Entrada inválida: Los datos proporcionados no son válidos.");
        
        return response;
    }
}