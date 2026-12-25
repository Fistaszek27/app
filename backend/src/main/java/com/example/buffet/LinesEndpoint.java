package com.example.buffet;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@CrossOrigin(origins = "*")
@RestController
public class LinesEndpoint {

    private final LineRepository lineRepository;
    private static final Pattern HEX_COLOR_PATTERN = Pattern.compile("^#[0-9A-Fa-f]{6}$");
    private static final String EXPECTED_AUTH = "Bearer Kyqc49jIM+5+D0Sed8ZQ671gxkd7W/bBTWjDtZ0Zrgk=";

    public LinesEndpoint(LineRepository lineRepository) {
        this.lineRepository = lineRepository;
    }

    public record LineDto(
            Integer id,
            String number,
            String name,
            String type,
            String color
    ) {}

    public record RouteStopDto(
            Integer id,
            String name,
            Integer order
    ) {}

    public record RouteDto(
            Integer id,
            String direction,
            List<RouteStopDto> stops
    ) {}

    public record LineDetailDto(
            Integer id,
            String number,
            String name,
            String type,
            String color,
            List<RouteDto> routes
    ) {}

    public record LineInput(
            String number,
            String name,
            String type,
            String color
    ) {}

    public record ErrorResponse(String error) {}

    private LineDto toDto(Line l) {
        return new LineDto(l.getId(), l.getNumber(), l.getName(), l.getType(), l.getColor());
    }

    private LineDetailDto toDetailDto(Line l) {
        List<RouteDto> routes = l.getJourneys().stream().map(j -> {
            List<RouteStopDto> stops = j.getStops().stream()
                    .map(js -> new RouteStopDto(
                            js.getStop().getId(),
                            js.getStop().getName(),
                            js.getStopOrder()
                    ))
                    .toList();
            return new RouteDto(j.getId(), j.getDirection().name(), stops);
        }).toList();

        return new LineDetailDto(l.getId(), l.getNumber(), l.getName(), l.getType(), l.getColor(), routes);
    }

    private boolean isAuthorized(String authHeader) {
        return EXPECTED_AUTH.equals(authHeader);
    }

    private Integer parseValidId(String rawId) {
        try {
            int id = Integer.parseInt(rawId);
            return id >= 1 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean isValid(LineInput input) {
        if (input == null) return false;
        if (input.number() == null || input.number().isBlank() || input.number().length() > 20) return false;
        if (input.name() == null || input.name().isBlank() || input.name().length() > 255) return false;
        if (input.type() == null || input.type().isBlank() || input.type().length() > 50) return false;
        if (input.color() == null || !HEX_COLOR_PATTERN.matcher(input.color()).matches()) return false;
        return true;
    }

    @GetMapping("/api/v1/lines")
    public List<LineDto> getLines() {
        return lineRepository.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/api/v1/lines/{id}")
    public ResponseEntity<?> getLine(@PathVariable String id) {
        Integer parsedId = parseValidId(id);
        if (parsedId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Line not found"));
        }

        Optional<Line> line = lineRepository.findById(parsedId);
        if (line.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Line not found"));
        }
        return ResponseEntity.ok(toDetailDto(line.get()));
    }

    @PostMapping("/api/v1/lines")
    public ResponseEntity<?> createLine(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody LineInput input) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Unauthorized"));
        }
        if (!isValid(input)) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Invalid request data"));
        }

        Line entity = new Line();
        entity.setNumber(input.number());
        entity.setName(input.name());
        entity.setType(input.type());
        entity.setColor(input.color());

        Line saved = lineRepository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
    }

    @PutMapping("/api/v1/lines/{id}")
    public ResponseEntity<?> updateLine(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @RequestBody LineInput input) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Unauthorized"));
        }

        Integer parsedId = parseValidId(id);
        if (parsedId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Line not found"));
        }

        Optional<Line> existingOpt = lineRepository.findById(parsedId);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Line not found"));
        }

        if (!isValid(input)) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Invalid request data"));
        }

        Line entity = existingOpt.get();
        entity.setNumber(input.number());
        entity.setName(input.name());
        entity.setType(input.type());
        entity.setColor(input.color());

        Line updated = lineRepository.save(entity);
        return ResponseEntity.ok(toDto(updated));
    }

    @DeleteMapping("/api/v1/lines/{id}")
    public ResponseEntity<?> deleteLine(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Unauthorized"));
        }

        Integer parsedId = parseValidId(id);
        if (parsedId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Line not found"));
        }

        if (!lineRepository.existsById(parsedId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Line not found"));
        }

        lineRepository.deleteById(parsedId);
        return ResponseEntity.noContent().build();
    }
}
