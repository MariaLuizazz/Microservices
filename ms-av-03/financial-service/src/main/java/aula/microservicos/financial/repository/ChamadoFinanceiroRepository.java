package aula.microservicos.financial.repository;

import org.springframework.data.repository.CrudRepository;

import aula.microservicos.financial.model.ChamadoFinanceiro;

public interface ChamadoFinanceiroRepository extends CrudRepository<ChamadoFinanceiro, Long> {

}
