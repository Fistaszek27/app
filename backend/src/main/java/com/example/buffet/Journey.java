package com.example.buffet;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "journeys")
public class Journey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "line_id", nullable = false)
    private Line line;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Direction direction;

    @OneToMany(mappedBy = "journey", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stopOrder ASC")
    private List<JourneyStop> stops = new ArrayList<>();

    public Journey() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Line getLine() { return line; }
    public void setLine(Line line) { this.line = line; }

    @JsonProperty("line_id")
    public Integer getLineId() {
        return line != null ? line.getId() : null;
    }

    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }

    public List<JourneyStop> getStops() { return stops; }
    public void setStops(List<JourneyStop> stops) { this.stops = stops; }
}
