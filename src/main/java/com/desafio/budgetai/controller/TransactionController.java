package com.desafio.budgetai.controller;

import com.desafio.budgetai.dto.AssistantResponse;
import com.desafio.budgetai.dto.ChatRequest;
import com.desafio.budgetai.model.Transaction;
import com.desafio.budgetai.service.BudgetAssistantService;
import com.desafio.budgetai.service.TransactionService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final BudgetAssistantService assistantService;

    public TransactionController(TransactionService transactionService,
                                 BudgetAssistantService assistantService) {
        this.transactionService = transactionService;
        this.assistantService = assistantService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listarTransacoes() {
        List<Transaction> lista = transactionService.listarTodas();
        BigDecimal saldo = transactionService.calcularSaldo();
        return ResponseEntity.ok(Map.of(
                "saldoAtual", saldo,
                "transacoes", lista
        ));
    }

    @PostMapping
    public ResponseEntity<Transaction> criarManual(@RequestBody Transaction transaction) {
        Transaction salva = transactionService.registrar(
                transaction.getDescricao(),
                transaction.getCategoria(),
                transaction.getValor(),
                transaction.getTipo()
        );
        return ResponseEntity.ok(salva);
    }

    @PostMapping("/chat")
    public ResponseEntity<AssistantResponse> interagirTexto(@RequestBody ChatRequest request) {
        String resposta = assistantService.processarMensagem(request.sessionId(), request.message());
        return ResponseEntity.ok(new AssistantResponse(request.message(), resposta));
    }

    @PostMapping(value = "/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AssistantResponse> interagirAudio(
            @RequestParam(value = "sessionId", defaultValue = "default") String sessionId,
            @RequestPart("file") MultipartFile audioFile) {
        AssistantResponse response = assistantService.processarComandoAudio(sessionId, audioFile.getResource());
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/audio/speech", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mpeg")
    public ResponseEntity<byte[]> interagirAudioComVoz(
            @RequestParam(value = "sessionId", defaultValue = "default") String sessionId,
            @RequestPart("file") MultipartFile audioFile) {
        byte[] audioResposta = assistantService.processarComandoAudioComRespostaFalada(sessionId, audioFile.getResource());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"resposta.mp3\"")
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(audioResposta);
    }
}
