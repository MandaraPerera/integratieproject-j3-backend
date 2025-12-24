package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.api.dto.FriendshipDto;
import be.kdg.ip.platform_service_backend.user.api.request.SendFriendRequestRequest;
import be.kdg.ip.platform_service_backend.user.application.FriendshipService;
import be.kdg.ip.platform_service_backend.user.domain.friendship.Friendship;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.UUID;

@RestController
@RequestMapping("/api/friendships")
public class FriendshipController {

    private final FriendshipService friendshipService;

    public FriendshipController(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @GetMapping("/{friendshipId}")
    public ResponseEntity<FriendshipDto> getFriendship(@PathVariable UUID friendshipId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        Friendship friendship = friendshipService.findById(new FriendshipId(friendshipId), new PlayerId(playerId));
        return ResponseEntity.ok(FriendshipDto.from(friendship));
    }

    @PostMapping
    public ResponseEntity<FriendshipDto> sendRequest(@RequestBody @Valid SendFriendRequestRequest request, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID senderId = UUID.fromString(jwt.getSubject());
        UUID receiverId = request.targetPlayerId();

        Friendship created = friendshipService.sendRequest(new PlayerId(senderId), new PlayerId(receiverId));
        return ResponseEntity.created(ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId().id())
                .toUri()
        ).body(FriendshipDto.from(created));
    }

    @PostMapping("/{friendshipId}/accept")
    public ResponseEntity<FriendshipDto> acceptRequest(@PathVariable UUID friendshipId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        Friendship friendship = friendshipService.acceptRequest(new FriendshipId(friendshipId), new PlayerId(playerId));
        return ResponseEntity.ok(FriendshipDto.from(friendship));
    }

    @DeleteMapping("/{friendshipId}")
    public ResponseEntity<Void> declineRequest(@PathVariable UUID friendshipId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        friendshipService.declineRequest(new FriendshipId(friendshipId), new PlayerId(playerId));
        return ResponseEntity.noContent().build();
    }
}
