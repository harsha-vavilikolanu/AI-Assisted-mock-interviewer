package com.aimock.config;

import com.aimock.ai.AIProvider;
import com.aimock.ai.SimulatorAIProvider;
import com.aimock.ai.GeminiAIProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AIConfig {

    @Value("${ai.provider:simulator}")
    private String provider;

    @Value("${google.api.key:}")
    private String googleApiKey;

    @Bean
    @Primary
    public AIProvider aiProvider() {
        if ("gemini".equalsIgnoreCase(provider)) {
            return new GeminiAIProvider(googleApiKey);
        }
        return new SimulatorAIProvider();
    }
}
