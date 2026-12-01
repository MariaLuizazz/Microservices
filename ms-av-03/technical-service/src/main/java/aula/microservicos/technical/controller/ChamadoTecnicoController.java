package aula.microservicos.technical.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import aula.microservicos.technical.dto.AtualizacaoTecnicaRequest;
import aula.microservicos.technical.model.ChamadoTecnico;
import aula.microservicos.technical.repository.ChamadoTecnicoRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chamados/tecnico")
public class ChamadoTecnicoController {

	private final ChamadoTecnicoRepository repo;

	public ChamadoTecnicoController(ChamadoTecnicoRepository repo) {
		this.repo = repo;
	}

	@PutMapping("/{id}")
	public ChamadoTecnico atualizar(@PathVariable Long id, @Valid @RequestBody AtualizacaoTecnicaRequest request) {

		ChamadoTecnico chamado = buscar(id);

		if (request.tipoConexao() != null) {
			chamado.setTipoConexao(request.tipoConexao());
		}
		if (request.velocidadeContratada() != null) {
			chamado.setVelocidadeContratada(request.velocidadeContratada());
		}
		if (request.velocidadeInformada() != null) {
			chamado.setVelocidadeInformada(request.velocidadeInformada());
		}
		if (request.possuiSinal() != null) {
			chamado.setPossuiSinal(request.possuiSinal());
		}
		if (request.enderecoInstalacao() != null) {
			chamado.setEnderecoInstalacao(request.enderecoInstalacao());
		}

		// Se a visita nao foi informada, uma regra simples decide: sem sinal ou velocidade
		// abaixo de 50% da contratada exige visita tecnica
		if (request.necessitaVisita() != null) {
			chamado.setNecessitaVisita(request.necessitaVisita());
		} else {
			chamado.setNecessitaVisita(calcularVisita(chamado));
		}

		return repo.save(chamado);
	}

	@GetMapping("/{id}")
	public ChamadoTecnico obter(@PathVariable Long id) {
		return buscar(id);
	}

	@GetMapping
	public Iterable<ChamadoTecnico> listar() {
		return repo.findAll();
	}

	private ChamadoTecnico buscar(Long id) {
		return repo.findById(id).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado tecnico nao encontrado"));
	}

	private boolean calcularVisita(ChamadoTecnico c) {

		if (Boolean.FALSE.equals(c.getPossuiSinal())) {
			return true;
		}

		Integer contratada = c.getVelocidadeContratada();
		Integer informada = c.getVelocidadeInformada();

		return contratada != null && informada != null && contratada > 0 && informada < contratada * 0.5;
	}

}
