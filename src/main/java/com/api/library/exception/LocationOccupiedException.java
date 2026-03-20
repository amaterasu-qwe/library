package com.api.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class LocationOccupiedException extends RuntimeException {
    public LocationOccupiedException(Long cabinetId, int shelfNumber, int placeNumber) {
        super("Location is already occupied: cabinet " + cabinetId +
                ", shelf " + shelfNumber + ", place " + placeNumber);
    }
}