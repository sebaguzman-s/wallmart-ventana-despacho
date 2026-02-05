package cl.sebastian.walmart.domain.reservation;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Body ejemplo:
     * {
     *   "windowId": "w-20260204-1",
     *   "postalCode": 10000,
     *   "addressLine": "Av. Siempre Viva 123"
     * }
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation create(@RequestBody CreateReservationRequest request) {
        return reservationService.createReservation(
                request.windowId(),
                request.postalCode(),
                request.addressLine()
        );
    }

    public record CreateReservationRequest(String windowId, int postalCode, String addressLine) { }
}
