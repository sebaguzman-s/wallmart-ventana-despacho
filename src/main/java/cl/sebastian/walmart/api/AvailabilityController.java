package cl.sebastian.walmart.api;

import cl.sebastian.walmart.domain.coverage.CoverageService;
import cl.sebastian.walmart.domain.window.DeliveryWindow;
import cl.sebastian.walmart.domain.window.DeliveryWindowRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/availability")
public class AvailabilityController {

    private final CoverageService coverageService;
    private final DeliveryWindowRepository windowRepository;

    public AvailabilityController(CoverageService coverageService, DeliveryWindowRepository windowRepository) {
        this.coverageService = coverageService;
        this.windowRepository = windowRepository;
    }

    @GetMapping("/dates")
    public List<LocalDate> availableDates(@RequestParam("postalCode") int postalCode) {
        String zoneId = coverageService.resolveZoneId(postalCode);

        LocalDate today = LocalDate.now();

        return windowRepository.findAll().stream()
                .filter(w -> !w.getDate().isBefore(today))
                .filter(w -> w.getCapacityTotal() > 0)
                .filter(w -> w.getCapacityByZone().getOrDefault(zoneId, 0) > 0)
                .map(DeliveryWindow::getDate)
                .distinct()
                .sorted(Comparator.naturalOrder())
                .toList();
    }
}
