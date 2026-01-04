package be.kdg.ip.platform_service_backend.chat.api;

import be.kdg.ip.platform_service_backend.chat.api.request.ChatRequest;
import be.kdg.ip.platform_service_backend.chat.api.request.IngestSitemapRequest;
import be.kdg.ip.platform_service_backend.chat.api.response.ChatResponse;
import be.kdg.ip.platform_service_backend.chat.application.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> sendMessage(@RequestBody @Valid ChatRequest request) {
        ChatResponse response = chatService.sendMessage(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/ingest/sitemap")
    public ResponseEntity<Void> ingestSitemap(@RequestBody @Valid IngestSitemapRequest request) {
        chatService.ingestSitemap(request.sitemapUrl());
        return ResponseEntity.ok().build();
    }
}

