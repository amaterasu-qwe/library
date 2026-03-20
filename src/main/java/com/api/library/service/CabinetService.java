package com.api.library.service;

import com.api.library.entity.Cabinet;
import com.api.library.exception.CabinetNotFoundException;
import com.api.library.repository.CabinetRepository;

import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CabinetService {

    private CabinetRepository cabinetRepository;

    public CabinetService(CabinetRepository cabinetRepository) {
        this.cabinetRepository = cabinetRepository;
    }

    public Cabinet getCabinet (Long id) {
        return cabinetRepository.findById(id).orElseThrow(() -> new CabinetNotFoundException(id));
    }

    public List<Cabinet> getAll () {
        return cabinetRepository.findAll();
    }

    public Cabinet create (Cabinet cabinet) {
        return cabinetRepository.save(cabinet);
    }
}
