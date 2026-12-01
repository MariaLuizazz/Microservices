package aula.microservicos.ticket.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import aula.microservicos.ticket.model.ChamadoHistorico;

public interface ChamadoHistoricoRepository extends CrudRepository<ChamadoHistorico, Long> {

	// consulta derivada: busca pelo atributo chamadoId, em ordem cronologica
	List<ChamadoHistorico> findByChamadoIdOrderByDataHoraAsc(Long chamadoId);

}
