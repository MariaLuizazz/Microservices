package aula.microservicos.ticket.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import aula.microservicos.ticket.dto.ChamadoRequest;
import aula.microservicos.ticket.model.Chamado;
import aula.microservicos.ticket.model.ChamadoHistorico;
import aula.microservicos.ticket.service.ChamadoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chamados")
public class ChamadoController {

	private final ChamadoService service;

	public ChamadoController(ChamadoService service) {
		this.service = service;
	}

	@PostMapping
	public ResponseEntity<Chamado> abrir(@Valid @RequestBody ChamadoRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.abrir(request));
	}

	@GetMapping("/{id}")
	public Chamado buscar(@PathVariable Long id) {
		return service.buscar(id);
	}

	@GetMapping
	public Iterable<Chamado> listar() {
		return service.listar();
	}

	@GetMapping("/{id}/historico")
	public List<ChamadoHistorico> historico(@PathVariable Long id) {
		return service.historico(id);
	}

}
