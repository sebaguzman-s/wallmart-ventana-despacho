package cl.sebastian.walmart.domain.reservation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "window_id", length = 80, nullable = false)
    private String windowId;

    @Column(name = "zone_id", length = 50, nullable = false)
    private String zoneId;

    @Column(name = "postal_code", nullable = false)
    private int postalCode;

    @Column(name = "address_line", length = 200)
    private String addressLine;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    // Constructor vacío requerido por JPA
    protected Reservation() {
    }

    public Reservation(String id,
                       String windowId,
                       String zoneId,
                       int postalCode,
                       String addressLine,
                       Instant createdAt) {
        this.id = id;
        this.windowId = windowId;
        this.zoneId = zoneId;
        this.postalCode = postalCode;
        this.addressLine = addressLine;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getWindowId() {
        return windowId;
    }

    public String getZoneId() {
        return zoneId;
    }

    public int getPostalCode() {
        return postalCode;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
