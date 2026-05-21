package com.lexguru.texttospeech.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "spring.ai.elevenlabs")
@Data
public class ElevenLabsProperties {

    private String apiKey;

    private TTS tts;

    @Data
    public static class TTS {
        private String voiceId;
        private String modelId;
    }
}
