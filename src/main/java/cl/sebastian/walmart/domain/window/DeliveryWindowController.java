package cl.sebastian.walmart.domain.window;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/windows")
public class DeliveryWindowController {

    private final DeliveryWindowRepository repository;

    public DeliveryWindowController(DeliveryWindowRepository repository) {
        this.repository = repository;
    }

    /**
     * Ejemplos:
     * - GET /windows?date=2026-02-04
     * - GET /windows?date=2026-02-04&zoneId=zone-1
     */
    @GetMapping
    public List<DeliveryWindow> list(
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,

            @RequestParam(value = "zoneId", required = false)
            String zoneId
    ) {
        if (zoneId == null || zoneId.isBlank()) {
            return repository.findByDate(date);
        }
        return repository.findAvailableByDateAndZone(date, zoneId);
    }
}
