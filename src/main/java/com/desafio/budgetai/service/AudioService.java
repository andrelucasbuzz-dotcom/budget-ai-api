package com.desafio.budgetai.service;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class AudioService {

    private final OpenAiAudioTranscriptionModel transcriptionModel;
    private final OpenAiAudioSpeechModel speechModel;

    public AudioService(OpenAiAudioTranscriptionModel transcriptionModel,
                        OpenAiAudioSpeechModel speechModel) {
        this.transcriptionModel = transcriptionModel;
        this.speechModel = speechModel;
    }

    public String transcreverAudio(Resource audioResource) {
        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(audioResource);
        return transcriptionModel.call(prompt).getResult().getOutput();
    }

    public byte[] sintetizarVoz(String texto) {
        return speechModel.call(texto);
    }
}
