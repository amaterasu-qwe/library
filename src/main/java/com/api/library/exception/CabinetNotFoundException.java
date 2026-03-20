package com.api.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)

public class CabinetNotFoundException extends RuntimeException{

    public CabinetNotFoundException (Long id) {
        super("Cabinet with id " + id + " not found");
    }

    public CabinetNotFoundException (String message) {
        super(message);
    }

}
