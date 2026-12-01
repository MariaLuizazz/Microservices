package aula.microservicos.technical.dto;

import aula.microservicos.technical.model.TipoConexao;
import jakarta.validation.constraints.Min;

// Corpo do PUT /api/chamados/tecnico/{id}. Campos nao informados (null) nao sao alterados.
public record AtualizacaoTecnicaRequest(
		TipoConexao tipoConexao,
		@Min(0) Integer velocidadeContratada,
		@Min(0) Integer velocidadeInformada,
		Boolean possuiSinal,
		String enderecoInstalacao,
		Boolean necessitaVisita) {
}
