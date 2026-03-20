package com.api.library.controller;

import com.api.library.entity.Cabinet;
import com.api.library.service.CabinetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cabinets")
public class CabinetController {

    private final CabinetService cabinetService;

    public CabinetController(CabinetService cabinetService) {
        this.cabinetService = cabinetService;
    }

    @GetMapping
    public List<Cabinet> getAll () {
        return cabinetService.getAll();
    }

    @PostMapping
    public ResponseEntity<Cabinet> create () {
        Cabinet savedCabinet = cabinetService.create(new Cabinet());
        URI location = URI.create("/api/cabinets/" + savedCabinet.getId());
        return ResponseEntity.created(location).body(savedCabinet);
    }

}
