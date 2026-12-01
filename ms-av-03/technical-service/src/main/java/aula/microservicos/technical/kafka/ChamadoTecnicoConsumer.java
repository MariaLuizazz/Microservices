package aula.microservicos.technical.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import aula.microservicos.technical.dto.ChamadoMensagem;
import aula.microservicos.technical.model.ChamadoTecnico;
import aula.microservicos.technical.repository.ChamadoTecnicoRepository;
import tools.jackson.databind.ObjectMapper;

// Consome a fila chamado-tecnico e grava o chamado na base local.
// Somente id, nomeCliente e descricao sao preenchidos agora; o resto e atualizado depois via PUT.
@Component
public class ChamadoTecnicoConsumer {

	private static final Logger log = LoggerFactory.getLogger(ChamadoTecnicoConsumer.class);

	private final ChamadoTecnicoRepository repo;
	private final ObjectMapper mapper;

	public ChamadoTecnicoConsumer(ChamadoTecnicoRepository repo, ObjectMapper mapper) {
		this.repo = repo;
		this.mapper = mapper;
	}

	@KafkaListener(topics = "${app.topico.tecnico}")
	public void consumir(String payload) {

		log.info("Mensagem recebida da fila: {}", payload);

		ChamadoMensagem mensagem = mapper.readValue(payload, ChamadoMensagem.class);

		if (repo.existsById(mensagem.id())) {
			log.warn("Chamado {} ja existe, mensagem ignorada", mensagem.id());
			return;
		}

		ChamadoTecnico chamado = new ChamadoTecnico();
		chamado.setId(mensagem.id());
		chamado.setNomeCliente(mensagem.nomeCliente());
		chamado.setDescricao(mensagem.descricao());

		repo.save(chamado);
		log.info("Chamado tecnico {} gravado", chamado.getId());
	}

}
