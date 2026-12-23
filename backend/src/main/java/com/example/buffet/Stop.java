package com.example.buffet;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "stops")
public class Stop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(name = "lines_list")
    private String lines;

    @Column(name = "is_transfer")
    private boolean isTransfer;

    @Column(name = "transfer_lines")
    private String transferLines;

    private Double x;
    private Double y;

    @JsonProperty("wheelchair_accessible")
    @Column(name = "wheelchair_accessible", nullable = false)
    private boolean wheelchairAccessible;

    @JsonProperty("has_shelter")
    @Column(name = "has_shelter", nullable = false)
    private boolean hasShelter;

    @JsonProperty("has_bench")
    @Column(name = "has_bench", nullable = false)
    private boolean hasBench;

    @JsonProperty("has_ticket_machine")
    @Column(name = "has_ticket_machine", nullable = false)
    private boolean hasTicketMachine;

    @JsonProperty("has_display")
    @Column(name = "has_display", nullable = false)
    private boolean hasDisplay;

    @JsonProperty("image_url")
    @Column(name = "image_url")
    private String imageUrl;

    public Stop() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLines() { return lines; }
    public void setLines(String lines) { this.lines = lines; }

    public boolean isTransfer() { return isTransfer; }
    public void setTransfer(boolean transfer) { isTransfer = transfer; }

    public String getTransferLines() { return transferLines; }
    public void setTransferLines(String transferLines) { this.transferLines = transferLines; }

    public Double getX() { return x; }
    public void setX(Double x) { this.x = x; }

    public Double getY() { return y; }
    public void setY(Double y) { this.y = y; }

    public boolean isWheelchairAccessible() { return wheelchairAccessible; }
    public void setWheelchairAccessible(boolean wheelchairAccessible) { this.wheelchairAccessible = wheelchairAccessible; }

    public boolean isHasShelter() { return hasShelter; }
    public void setHasShelter(boolean hasShelter) { this.hasShelter = hasShelter; }

    public boolean isHasBench() { return hasBench; }
    public void setHasBench(boolean hasBench) { this.hasBench = hasBench; }

    public boolean isHasTicketMachine() { return hasTicketMachine; }
    public void setHasTicketMachine(boolean hasTicketMachine) { this.hasTicketMachine = hasTicketMachine; }

    public boolean isHasDisplay() { return hasDisplay; }
    public void setHasDisplay(boolean hasDisplay) { this.hasDisplay = hasDisplay; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
