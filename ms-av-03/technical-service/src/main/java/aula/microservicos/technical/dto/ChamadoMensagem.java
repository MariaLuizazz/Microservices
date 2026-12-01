package aula.microservicos.technical.dto;

// Mensagem recebida da fila chamado-tecnico (texto JSON): id, nome do cliente e descricao
public record ChamadoMensagem(Long id, String nomeCliente, String descricao) {
}
