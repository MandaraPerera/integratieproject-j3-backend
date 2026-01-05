package be.kdg.ip.platform_service_backend.shop.application;

import be.kdg.ip.platform_service_backend.game.GameContext;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.dto.PurchaseGameDto;
import be.kdg.ip.platform_service_backend.shared.dto.PurchasePlayerDto;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseRepository;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.GameAlreadyOwnedByPlayerException;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.PurchaseAlreadyCanceledException;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.PurchaseAlreadyCompletedException;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.PurchaseNotOwnedByPlayerException;
import be.kdg.ip.platform_service_backend.shop.infrastructure.messaging.analytics.event.PurchaseMadeEvent;
import be.kdg.ip.platform_service_backend.shop.infrastructure.messaging.analytics.publisher.PurchaseMadePublisher;
import be.kdg.ip.platform_service_backend.user.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final PurchaseCancelScheduler purchaseCancelScheduler;
    private final GameContext gameContext;
    private final UserContext userContext;
    private final PurchaseMadePublisher purchaseMadePublisher;

    public PurchaseService(
            PurchaseRepository purchaseRepository,
            PurchaseCancelScheduler purchaseCancelScheduler,
            GameContext gameContext, UserContext userContext,
            PurchaseMadePublisher purchaseMadePublisher
    ) {
        this.purchaseRepository = purchaseRepository;
        this.purchaseCancelScheduler = purchaseCancelScheduler;
        this.gameContext = gameContext;
        this.userContext = userContext;
        this.purchaseMadePublisher = purchaseMadePublisher;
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
        purchaseCancelScheduler.scheduleAutoCancel(purchase);
        purchaseRepository.save(purchase);
        return purchase;
    }

    public Purchase complete(PurchaseId purchaseId, PlayerId playerId) {
        Purchase purchase = purchaseRepository.findById(purchaseId).orElseThrow(purchaseId::notFound);
        if (purchase.isNotOwnedPlayer(playerId)) throw new PurchaseNotOwnedByPlayerException();
        if (purchase.isCompleted()) throw new PurchaseAlreadyCompletedException();
        if (purchase.isCanceled()) throw new PurchaseAlreadyCanceledException();
        userContext.addGameToPlayer(playerId, purchase.getGameId());
        purchase.complete();
        PurchasePlayerDto player = userContext.getCountryAndBirthdate(playerId);
        PurchaseGameDto game = gameContext.getNameAndCategory(purchase.getGameId());
        purchaseMadePublisher.publishPurchaseMadeEvent(PurchaseMadeEvent.from(purchase, player, game));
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
