package be.kdg.ip.platform_service_backend.shop.api;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shop.api.dto.PurchaseDto;
import be.kdg.ip.platform_service_backend.shop.api.request.PlacePurchaseRequest;
import be.kdg.ip.platform_service_backend.shop.application.PurchaseService;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.UUID;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @GetMapping("/{purchaseId}")
    public ResponseEntity<PurchaseDto> getPurchase(@PathVariable UUID purchaseId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Purchase purchase = purchaseService.findById(new PurchaseId(purchaseId), new PlayerId(playerId));
        return ResponseEntity.ok(PurchaseDto.from(purchase));
    }

    @PostMapping
    public ResponseEntity<PurchaseDto> placePurchase(
            @RequestBody @Valid PlacePurchaseRequest request, Authentication authentication
    ) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Purchase created = purchaseService.place(new GameId(request.gameId()), new PlayerId(playerId));
        return ResponseEntity.created(ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .replacePath("/api/purchases/{id}")
                .buildAndExpand(created.getId().id())
                .toUri()
        ).body(PurchaseDto.from(created));
    }

    @PatchMapping("/{purchaseId}/complete")
    public ResponseEntity<PurchaseDto> completePurchase(@PathVariable UUID purchaseId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Purchase purchase = purchaseService.complete(new PurchaseId(purchaseId), new PlayerId(playerId));
        return ResponseEntity.ok(PurchaseDto.from(purchase));
    }

    @PatchMapping("/{purchaseId}/cancel")
    public ResponseEntity<PurchaseDto> cancelPurchase(@PathVariable UUID purchaseId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Purchase purchase = purchaseService.cancel(new PurchaseId(purchaseId), new PlayerId(playerId));
        return ResponseEntity.ok(PurchaseDto.from(purchase));
    }
}
