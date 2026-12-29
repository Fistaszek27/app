package com.example.buffet;

import com.example.buffet.StopRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;


@CrossOrigin(origins = "*")
@RestController
public class StopsEndpoint {

    private final StopRepository stopRepository;

    public StopsEndpoint(StopRepository stopRepository) {
        this.stopRepository = stopRepository;
    }

    public record LineSummary(
            Integer id,
            String number,
            String color
    ) {}


    public record Stops(
            Integer id,
            String name,
            String image_url,
            boolean wheelchair_accessible,
            boolean has_shelter,
            boolean has_ticket_machine,
            List<LineSummary> lines
    ) {}

    public record StopInput(
            String name,
            String image_url,
            Boolean wheelchair_accessible,
            Boolean has_shelter,
            Boolean has_ticket_machine
    ) {}

    public record ErrorResponse(String error, String message) {}

    private Stops toDto(Stop s, List<LineSummary> lines) {
        return new Stops(
                s.getId(),
                s.getName(),
                s.getImageUrl(),
                s.isWheelchairAccessible(),
                s.isHasShelter(),
                s.isHasTicketMachine(),
                lines != null ? lines : List.of()
        );
    }


    private Map<Integer, List<LineSummary>> getLinesByStopId() {
        Map<Integer, List<LineSummary>> map = new HashMap<>();
        for (Object[] row : stopRepository.findAllStopLines()) {
            Integer stopId = (Integer) row[0];
            Line line = (Line) row[1];
            map.computeIfAbsent(stopId, k -> new ArrayList<>())
                    .add(new LineSummary(line.getId(), line.getNumber(), line.getColor()));
        }
        return map;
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
        Map<Integer, List<LineSummary>> linesByStop = getLinesByStopId();
        return stopRepository.findAll().stream()
                .map(stop -> toDto(stop, linesByStop.get(stop.getId())))
                .toList();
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

        List<LineSummary> lines = getLinesByStopId().get(parsedId);
        return ResponseEntity.ok(toDto(stop.get(), lines));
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
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved, List.of()));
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
        List<LineSummary> lines = getLinesByStopId().get(parsedId);
        return ResponseEntity.ok(toDto(updated, lines));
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
