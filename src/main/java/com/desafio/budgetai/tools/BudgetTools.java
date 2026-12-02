package com.desafio.budgetai.tools;

import com.desafio.budgetai.model.Transaction;
import com.desafio.budgetai.model.TransactionType;
import com.desafio.budgetai.service.TransactionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.math.BigDecimal;
import java.util.function.Function;

@Configuration
public class BudgetTools {

    public record RegistrarTransacaoRequest(
            String descricao,
            String categoria,
            double valor,
            String tipo
    ) {}

    public record ConsultaSaldoRequest(String filtro) {}

    @Bean
    @Description("Registra uma nova transacao financeira (RECEITA ou DESPESA) no orcamento do usuario")
    public Function<RegistrarTransacaoRequest, String> registrarTransacaoTool(TransactionService transactionService) {
        return request -> {
            TransactionType tipo = "RECEITA".equalsIgnoreCase(request.tipo())
                    ? TransactionType.RECEITA
                    : TransactionType.DESPESA;

            Transaction salva = transactionService.registrar(
                    request.descricao(),
                    request.categoria() != null ? request.categoria() : "Geral",
                    BigDecimal.valueOf(request.valor()),
                    tipo
            );

            return String.format("Transacao #%d registrada: %s (%s) no valor de R$ %.2f. Saldo atual: R$ %.2f.",
                    salva.getId(), salva.getDescricao(), salva.getTipo(), salva.getValor(), transactionService.calcularSaldo());
        };
    }

    @Bean
    @Description("Consulta o saldo atual e o total de transacoes registradas no orcamento")
    public Function<ConsultaSaldoRequest, String> consultarSaldoTool(TransactionService transactionService) {
        return request -> {
            BigDecimal saldo = transactionService.calcularSaldo();
            int total = transactionService.listarTodas().size();
            return String.format("Saldo atual do orcamento: R$ %.2f (%d transacoes registradas).", saldo, total);
        };
    }
}
