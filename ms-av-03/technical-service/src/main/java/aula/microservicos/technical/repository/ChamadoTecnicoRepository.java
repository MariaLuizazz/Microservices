package aula.microservicos.technical.repository;

import org.springframework.data.repository.CrudRepository;

import aula.microservicos.technical.model.ChamadoTecnico;

public interface ChamadoTecnicoRepository extends CrudRepository<ChamadoTecnico, Long> {

}
