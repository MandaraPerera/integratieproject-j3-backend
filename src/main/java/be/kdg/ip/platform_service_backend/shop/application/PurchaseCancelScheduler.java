package be.kdg.ip.platform_service_backend.shop.application;

import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class PurchaseCancelScheduler {

    private final TaskScheduler taskScheduler;
    private final PurchaseAutoCancelService purchaseAutoCancelService;

    @Value("${purchase.timeout.minutes}")
    private long timeoutMinutes;

    public PurchaseCancelScheduler(TaskScheduler taskScheduler, PurchaseAutoCancelService purchaseAutoCancelService) {
        this.taskScheduler = taskScheduler;
        this.purchaseAutoCancelService = purchaseAutoCancelService;
    }

    public void scheduleAutoCancel(Purchase purchase) {
        Instant runAt = purchase.getPlacedAt().plusSeconds(timeoutMinutes * 60);
        taskScheduler.schedule(() -> purchaseAutoCancelService.autoCancel(purchase.getId()), runAt);
    }
}
