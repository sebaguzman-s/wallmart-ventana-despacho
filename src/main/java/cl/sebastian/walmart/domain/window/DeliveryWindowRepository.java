package cl.sebastian.walmart.domain.window;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DeliveryWindowRepository extends JpaRepository<DeliveryWindow, String> {

    List<DeliveryWindow> findByDate(LocalDate date);

    @Query("""
        select distinct w
        from DeliveryWindow w
        join w.capacityByZone cbz
        where w.date = :date
          and key(cbz) = :zoneId
          and value(cbz) > 0
          and w.capacityTotal > 0
        """)
    List<DeliveryWindow> findAvailableByDateAndZone(
            @Param("date") LocalDate date,
            @Param("zoneId") String zoneId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from DeliveryWindow w where w.id = :id")
    Optional<DeliveryWindow> findByIdForUpdate(@Param("id") String id);
}
