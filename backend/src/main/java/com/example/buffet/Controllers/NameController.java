package com.example.buffet.Controllers;

import com.example.buffet.Name;
import com.example.buffet.NameRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NameController {

    private final NameRepository repository;


    public NameController(NameRepository repository) {
        this.repository = repository;
    }


    @GetMapping("/names")
    public Iterable<Name> getAllNames() {
        return repository.findAll();
    }



}