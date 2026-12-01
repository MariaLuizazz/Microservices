package aula.microservicos.financial.dto;

// Mensagem recebida da fila chamado-financeiro (texto JSON): id, nome do cliente e descricao
public record ChamadoMensagem(Long id, String nomeCliente, String descricao) {
}
