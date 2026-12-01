package aula.microservicos.ticket.repository;

import org.springframework.data.repository.CrudRepository;

import aula.microservicos.ticket.model.Chamado;

public interface ChamadoRepository extends CrudRepository<Chamado, Long> {

}
