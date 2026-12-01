package aula.microservicos.ticket.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Um registro para cada acontecimento na vida do chamado (aberto, encaminhado para a fila...)
@Entity
@Table(name = "chamado_historico")
public class ChamadoHistorico {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long chamadoId;
	private String evento;
	private String detalhe;
	private LocalDateTime dataHora;

	public ChamadoHistorico() {
	}

	public ChamadoHistorico(Long chamadoId, String evento, String detalhe) {
		this.chamadoId = chamadoId;
		this.evento = evento;
		this.detalhe = detalhe;
		this.dataHora = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getChamadoId() {
		return chamadoId;
	}

	public void setChamadoId(Long chamadoId) {
		this.chamadoId = chamadoId;
	}

	public String getEvento() {
		return evento;
	}

	public void setEvento(String evento) {
		this.evento = evento;
	}

	public String getDetalhe() {
		return detalhe;
	}

	public void setDetalhe(String detalhe) {
		this.detalhe = detalhe;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}

	public void setDataHora(LocalDateTime dataHora) {
		this.dataHora = dataHora;
	}

}
