package com.example.buffet;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StopsEndpoint {

    @GetMapping("/api/v1/stops")
    public String getStops(){
        return "OK";
    }
    @GetMapping("/api/v1/stops/{id}")
    public String getStopsToId(){
        return "OK";
    }
    @PutMapping("/api/v1/stops/{id}")
    public String putStops(){
        return "OK";
    }
    @DeleteMapping("/api/v1/stops/{id}")
    public String deleteStops(){
        return "No Content";
    }

}
