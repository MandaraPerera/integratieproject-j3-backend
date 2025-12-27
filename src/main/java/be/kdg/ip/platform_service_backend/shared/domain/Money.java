package be.kdg.ip.platform_service_backend.shared.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;
import java.util.Currency;

@ValueObject
public record Money(BigDecimal amount, Currency currency) {
    public Money {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be greater than zero");
        if (currency == null) throw new IllegalArgumentException("Currency cannot be null");
    }
}
