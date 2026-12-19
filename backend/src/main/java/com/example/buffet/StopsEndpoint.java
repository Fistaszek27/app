package com.example.buffet;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class StopsEndpoint {
    public record StopDto(
            String id,
            String name,
            String image_url,
            boolean wheelchair_accessible,
            boolean has_shelter,
            boolean has_ticket_machine
    ) {}

    @GetMapping("/api/v1/stops")
    public List<Object> getStops(){
        return List.of(new StopDto(
                "1",
                "przystanek_1",
                "https://example.com",
                true,
                true,
                false
        ));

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
