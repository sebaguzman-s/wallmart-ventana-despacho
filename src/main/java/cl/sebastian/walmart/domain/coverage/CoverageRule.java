package cl.sebastian.walmart.domain.coverage;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "coverage_rules")
public class CoverageRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "start_postal_code", nullable = false)
    private int startPostalCode;

    @Column(name = "end_postal_code", nullable = false)
    private int endPostalCode;

    @Column(name = "zone_id", length = 50, nullable = false)
    private String zoneId;

    protected CoverageRule() {
    }

    public Long getId() {
        return id;
    }

    public int getStartPostalCode() {
        return startPostalCode;
    }

    public int getEndPostalCode() {
        return endPostalCode;
    }

    public String getZoneId() {
        return zoneId;
    }
}
