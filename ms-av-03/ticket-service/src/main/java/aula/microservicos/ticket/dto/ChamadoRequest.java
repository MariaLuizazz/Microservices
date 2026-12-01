package aula.microservicos.ticket.dto;

import aula.microservicos.ticket.model.Categoria;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Corpo do POST /api/chamados
public record ChamadoRequest(
		@NotBlank String nomeCliente,
		@NotBlank @Email String email,
		String telefone,
		@NotNull Categoria categoria,
		@NotBlank String descricao) {
}
