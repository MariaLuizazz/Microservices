package aula.microservicos.financial.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import aula.microservicos.financial.dto.AtualizacaoFinanceiraRequest;
import aula.microservicos.financial.model.ChamadoFinanceiro;
import aula.microservicos.financial.repository.ChamadoFinanceiroRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chamados/financeiro")
public class ChamadoFinanceiroController {

	private final ChamadoFinanceiroRepository repo;

	public ChamadoFinanceiroController(ChamadoFinanceiroRepository repo) {
		this.repo = repo;
	}

	@PutMapping("/{id}")
	public ChamadoFinanceiro atualizar(@PathVariable Long id,
			@Valid @RequestBody AtualizacaoFinanceiraRequest request) {

		ChamadoFinanceiro chamado = buscar(id);

		if (request.numeroFatura() != null) {
			chamado.setNumeroFatura(request.numeroFatura());
		}
		if (request.valorFatura() != null) {
			chamado.setValorFatura(request.valorFatura());
		}
		if (request.dataVencimento() != null) {
			chamado.setDataVencimento(request.dataVencimento());
		}
		if (request.dataPagamento() != null) {
			chamado.setDataPagamento(request.dataPagamento());
		}
		if (request.formaPagamento() != null) {
			chamado.setFormaPagamento(request.formaPagamento());
		}

		return repo.save(chamado);
	}

	@GetMapping("/{id}")
	public ChamadoFinanceiro obter(@PathVariable Long id) {
		return buscar(id);
	}

	@GetMapping
	public Iterable<ChamadoFinanceiro> listar() {
		return repo.findAll();
	}

	private ChamadoFinanceiro buscar(Long id) {
		return repo.findById(id).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado financeiro nao encontrado"));
	}

}
