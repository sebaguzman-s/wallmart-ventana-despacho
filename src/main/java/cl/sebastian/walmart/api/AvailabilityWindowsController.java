package cl.sebastian.walmart.api;

import cl.sebastian.walmart.domain.coverage.CoverageService;
import cl.sebastian.walmart.domain.window.DeliveryWindow;
import cl.sebastian.walmart.domain.window.DeliveryWindowRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/availability")
public class AvailabilityWindowsController {

    private final CoverageService coverageService;
    private final DeliveryWindowRepository windowRepository;

    public AvailabilityWindowsController(CoverageService coverageService, DeliveryWindowRepository windowRepository) {
        this.coverageService = coverageService;
        this.windowRepository = windowRepository;
    }

    @GetMapping("/windows")
    public List<DeliveryWindow> availableWindows(
            @RequestParam("postalCode") int postalCode,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        String zoneId = coverageService.resolveZoneId(postalCode);

        return windowRepository.findByDate(date).stream()
                .filter(w -> w.getCapacityTotal() > 0)
                .filter(w -> w.getCapacityByZone().getOrDefault(zoneId, 0) > 0)
                .sorted(Comparator.comparing(DeliveryWindow::getStart))
                .toList();
    }
}
