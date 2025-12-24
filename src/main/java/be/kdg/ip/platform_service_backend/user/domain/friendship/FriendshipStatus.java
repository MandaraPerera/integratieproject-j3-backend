package be.kdg.ip.platform_service_backend.user.domain.friendship;

public enum FriendshipStatus {
    PENDING,
    ACCEPTED
    // no rejected status: when friendship is rejected entity will be deleted
}
