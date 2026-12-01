package aula.microservicos.ticket.dto;

// Mensagem enviada para a fila do Kafka (como texto JSON): id, nome do cliente e descricao
public record ChamadoMensagem(Long id, String nomeCliente, String descricao) {
}
