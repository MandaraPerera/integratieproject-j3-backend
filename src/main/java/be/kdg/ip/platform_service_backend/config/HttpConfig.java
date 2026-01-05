package be.kdg.ip.platform_service_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpConfig {
    @Bean("aiApi")
    RestClient restClient(@Value("${ai.service.url}") final String url) {
        return RestClient.create(url);
    }
}
