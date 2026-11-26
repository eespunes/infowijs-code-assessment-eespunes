package com.infowijs.conferences.exception

import org.springframework.http.HttpStatus

/** Errors from the OpenAPI spec. Each one is returned with its status and the Error body. */
sealed class ApiException(val status: HttpStatus, message: String) : RuntimeException(message)

/** The user is known but isn't allowed to do this. */
class ForbiddenException(message: String) : ApiException(HttpStatus.FORBIDDEN, message)

/** The requested conference, slot, booking or person doesn't exist. */
class NotFoundException(message: String) : ApiException(HttpStatus.NOT_FOUND, message)

/** The request clashes with the current data: a full slot, an existing booking, ... */
class ConflictException(message: String) : ApiException(HttpStatus.CONFLICT, message)
