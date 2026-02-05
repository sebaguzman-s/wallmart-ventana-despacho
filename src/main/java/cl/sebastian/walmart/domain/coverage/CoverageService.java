package cl.sebastian.walmart.domain.coverage;

import org.springframework.stereotype.Service;

@Service
public class CoverageService {

    private final CoverageRuleRepository repository;

    public CoverageService(CoverageRuleRepository repository) {
        this.repository = repository;
    }

    public String resolveZoneId(int postalCode) {
        return repository.findRuleForPostalCode(postalCode)
                .map(CoverageRule::getZoneId)
                .orElseThrow(() -> new IllegalArgumentException("No coverage for postalCode=" + postalCode));
    }
}
