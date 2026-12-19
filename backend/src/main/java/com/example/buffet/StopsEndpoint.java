package com.example.buffet;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class StopsEndpoint {

    @GetMapping("/api/v1/stops")
    public List<Object> getStops(){
        return List.of("OK");
    }
    @GetMapping("/api/v1/stops/{id}")
    public List<Object> getStopsToId() {
        return List.of("OK");
    }
    @PutMapping("/api/v1/stops/{id}")
    public Object putStops(){
        return "OK";
    }
    @DeleteMapping("/api/v1/stops/{id}")
    public Object deleteStops(){
        return "No Content";
    }

}
