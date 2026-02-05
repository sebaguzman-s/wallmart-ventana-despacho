package cl.sebastian.walmart.domain.coverage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CoverageRuleRepository extends JpaRepository<CoverageRule, Long> {

    @Query("""
        select c
        from CoverageRule c
        where :postalCode between c.startPostalCode and c.endPostalCode
        """)
    Optional<CoverageRule> findRuleForPostalCode(@Param("postalCode") int postalCode);
}
