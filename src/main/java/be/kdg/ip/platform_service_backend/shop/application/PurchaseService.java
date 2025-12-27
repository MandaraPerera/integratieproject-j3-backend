package be.kdg.ip.platform_service_backend.shop.application;

import be.kdg.ip.platform_service_backend.game.GameContext;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseRepository;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.GameAlreadyOwnedByPlayerException;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.PurchaseAlreadyCanceledException;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.PurchaseAlreadyCompletedException;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.PurchaseNotOwnedByPlayerException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final GameContext gameContext;

    public PurchaseService(PurchaseRepository purchaseRepository, GameContext gameContext) {
        this.purchaseRepository = purchaseRepository;
        this.gameContext = gameContext;
    }

    public Purchase findById(PurchaseId purchaseId, PlayerId playerId) {
        Purchase purchase = purchaseRepository.findById(purchaseId).orElseThrow(purchaseId::notFound);
        if (purchase.isNotOwnedPlayer(playerId)) throw new PurchaseNotOwnedByPlayerException();
        return purchase;
    }

    public Purchase place(GameId gameId, PlayerId playerId) {
        if (purchaseRepository.isGameOwnedByPlayer(playerId, gameId)) throw new GameAlreadyOwnedByPlayerException();
        Money price = gameContext.getGamePrice(gameId);
        Purchase purchase = Purchase.place(price, gameId, playerId);
        purchaseRepository.save(purchase);
        return purchase;
    }

    public Purchase complete(PurchaseId purchaseId, PlayerId playerId) {
        Purchase purchase = purchaseRepository.findById(purchaseId).orElseThrow(purchaseId::notFound);
        if (purchase.isNotOwnedPlayer(playerId)) throw new PurchaseNotOwnedByPlayerException();
        if (purchase.isCompleted()) throw new PurchaseAlreadyCompletedException();
        if (purchase.isCanceled()) throw new PurchaseAlreadyCanceledException();
        purchase.complete();
        purchaseRepository.save(purchase);
        return purchase;
    }

    public Purchase cancel(PurchaseId purchaseId, PlayerId playerId) {
        Purchase purchase = purchaseRepository.findById(purchaseId).orElseThrow(purchaseId::notFound);
        if (purchase.isNotOwnedPlayer(playerId)) throw new PurchaseNotOwnedByPlayerException();
        if (purchase.isCompleted()) throw new PurchaseAlreadyCompletedException();
        if (purchase.isCanceled()) throw new PurchaseAlreadyCanceledException();
        purchase.cancel();
        purchaseRepository.save(purchase);
        return purchase;
    }
}
