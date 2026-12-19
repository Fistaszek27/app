package com.example.buffet;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
public class StopsEndpoint {
    public record Stops(
            int id,
            String name,
            String image_url,
            boolean wheelchair_accessible,
            boolean has_shelter,
            boolean has_ticket_machine
    ) {}
    private final Map<Integer, Stops> stops = new ConcurrentHashMap<>();
    private final AtomicInteger atomicInteger = new AtomicInteger(1);
    public StopsEndpoint(){
        stops.put(atomicInteger.getAndIncrement() , new Stops(1 , "przystanek" , null , true, false, false));
    }
    @GetMapping("/api/v1/stops")
    public List<Stops> getStops(){
        return new ArrayList<>(stops.values());

    }
    @GetMapping("/api/v1/stops/{id}")
    public ResponseEntity<Stops> getStopsToId(@PathVariable int id) {
        Stops stops1 = stops.get(id);
        if(stops1 == null){
            return ResponseEntity.notFound().build();
        }
        return  ResponseEntity.ok(stops1);
    }

    @PostMapping("/api/v1/stops")
    public ResponseEntity<Stops> createStops(@RequestBody Stops input){
        if(input.name() == null || input.name().isBlank() || input.name().length() > 255){
            return ResponseEntity.badRequest().build();
        }
        if(input.image_url != null && input.image_url().length() > 255){
            return ResponseEntity.badRequest().build();
        }
        int id = atomicInteger.getAndIncrement();
        Stops created  = new Stops(
                id,
                input.name(),
                input.image_url(),
                input.wheelchair_accessible(),
                input.has_shelter(),
                input.has_ticket_machine()
        );

        stops.put(id , created);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);


    }

    @PutMapping("/api/v1/stops/{id}")
    public ResponseEntity<Stops> putStops(@PathVariable int id , @RequestBody Stops input){
        if (!stops.containsKey(id)){
            return  ResponseEntity.notFound().build();
        }
        if(input.name() == null || input.name().isBlank() || input.name().length() > 255){
            return ResponseEntity.badRequest().build();
        }
        if(input.image_url != null && input.image_url().length() > 255){
            return ResponseEntity.badRequest().build();
        }
        
        Stops update  = new Stops(
                id,
                input.name(),
                input.image_url(),
                input.wheelchair_accessible(),
                input.has_shelter(),
                input.has_ticket_machine()
        );

        stops.put(id , update);
        return ResponseEntity.ok(update);


    }
    @DeleteMapping("/api/v1/stops/{id}")
    public ResponseEntity<Void> deleteStops(@PathVariable int id){
        if(stops.remove(id) == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

}
