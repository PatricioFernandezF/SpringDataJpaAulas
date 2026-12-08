package net.springdataclase.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import net.springdataclase.entidades.Ordenador;

@Repository
public interface OrdenadorRepository extends JpaRepository<Ordenador, Long> {

	// Consultas derivadas: no escribimos SQL ni HQL, solo el nombre del método
	List<Ordenador> findByMarca(String marca);

	List<Ordenador> findByTipoAndAnnoGreaterThan(String tipo, int anno);

	// Navega por la relación: ordenador.aula.id
	List<Ordenador> findByAulaId(long aulaId);

	long countByAulaId(long aulaId);

	// Si necesitamos algo a medida, podemos seguir escribiendo JPQL
	@Query("select o from Ordenador o where o.aula.tituloAula = :titulo order by o.anno desc")
	List<Ordenador> buscarPorTituloDeAula(String titulo);
}
