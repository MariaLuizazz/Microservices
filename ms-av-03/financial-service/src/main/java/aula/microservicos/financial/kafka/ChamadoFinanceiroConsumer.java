package aula.microservicos.financial.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import aula.microservicos.financial.dto.ChamadoMensagem;
import aula.microservicos.financial.model.ChamadoFinanceiro;
import aula.microservicos.financial.repository.ChamadoFinanceiroRepository;
import tools.jackson.databind.ObjectMapper;

// Consome a fila chamado-financeiro e grava o chamado na base local.
// Somente id, nomeCliente e descricao sao preenchidos agora; o resto e atualizado depois via PUT.
@Component
public class ChamadoFinanceiroConsumer {

	private static final Logger log = LoggerFactory.getLogger(ChamadoFinanceiroConsumer.class);

	private final ChamadoFinanceiroRepository repo;
	private final ObjectMapper mapper;

	public ChamadoFinanceiroConsumer(ChamadoFinanceiroRepository repo, ObjectMapper mapper) {
		this.repo = repo;
		this.mapper = mapper;
	}

	@KafkaListener(topics = "${app.topico.financeiro}")
	public void consumir(String payload) {

		log.info("Mensagem recebida da fila: {}", payload);

		ChamadoMensagem mensagem = mapper.readValue(payload, ChamadoMensagem.class);

		if (repo.existsById(mensagem.id())) {
			log.warn("Chamado {} ja existe, mensagem ignorada", mensagem.id());
			return;
		}

		ChamadoFinanceiro chamado = new ChamadoFinanceiro();
		chamado.setId(mensagem.id());
		chamado.setNomeCliente(mensagem.nomeCliente());
		chamado.setDescricao(mensagem.descricao());

		repo.save(chamado);
		log.info("Chamado financeiro {} gravado", chamado.getId());
	}

}
