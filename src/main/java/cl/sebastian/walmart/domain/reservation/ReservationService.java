package cl.sebastian.walmart.domain.reservation;

import cl.sebastian.walmart.domain.coverage.CoverageService;
import cl.sebastian.walmart.domain.window.DeliveryWindow;
import cl.sebastian.walmart.domain.window.DeliveryWindowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class ReservationService {

    private final CoverageService coverageService;
    private final DeliveryWindowRepository windowRepository;
    private final ReservationRepository reservationRepository;

    public ReservationService(CoverageService coverageService,
                              DeliveryWindowRepository windowRepository,
                              ReservationRepository reservationRepository) {
        this.coverageService = coverageService;
        this.windowRepository = windowRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Reservation createReservation(String windowId, int postalCode, String addressLine) {
        String zoneId = coverageService.resolveZoneId(postalCode);

        DeliveryWindow window = windowRepository.findByIdForUpdate(windowId)
                .orElseThrow(() -> new IllegalArgumentException("WINDOW_NOT_FOUND"));

        window.reserveOneForZone(zoneId);

        windowRepository.save(window);

        Reservation reservation = new Reservation(
                UUID.randomUUID().toString(),
                window.getId(),
                zoneId,
                postalCode,
                addressLine,
                Instant.now()
        );

        return reservationRepository.save(reservation);
    }
}
