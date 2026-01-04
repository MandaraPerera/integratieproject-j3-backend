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

import java.util.List;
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
    public ResponseEntity<FriendshipDto> sendRequest(
            @RequestBody @Valid SendFriendRequestRequest request, Authentication authentication
    ) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID senderId = UUID.fromString(jwt.getSubject());

        Friendship created = friendshipService.sendRequest(new PlayerId(senderId), request.username());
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
    public ResponseEntity<Void> deleteFriendship(@PathVariable UUID friendshipId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        friendshipService.deleteFriendship(new FriendshipId(friendshipId), new PlayerId(playerId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/received")
    public ResponseEntity<List<FriendshipDto>> getReceivedRequests(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        List<Friendship> friendships = friendshipService.getReceivedRequests(new PlayerId(playerId));
        return ResponseEntity.ok(friendships.stream().map(FriendshipDto::from).toList());
    }

    @GetMapping("/sent")
    public ResponseEntity<List<FriendshipDto>> getSentRequests(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        List<Friendship> friendships = friendshipService.getSentRequests(new PlayerId(playerId));
        return ResponseEntity.ok(friendships.stream().map(FriendshipDto::from).toList());
    }

    @GetMapping("/friends")
    public ResponseEntity<List<FriendshipDto>> getFriends(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        List<Friendship> friendships = friendshipService.getFriends(new PlayerId(playerId));
        return ResponseEntity.ok(friendships.stream().map(FriendshipDto::from).toList());
    }
}
