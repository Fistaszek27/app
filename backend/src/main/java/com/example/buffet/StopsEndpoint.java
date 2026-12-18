package com.example.buffet;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StopsEndpoint {

    @GetMapping("/api/v1/stops")
    public Object getStops(){
        return "ok";
    }
    @GetMapping("/api/v1/stops/{id}")
    public Object getStopsToId(){
        return "OK";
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
