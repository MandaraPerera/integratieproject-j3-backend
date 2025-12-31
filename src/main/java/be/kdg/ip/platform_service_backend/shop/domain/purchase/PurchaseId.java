package be.kdg.ip.platform_service_backend.shop.domain.purchase;

import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record PurchaseId(UUID id) {
    public PurchaseId {
        Assert.notNull(id, "Id cannot be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Purchase [" + id + "] not found");
    }

    public static PurchaseId create() {
        return new PurchaseId(UUID.randomUUID());
    }
}
