package com.lexguru.texttospeech.controller;

import com.lexguru.texttospeech.dto.SynthesisRequest;
import com.lexguru.texttospeech.service.NarrationService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.ai.elevenlabs.ElevenLabsTextToSpeechModel;
import org.springframework.ai.elevenlabs.ElevenLabsTextToSpeechOptions;
import org.springframework.ai.elevenlabs.api.ElevenLabsApi;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.io.UncheckedIOException;

@RestController
@RequestMapping("/api/tts")
@RequiredArgsConstructor
public class TextToSpeechController {

    private final NarrationService narrationService;

    private final ElevenLabsTextToSpeechModel textToSpeechModel;

    @PostMapping(value = "/synthesize", produces = "audio/mpeg")
    public ResponseEntity<byte[]> synthesize(@RequestBody SynthesisRequest request) {

        byte[] audio = narrationService.audio(request);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .header("Content-Disposition", "attachment; filename=\"speech.mp3\"")
                .body(audio);
    }

    @PostMapping(value = "/stream", produces = "audio/mpeg")
    public ResponseEntity<@NonNull StreamingResponseBody> streamAudio(@RequestBody SynthesisRequest request) {
        StreamingResponseBody streamingResponseBody = narrationService.stream(request);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(streamingResponseBody);
    }


}
