package cl.sebastian.walmart.domain.window;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "delivery_windows")
public class DeliveryWindow {

    @Id
    @Column(name = "id", length = 80, nullable = false)
    private String id;

    @Column(name = "delivery_date", nullable = false)
    private LocalDate date;

    @Column(name = "start_time", nullable = false)
    private LocalTime start;

    @Column(name = "end_time", nullable = false)
    private LocalTime end;

    @Column(name = "capacity_total", nullable = false)
    private int capacityTotal;

    @Column(name = "price", nullable = false)
    private int price;

    /**
     * Cupo por zona (zoneId -> capacity)
     * EAGER para evitar LazyInitializationException al serializar JSON.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "delivery_window_capacity_by_zone",
            joinColumns = @JoinColumn(name = "delivery_window_id")
    )
    @MapKeyColumn(name = "zone_id", length = 50)
    @Column(name = "capacity", nullable = false)
    private Map<String, Integer> capacityByZone = new HashMap<>();

    protected DeliveryWindow() {
    }

    public DeliveryWindow(String id,
                          LocalDate date,
                          LocalTime start,
                          LocalTime end,
                          int capacityTotal,
                          int price,
                          Map<String, Integer> capacityByZone) {
        this.id = id;
        this.date = date;
        this.start = start;
        this.end = end;
        this.capacityTotal = capacityTotal;
        this.price = price;
        this.capacityByZone = new HashMap<>(capacityByZone);
    }

    /**
     * Descuenta 1 cupo total y 1 cupo de la zona indicada.
     * Si no hay cupo, lanza IllegalStateException (lo mapearemos a un HTTP adecuado).
     */
    public void reserveOneForZone(String zoneId) {
        if (capacityTotal <= 0) {
            throw new IllegalStateException("WINDOW_SOLD_OUT");
        }
        Integer zoneCap = capacityByZone.get(zoneId);
        if (zoneCap == null || zoneCap <= 0) {
            throw new IllegalStateException("ZONE_SOLD_OUT");
        }

        capacityTotal -= 1;
        capacityByZone.put(zoneId, zoneCap - 1);
    }

    public String getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStart() {
        return start;
    }

    public LocalTime getEnd() {
        return end;
    }

    public int getCapacityTotal() {
        return capacityTotal;
    }

    public int getPrice() {
        return price;
    }

    public Map<String, Integer> getCapacityByZone() {
        return capacityByZone;
    }
}
