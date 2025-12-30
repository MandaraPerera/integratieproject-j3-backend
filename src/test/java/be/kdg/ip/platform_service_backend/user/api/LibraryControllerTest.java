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
                .andExpect(content().json("[\"" + gameUuid.toString() + "\"]"));

        verify(libraryService).getFavouriteGamesForPlayer(any(PlayerId.class));
        verifyNoMoreInteractions(libraryService);
    }
}