package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.application.LibraryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LibraryController.class)
class LibraryControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    LibraryService libraryService;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void isFavourite_returnsTrue() throws Exception {
        UUID gameUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        when(libraryService.isFavouriteForCurrentPlayer(
                argThat(gid -> gid.id().equals(gameUuid)),
                argThat(pid -> pid.id().equals(playerUuid))
        )).thenReturn(true);

        mockMvc.perform(get("/api/libraries/me/favorites/{gameUuid}", gameUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("true"));

        verify(libraryService).isFavouriteForCurrentPlayer(any(GameId.class), any(PlayerId.class));
        verifyNoMoreInteractions(libraryService);
    }

    @Test
    void isFavourite_returnsFalse_whenNotFavourite() throws Exception {
        UUID gameUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        when(libraryService.isFavouriteForCurrentPlayer(any(GameId.class), any(PlayerId.class)))
                .thenReturn(false);

        mockMvc.perform(get("/api/libraries/me/favorites/{gameUuid}", gameUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("false"));
    }

    @Test
    void isFavourite_returns400_whenPathVariableNotUuid() throws Exception {
        mockMvc.perform(get("/api/libraries/me/favorites/{gameUuid}", "not-a-uuid")
                        .with(jwt().jwt(j -> j.subject(UUID.randomUUID().toString()))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(libraryService);
    }

    @Test
    void isFavourite_returns401_whenUnauthenticated() throws Exception {
        UUID gameUuid = UUID.randomUUID();

        mockMvc.perform(get("/api/libraries/me/favorites/{gameUuid}", gameUuid))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(libraryService);
    }

    @Test
    void getFavorites_returnsListOfUuidStrings_forAuthenticatedUser() throws Exception {
        UUID gameUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        when(libraryService.getFavouriteGamesForPlayer(
                argThat(pid -> pid.id().equals(playerUuid))
        )).thenReturn(Set.of(new GameId(gameUuid)));

        mockMvc.perform(get("/api/libraries/me/favorites")
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("[\"" + gameUuid + "\"]"));

        verify(libraryService).getFavouriteGamesForPlayer(any(PlayerId.class));
        verifyNoMoreInteractions(libraryService);
    }

    @Test
    void toggleFavourite_returnsTrue() throws Exception {
        UUID gameUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        when(libraryService.addFavouriteForCurrentPlayer(
                argThat(gid -> gid.id().equals(gameUuid)),
                argThat(pid -> pid.id().equals(playerUuid))
        )).thenReturn(true);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/libraries/me/favorites/{gameUuid}", gameUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("true"));

        verify(libraryService).addFavouriteForCurrentPlayer(any(GameId.class), any(PlayerId.class));
        verifyNoMoreInteractions(libraryService);
    }

    @Test
    void removeFavourite_returnsTrue_whenRemoved() throws Exception {
        UUID gameUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        when(libraryService.deleteFavouriteForCurrentPlayer(
                argThat(gid -> gid.id().equals(gameUuid)),
                argThat(pid -> pid.id().equals(playerUuid))
        )).thenReturn(true);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/libraries/me/favorites/{gameUuid}", gameUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("true"));

        verify(libraryService).deleteFavouriteForCurrentPlayer(any(GameId.class), any(PlayerId.class));
        verifyNoMoreInteractions(libraryService);
    }

    @Test
    void isPurchased_returnsFalse_whenNotPurchased() throws Exception {
        UUID gameUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        when(libraryService.isPurchasedForCurrentPlayer(
                argThat(gid -> gid.id().equals(gameUuid)),
                argThat(pid -> pid.id().equals(playerUuid))
        )).thenReturn(false);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .get("/api/libraries/me/purchased/{gameUuid}", gameUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("false"));

        verify(libraryService).isPurchasedForCurrentPlayer(any(GameId.class), any(PlayerId.class));
        verifyNoMoreInteractions(libraryService);
    }

    @Test
    void getPurchased_returnsListOfUuidStrings_forAuthenticatedUser() throws Exception {
        // Arrange
        UUID gameUuid1 = UUID.randomUUID();
        UUID gameUuid2 = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        when(libraryService.getPurchasedGamesForPlayer(
                argThat(pid -> pid.id().equals(playerUuid))
        )).thenReturn(Set.of(new GameId(gameUuid1), new GameId(gameUuid2)));

        // Act + Assert
        mockMvc.perform(get("/api/libraries/me/purchased")
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                // order of Set is not guaranteed
                .andExpect(content().string(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString(gameUuid1.toString()),
                        org.hamcrest.Matchers.containsString(gameUuid2.toString())
                )));

        verify(libraryService).getPurchasedGamesForPlayer(any(PlayerId.class));
        verifyNoMoreInteractions(libraryService);
    }

    @Test
    void getPurchased_returns401_whenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/libraries/me/purchased"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(libraryService);
    }
}
