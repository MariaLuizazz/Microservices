package aula.microservicos.ticket.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import aula.microservicos.ticket.dto.ChamadoMensagem;
import aula.microservicos.ticket.dto.ChamadoRequest;
import aula.microservicos.ticket.model.Categoria;
import aula.microservicos.ticket.model.Chamado;
import aula.microservicos.ticket.model.ChamadoHistorico;
import aula.microservicos.ticket.model.StatusChamado;
import aula.microservicos.ticket.repository.ChamadoHistoricoRepository;
import aula.microservicos.ticket.repository.ChamadoRepository;
import tools.jackson.databind.ObjectMapper;

@Service
public class ChamadoService {

	private static final Logger log = LoggerFactory.getLogger(ChamadoService.class);

	private final ChamadoRepository chamadoRepo;
	private final ChamadoHistoricoRepository historicoRepo;
	private final KafkaTemplate<String, String> kafka;
	private final ObjectMapper mapper;
	private final String topicoTecnico;
	private final String topicoFinanceiro;

	public ChamadoService(ChamadoRepository chamadoRepo, ChamadoHistoricoRepository historicoRepo,
			KafkaTemplate<String, String> kafka, ObjectMapper mapper,
			@Value("${app.topico.tecnico}") String topicoTecnico,
			@Value("${app.topico.financeiro}") String topicoFinanceiro) {
		this.chamadoRepo = chamadoRepo;
		this.historicoRepo = historicoRepo;
		this.kafka = kafka;
		this.mapper = mapper;
		this.topicoTecnico = topicoTecnico;
		this.topicoFinanceiro = topicoFinanceiro;
	}

	// Registra o chamado no banco e encaminha para a fila da categoria.
	// Se o Kafka falhar, a transacao e desfeita (o chamado nao fica gravado sem ter sido encaminhado).
	@Transactional
	public Chamado abrir(ChamadoRequest request) {

		Chamado chamado = new Chamado();
		chamado.setNomeCliente(request.nomeCliente());
		chamado.setEmail(request.email());
		chamado.setTelefone(request.telefone());
		chamado.setCategoria(request.categoria());
		chamado.setDescricao(request.descricao());
		chamado.setStatus(StatusChamado.ABERTO);
		chamado.setDataAbertura(LocalDateTime.now());

		chamado = chamadoRepo.save(chamado);
		historicoRepo.save(new ChamadoHistorico(chamado.getId(), "ABERTO",
				"Chamado aberto na categoria " + chamado.getCategoria()));

		String topico = chamado.getCategoria() == Categoria.TECNICO ? topicoTecnico : topicoFinanceiro;
		ChamadoMensagem mensagem = new ChamadoMensagem(chamado.getId(), chamado.getNomeCliente(),
				chamado.getDescricao());

		try {
			String json = mapper.writeValueAsString(mensagem);

			kafka.send(topico, String.valueOf(chamado.getId()), json).whenComplete((resultado, erro) -> {
				if (erro != null) {
					log.error("Falha ao enviar o chamado {} para a fila {}", mensagem.id(), topico, erro);
				} else {
					log.info("Chamado {} enviado para a fila {}", mensagem.id(), topico);
				}
			});

		} catch (RuntimeException e) {
			log.error("Kafka indisponivel", e);
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
					"Nao foi possivel encaminhar o chamado para a fila (Kafka indisponivel)");
		}

		historicoRepo.save(new ChamadoHistorico(chamado.getId(), "ENCAMINHADO", "Enviado para a fila " + topico));

		return chamado;
	}

	public Chamado buscar(Long id) {
		return chamadoRepo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado nao encontrado"));
	}

	public Iterable<Chamado> listar() {
		return chamadoRepo.findAll();
	}

	public List<ChamadoHistorico> historico(Long id) {
		buscar(id); // 404 se o chamado nao existir
		return historicoRepo.findByChamadoIdOrderByDataHoraAsc(id);
	}

}
