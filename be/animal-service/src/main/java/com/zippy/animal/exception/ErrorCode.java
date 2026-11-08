package com.zippy.animal.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import com.zippy.animal.constant.AnimalMessages;

@Getter @RequiredArgsConstructor
public enum ErrorCode {
    INVALID_INPUT(HttpStatus.BAD_REQUEST),
    INVALID_PAGINATION(HttpStatus.BAD_REQUEST),
    INVALID_IMAGE_REFERENCES(HttpStatus.BAD_REQUEST),
    INVALID_IMAGES(HttpStatus.BAD_REQUEST),
    RESCUE_REQUEST_NOT_FOUND(HttpStatus.BAD_REQUEST),
    USE_DELETE_TO_ARCHIVE(HttpStatus.BAD_REQUEST),
    DELETE_CONFIRMATION_REQUIRED(HttpStatus.BAD_REQUEST),
    AUTH_UNAUTHORIZED(HttpStatus.UNAUTHORIZED),
    AUTH_FORBIDDEN(HttpStatus.FORBIDDEN),
    ANIMAL_NOT_FOUND(HttpStatus.NOT_FOUND),
    IMAGE_NOT_FOUND(HttpStatus.NOT_FOUND),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND),
    PROFILE_ARCHIVED(HttpStatus.CONFLICT),
    DATA_CONFLICT(HttpStatus.CONFLICT),
    UPLOAD_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE),
    DATABASE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE),
    AUTH_DEPENDENCY_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE),
    IMAGE_STORAGE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus status;
    public String getMessage() { return AnimalMessages.REQUEST_FAILED; }
}
