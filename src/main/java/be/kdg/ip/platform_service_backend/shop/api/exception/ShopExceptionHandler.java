package be.kdg.ip.platform_service_backend.shop.api.exception;

import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.PurchaseDomainException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ShopExceptionHandler {

    @ExceptionHandler(PurchaseDomainException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handlePurchaseDomainException(PurchaseDomainException ex) {
        return Map.of(
                "error", ex.getErrorCode(),
                "message", ex.getMessage(),
                "timestamp", Instant.now()
        );
    }
}
