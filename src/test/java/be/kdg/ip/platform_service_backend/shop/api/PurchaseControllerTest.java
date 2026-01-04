package be.kdg.ip.platform_service_backend.shop.api;

import be.kdg.ip.platform_service_backend.config.SecurityConfig;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import be.kdg.ip.platform_service_backend.shop.api.dto.PurchaseDto;
import be.kdg.ip.platform_service_backend.shop.api.request.PlacePurchaseRequest;
import be.kdg.ip.platform_service_backend.shop.application.PurchaseService;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseId;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PurchaseController.class)
@Import(SecurityConfig.class)
class PurchaseControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    PurchaseService purchaseService;

    @Test
    void getPurchase_returnsDto() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);

        Purchase purchase = Purchase.place(
                new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR")),
                new GameId(UUID.randomUUID()),
                playerId
        );

        when(purchaseService.findById(
                argThat(pid -> pid.id().equals(purchase.getId().id())),
                argThat(p -> p.id().equals(playerUuid))
        )).thenReturn(purchase);

        String expectedJson = objectMapper.writeValueAsString(PurchaseDto.from(purchase));

        mockMvc.perform(get("/api/purchases/{purchaseId}", purchase.getId().id())
                        .with(jwt().jwt(j -> j
                                .subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson));

        verify(purchaseService).findById(any(PurchaseId.class), any(PlayerId.class));
        verifyNoMoreInteractions(purchaseService);
    }

    @Test
    void getPurchase_returns404_whenNotFound() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        UUID purchaseUuid = UUID.randomUUID();

        when(purchaseService.findById(any(PurchaseId.class), any(PlayerId.class)))
                .thenThrow(new NotFoundException("Purchase not found"));

        mockMvc.perform(get("/api/purchases/{purchaseId}", purchaseUuid)
                        .with(jwt().jwt(j -> j
                                .subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void placePurchase_returns201_andLocationHeader() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        UUID gameUuid = UUID.randomUUID();

        PlayerId playerId = new PlayerId(playerUuid);
        GameId gameId = new GameId(gameUuid);

        Purchase created = Purchase.place(
                new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR")),
                gameId,
                playerId
        );

        when(purchaseService.place(
                argThat(g -> g.id().equals(gameUuid)),
                argThat(p -> p.id().equals(playerUuid))
        )).thenReturn(created);

        PlacePurchaseRequest request = new PlacePurchaseRequest(gameUuid);

        mockMvc.perform(post("/api/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j
                                .subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        org.hamcrest.Matchers.containsString(created.getId().id().toString())
                )).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verify(purchaseService).place(any(GameId.class), any(PlayerId.class));
        verifyNoMoreInteractions(purchaseService);
    }

    @Test
    void getPurchase_returns400_whenPurchaseIdNotUuid() throws Exception {
        mockMvc.perform(get("/api/purchases/{purchaseId}", "not-a-uuid")
                        .with(jwt().jwt(j -> j
                                .subject(PlayerId.create().id().toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void completePurchase_returnsDto() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        UUID purchaseUuid = UUID.randomUUID();

        PlayerId playerId = new PlayerId(playerUuid);

        Purchase purchase = Purchase.place(
                new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR")),
                new GameId(UUID.randomUUID()),
                playerId
        );
        purchase.complete();

        when(purchaseService.complete(
                argThat(pid -> pid.id().equals(purchaseUuid)),
                argThat(p -> p.id().equals(playerUuid))
        )).thenReturn(purchase);

        String expectedJson = objectMapper.writeValueAsString(PurchaseDto.from(purchase));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/purchases/{purchaseId}/complete", purchaseUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson));

        verify(purchaseService).complete(any(PurchaseId.class), any(PlayerId.class));
        verifyNoMoreInteractions(purchaseService);
    }

    @Test
    void completePurchase_returns404_whenNotFound() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        UUID purchaseUuid = UUID.randomUUID();

        when(purchaseService.complete(any(PurchaseId.class), any(PlayerId.class)))
                .thenThrow(new NotFoundException("Purchase not found"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/purchases/{purchaseId}/complete", purchaseUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isNotFound());

        verify(purchaseService).complete(any(PurchaseId.class), any(PlayerId.class));
        verifyNoMoreInteractions(purchaseService);
    }

    @Test
    void completePurchase_returns400_whenPurchaseIdNotUuid() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/purchases/{purchaseId}/complete", "not-a-uuid")
                        .with(jwt().jwt(j -> j.subject(UUID.randomUUID().toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(purchaseService);
    }

    @Test
    void cancelPurchase_returnsDto() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        UUID purchaseUuid = UUID.randomUUID();

        PlayerId playerId = new PlayerId(playerUuid);

        Purchase purchase = Purchase.place(
                new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR")),
                new GameId(UUID.randomUUID()),
                playerId
        );
        purchase.cancel();

        when(purchaseService.cancel(
                argThat(pid -> pid.id().equals(purchaseUuid)),
                argThat(p -> p.id().equals(playerUuid))
        )).thenReturn(purchase);

        String expectedJson = objectMapper.writeValueAsString(PurchaseDto.from(purchase));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/purchases/{purchaseId}/cancel", purchaseUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson));

        verify(purchaseService).cancel(any(PurchaseId.class), any(PlayerId.class));
        verifyNoMoreInteractions(purchaseService);
    }

    @Test
    void cancelPurchase_returns404_whenNotFound() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        UUID purchaseUuid = UUID.randomUUID();

        when(purchaseService.cancel(any(PurchaseId.class), any(PlayerId.class)))
                .thenThrow(new NotFoundException("Purchase not found"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/purchases/{purchaseId}/cancel", purchaseUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isNotFound());

        verify(purchaseService).cancel(any(PurchaseId.class), any(PlayerId.class));
        verifyNoMoreInteractions(purchaseService);
    }

    @Test
    void cancelPurchase_returns400_whenPurchaseIdNotUuid() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/purchases/{purchaseId}/cancel", "not-a-uuid")
                        .with(jwt().jwt(j -> j.subject(UUID.randomUUID().toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(purchaseService);
    }
}
