package aula.microservicos.financial.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import aula.microservicos.financial.model.FormaPagamento;
import jakarta.validation.constraints.PositiveOrZero;

// Corpo do PUT /api/chamados/financeiro/{id}. Campos nao informados (null) nao sao alterados.
// Datas no formato yyyy-MM-dd (ex: 2026-12-10)
public record AtualizacaoFinanceiraRequest(
		String numeroFatura,
		@PositiveOrZero BigDecimal valorFatura,
		LocalDate dataVencimento,
		LocalDate dataPagamento,
		FormaPagamento formaPagamento) {
}
