package com.lexguru.texttospeech.service;

import com.lexguru.texttospeech.config.properties.ElevenLabsProperties;
import com.lexguru.texttospeech.dto.SynthesisRequest;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.ai.elevenlabs.ElevenLabsTextToSpeechModel;
import org.springframework.ai.elevenlabs.ElevenLabsTextToSpeechOptions;
import org.springframework.ai.elevenlabs.api.ElevenLabsApi;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class NarrationServiceImpl implements NarrationService{

    private final ElevenLabsProperties elevenLabsProperties;

    @Override
    public byte[] audio(SynthesisRequest request) {
        ElevenLabsApi elevenLabsApi = ElevenLabsApi.builder()
                .apiKey(elevenLabsProperties.getApiKey())
                .build();

        ElevenLabsTextToSpeechModel elevenLabsTextToSpeechModel = ElevenLabsTextToSpeechModel.builder()
                .elevenLabsApi(elevenLabsApi)
                .defaultOptions(ElevenLabsTextToSpeechOptions.builder()
                        .model(elevenLabsProperties.getTts().getModelId())
                        .voiceId(elevenLabsProperties.getTts().getVoiceId())
                        .outputFormat("mp3_44100_128")
                        .build())
                .build();

        TextToSpeechPrompt speechPrompt = new TextToSpeechPrompt(request.text());
        TextToSpeechResponse response = elevenLabsTextToSpeechModel.call(speechPrompt);

        return response.getResult().getOutput();
    }

    @Override
    public StreamingResponseBody stream(SynthesisRequest request) {
        ElevenLabsApi elevenLabsApi = ElevenLabsApi.builder()
                .apiKey(elevenLabsProperties.getApiKey())
                .build();

        ElevenLabsTextToSpeechModel elevenLabsTextToSpeechModel = ElevenLabsTextToSpeechModel.builder()
                .elevenLabsApi(elevenLabsApi)
                .build();

        ElevenLabsTextToSpeechOptions streamingOptions = ElevenLabsTextToSpeechOptions.builder()
                .model(elevenLabsProperties.getTts().getModelId())
                .voiceId(elevenLabsProperties.getTts().getVoiceId())
                .outputFormat(ElevenLabsApi.OutputFormat.MP3_44100_128.getValue())
                .build();

        TextToSpeechPrompt speechPrompt = new TextToSpeechPrompt(request.text(), streamingOptions);

         Flux<@NonNull TextToSpeechResponse> responseStream = elevenLabsTextToSpeechModel.stream(speechPrompt);

        return outputStream -> responseStream
                .publishOn(Schedulers.boundedElastic())
                .doOnNext(speechResponse -> {
                    try {
                        byte[] audioChunk = speechResponse.getResult().getOutput();
                        outputStream.write(audioChunk);
                        outputStream.flush();
                    } catch (Exception e) {
                        throw new RuntimeException("Error writing audio chunk", e);
                    }
                })
                .doOnError(error -> {
                    throw new RuntimeException("Error during streaming", error);
                })
                .blockLast();
    }

}
