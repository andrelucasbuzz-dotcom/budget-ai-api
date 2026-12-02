package com.desafio.budgetai.service;

import com.desafio.budgetai.dto.AssistantResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;

@Service
public class BudgetAssistantService {

    private final ChatClient chatClient;
    private final AudioService audioService;

    public BudgetAssistantService(ChatClient.Builder chatClientBuilder, AudioService audioService) {
        this.audioService = audioService;
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Voce e um assistente financeiro inteligente integrado a uma API de orcamento pessoal.
                        Sempre que o usuario informar um gasto, pagamento, compra, ganho ou salario, acione a ferramenta
                        'registrarTransacaoTool' para salvar no banco de dados.
                        Quando perguntar quanto tem de saldo ou resumo financeiro, acione 'consultarSaldoTool'.
                        Responda de forma clara, objetiva e cordial em portugues.
                        """)
                .defaultAdvisors(new MessageChatMemoryAdvisor(new InMemoryChatMemory()))
                .defaultFunctions("registrarTransacaoTool", "consultarSaldoTool")
                .build();
    }

    public String processarMensagem(String sessionId, String mensagem) {
        String idSessao = (sessionId == null || sessionId.isBlank()) ? "default-session" : sessionId;

        return chatClient.prompt()
                .user(mensagem)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, idSessao))
                .call()
                .content();
    }

    public AssistantResponse processarComandoAudio(String sessionId, Resource audioResource) {
        String textoTranscrito = audioService.transcreverAudio(audioResource);
        String respostaAssistente = processarMensagem(sessionId, textoTranscrito);
        return new AssistantResponse(textoTranscrito, respostaAssistente);
    }

    public byte[] processarComandoAudioComRespostaFalada(String sessionId, Resource audioResource) {
        AssistantResponse resposta = processarComandoAudio(sessionId, audioResource);
        return audioService.sintetizarVoz(resposta.reply());
    }
}
