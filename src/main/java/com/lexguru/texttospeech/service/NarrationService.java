package com.lexguru.texttospeech.service;

import com.lexguru.texttospeech.dto.SynthesisRequest;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

public interface NarrationService {

    byte[] audio ( SynthesisRequest request);

    StreamingResponseBody stream(SynthesisRequest request);
}
