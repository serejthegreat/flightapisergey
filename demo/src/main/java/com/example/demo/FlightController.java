
package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/flights")
public class FlightController {

    // Имитация базы данных
    private static final List<Flight> flights = new ArrayList<>();

    // Генератор идентификаторов
    private static final AtomicLong idCounter = new AtomicLong(3);

    // Начальное заполнение списка рейсов
    static {
        flights.add(new Flight(
                1L,
                "Odesa",
                "Kyiv",
                LocalDateTime.parse("2026-12-10T08:00:00"),
                LocalDateTime.parse("2026-12-10T09:15:00"),
                new BigDecimal("2500.00"),
                "PS101",
                LocalDateTime.now()
        ));

        flights.add(new Flight(
                2L,
                "Kyiv",
                "Lviv",
                LocalDateTime.parse("2026-12-11T12:00:00"),
                LocalDateTime.parse("2026-12-11T13:10:00"),
                new BigDecimal("1800.00"),
                "PS202",
                LocalDateTime.now()
        ));
    }

    // GET: получение всех рейсов
    @GetMapping
    public ResponseEntity<List<Flight>> getAllFlights() {
        return ResponseEntity.ok(flights);
    }

    // GET: получение рейса по ID
    @GetMapping("/{id}")
    public ResponseEntity<Flight> getFlightById(
            @PathVariable Long id) {

        return flights.stream()
                .filter(flight -> flight.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST: создание нового рейса
    @PostMapping
    public ResponseEntity<Flight> createFlight(
            @RequestBody Flight flight) {

        flight.setId(idCounter.getAndIncrement());
        flight.setCreationDate(LocalDateTime.now());

        flights.add(flight);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(flight);
    }

    // DELETE: удаление рейса по ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlight(
            @PathVariable Long id) {

        boolean removed = flights.removeIf(
                flight -> flight.getId().equals(id)
        );

        if (removed) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
