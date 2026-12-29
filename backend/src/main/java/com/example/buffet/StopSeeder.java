package com.example.buffet;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class StopSeeder implements CommandLineRunner {

    private final StopRepository stopRepository;
    private final LineRepository lineRepository;

    private static final Map<String, String> IMAGE_BY_NAME = Map.ofEntries(
            Map.entry("Turing Terminal", "/picture/turingTerminal.png"),
            Map.entry("Ada Exchange", "/picture/adaExchange.png"),
            Map.entry("Pixel Park", "/picture/pixelPark.png"),
            Map.entry("Byte Square", "/picture/byteSquare.png"),
            Map.entry("Stack Garden", "/picture/stackGarden.png"),
            Map.entry("Hopper Hall", "/picture/hopperHall.png"),
            Map.entry("Compiler Court", "/picture/compilerCourt.png"),
            Map.entry("Kernel Hub", "/picture/kernelHub.png"),
            Map.entry("Syntax Square", "/picture/syntaxSquare.png"),
            Map.entry("Lambda Lane", "/picture/lambdaLane.png"),
            Map.entry("Campus Gate", "/picture/campusGate.png"),
            Map.entry("Edison East", "/picture/edisonEast.png"),
            Map.entry("Notebook Quay", "/picture/notebookQuay.png"),
            Map.entry("Library Loop", "/picture/libraryLoop.png"),
            Map.entry("Quantum Commons", "/picture/quantum Commons.png")
    );


    private static final Map<String, String> COLOR_BY_LINE = Map.of(
            "A", "#00A562",
            "B", "#F8B322",
            "C", "#CF003D",
            "1", "#7A0026",
            "2", "#0072CE",
            "3", "#E35205"
    );

    public StopSeeder(StopRepository stopRepository, LineRepository lineRepository) {
        this.stopRepository = stopRepository;
        this.lineRepository = lineRepository;
    }

    @Override
    public void run(String... args) throws Exception {

        System.out.println("=== DEBUG SEEDER START ===");
        System.out.println("Liczba linii przed: " + lineRepository.count());

        if (lineRepository.count() > 0) {
            System.out.println("=== DEBUG: Linie juz sa, wychodze! ===");
            return;
        }
        stopRepository.deleteAll();


            Map<String, Line> linesByNumber = new LinkedHashMap<>();

        ClassPathResource resource = new ClassPathResource("stops.csv");
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            String line = reader.readLine(); // pomijamy nagłówek
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] cols = line.split(",", -1);
                String name = cols[1].trim();
                String rawLines = cols[2].trim();

                Stop stop = new Stop();
                stop.setName(name);
                stop.setLines(rawLines);
                stop.setTransfer(Boolean.parseBoolean(cols[3].trim()));
                stop.setTransferLines(cols[4].trim());
                stop.setX(cols[5].isBlank() ? null : Double.parseDouble(cols[5].trim()));
                stop.setY(cols[6].isBlank() ? null : Double.parseDouble(cols[6].trim()));
                stop.setWheelchairAccessible(Boolean.parseBoolean(cols[7].trim()));
                stop.setHasShelter(Boolean.parseBoolean(cols[8].trim()));
                stop.setHasBench(Boolean.parseBoolean(cols[9].trim()));
                stop.setHasTicketMachine(Boolean.parseBoolean(cols[10].trim()));
                stop.setHasDisplay(Boolean.parseBoolean(cols[11].trim()));

                String csvImage = cols.length > 12 ? cols[12].trim() : "";
                stop.setImageUrl(!csvImage.isEmpty() ? csvImage : IMAGE_BY_NAME.get(name));

                Stop savedStop = stopRepository.save(stop);

                // Tworzenie powiązań linii z przystankiem na podstawie kolumny lines
                if (!rawLines.isEmpty()) {
                    for (String lineNum : rawLines.split("[;|/]")) {
                        String cleanNum = lineNum.trim();
                        if (cleanNum.isEmpty()) continue;

                        Line transportLine = linesByNumber.computeIfAbsent(cleanNum, num -> {
                            Line newLine = new Line();
                            newLine.setNumber(num);
                            newLine.setName("Line " + num);
                            newLine.setType(num.matches("[A-Z]+") ? "metro" : "tram");
                            newLine.setColor(COLOR_BY_LINE.getOrDefault(num, "#0072CE"));

                            Journey journey = new Journey();
                            journey.setLine(newLine);
                            journey.setDirection(Direction.values()[0]);
                            newLine.getJourneys().add(journey);

                            return newLine;
                        });

                        Journey journey = transportLine.getJourneys().get(0);
                        JourneyStop js = new JourneyStop();
                        js.setJourney(journey);
                        js.setStop(savedStop);
                        js.setStopOrder(journey.getStops().size() + 1);
                        journey.getStops().add(js);
                    }
                }
            }
        }

        if (lineRepository.count() == 0 && !linesByNumber.isEmpty()) {
            lineRepository.saveAll(linesByNumber.values());
        }
    }
}
