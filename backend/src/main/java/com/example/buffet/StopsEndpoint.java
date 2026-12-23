package com.example.buffet;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
public class StopsEndpoint {

    private final StopRepository stopRepository;

    public StopsEndpoint(StopRepository stopRepository) {
        this.stopRepository = stopRepository;
    }

    public record Stops(
            Integer id,
            String name,
            String image_url,
            boolean wheelchair_accessible,
            boolean has_shelter,
            boolean has_ticket_machine
    ) {}

    public record StopInput(
            String name,
            String image_url,
            Boolean wheelchair_accessible,
            Boolean has_shelter,
            Boolean has_ticket_machine
    ) {}

    public record ErrorResponse(String error, String message) {}

    private Stops toDto(Stop s) {
        return new Stops(
                s.getId(),
                s.getName(),
                s.getImageUrl(),
                s.isWheelchairAccessible(),
                s.isHasShelter(),
                s.isHasTicketMachine()
        );
    }

    private boolean isValid(StopInput input) {
        if (input == null) return false;

        if (input.wheelchair_accessible() == null || input.has_shelter() == null || input.has_ticket_machine() == null) {
            return false;
        }
        if (input.name() == null || input.name().isBlank() || input.name().length() > 255) {
            return false;
        }
        if (input.image_url() != null) {
            if (input.image_url().length() > 255) return false;
            try {
                java.net.URI uri = new java.net.URI(input.image_url());
                String scheme = uri.getScheme();
                if (scheme == null || (!scheme.equals("http") && !scheme.equals("https")) || uri.getHost() == null) {
                    return false;
                }
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }

    private Integer parseValidId(String rawId) {
        try {
            int id = Integer.parseInt(rawId);
            return id >= 1 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static final String EXPECTED_AUTH = "Bearer Kyqc49jIM+5+D0Sed8ZQ671gxkd7W/bBTWjDtZ0Zrgk=";

    private boolean isAuthorized(String authHeader) {
        return EXPECTED_AUTH.equals(authHeader);
    }

    @GetMapping("/api/v1/stops")
    public List<Stops> getStops() {
        return stopRepository.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/api/v1/stops/{id}")
    public ResponseEntity<?> getStopsToId(@PathVariable String id) {
        Integer parsedId = parseValidId(id);
        if (parsedId == null) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Bad Request", "Invalid stop ID"));
        }

        Optional<Stop> stop = stopRepository.findById(parsedId);
        if (stop.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Not Found", "Stop not found"));
        }
        return ResponseEntity.ok(toDto(stop.get()));
    }

    @PostMapping("/api/v1/stops")
    public ResponseEntity<?> createStops(@RequestHeader(value = "Authorization", required = false) String authHeader, @RequestBody StopInput input) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Unauthorized", "Invalid or missing API key"));
        }
        if (!isValid(input)) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Bad Request", "Invalid stop data"));
        }

        Stop entity = new Stop();
        entity.setName(input.name());
        entity.setImageUrl(input.image_url());
        entity.setWheelchairAccessible(input.wheelchair_accessible());
        entity.setHasShelter(input.has_shelter());
        entity.setHasTicketMachine(input.has_ticket_machine());

        Stop saved = stopRepository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
    }

    @PutMapping("/api/v1/stops/{id}")
    public ResponseEntity<?> putStops(@RequestHeader(value = "Authorization", required = false) String authHeader, @PathVariable String id, @RequestBody StopInput input) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Unauthorized", "Invalid or missing API key"));
        }

        Integer parsedId = parseValidId(id);
        if (parsedId == null) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Bad Request", "Invalid stop ID"));
        }

        Optional<Stop> existingOpt = stopRepository.findById(parsedId);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Not Found", "Stop not found"));
        }

        if (!isValid(input)) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Bad Request", "Invalid stop data"));
        }

        Stop entity = existingOpt.get();
        entity.setName(input.name());
        entity.setImageUrl(input.image_url());
        entity.setWheelchairAccessible(input.wheelchair_accessible());
        entity.setHasShelter(input.has_shelter());
        entity.setHasTicketMachine(input.has_ticket_machine());

        Stop updated = stopRepository.save(entity);
        return ResponseEntity.ok(toDto(updated));
    }

    @DeleteMapping("/api/v1/stops/{id}")
    public ResponseEntity<?> deleteStops(@RequestHeader(value = "Authorization", required = false) String authHeader, @PathVariable String id) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Unauthorized", "Invalid or missing API key"));
        }

        Integer parsedId = parseValidId(id);
        if (parsedId == null) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Bad Request", "Invalid stop ID"));
        }

        if (!stopRepository.existsById(parsedId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Not Found", "Stop not found"));
        }

        stopRepository.deleteById(parsedId);
        return ResponseEntity.noContent().build();
    }
}
