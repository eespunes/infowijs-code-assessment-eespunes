package com.infowijs.conferences.exception

import com.infowijs.conferences.openapi.model.Error
import jakarta.validation.ConstraintViolationException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class RestExceptionHandler {

    @ExceptionHandler(ApiException::class)
    fun onApiException(ex: ApiException): ResponseEntity<Error> =
        ResponseEntity.status(ex.status)
            .body(Error(code = ex.status.value(), message = ex.message ?: ex.status.reasonPhrase))

    @ExceptionHandler(IllegalArgumentException::class)
    fun onBadRequest(ex: IllegalArgumentException): ResponseEntity<Error> =
        ResponseEntity.badRequest()
            .body(Error(code = 400, message = ex.message ?: "Invalid input"))

    @ExceptionHandler(ConstraintViolationException::class)
    fun onConstraintViolation(ex: ConstraintViolationException): ResponseEntity<Error> =
        ResponseEntity.badRequest()
            .body(Error(code = 400, message = ex.constraintViolations.joinToString(", ") { it.message }))

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun onDataIntegrityViolation(ex: DataIntegrityViolationException): ResponseEntity<Error> =
        ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Error(code = 409, message = "The request conflicts with existing data"))
}
