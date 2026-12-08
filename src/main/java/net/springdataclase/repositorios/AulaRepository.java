package net.springdataclase.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import net.springdataclase.entidades.Aula;

/*
 * ESTO SUSTITUYE A TODO EL CÓDIGO DE SESSION DEL AulaManager.
 *
 * Solo declaramos una interfaz. Spring Data crea la implementación en tiempo
 * de ejecución y ya tenemos gratis: save, findById, findAll, count, delete,
 * deleteById, existsById...
 */
@Repository
public interface AulaRepository extends JpaRepository<Aula, Long> {

	// Consulta derivada del nombre del método: Spring genera el SQL
	// select * from aula where metros > ?
	List<Aula> findByMetrosGreaterThan(float metros);

	// select * from aula where titulo_aula like %?%
	List<Aula> findByTituloAulaContaining(String texto);
}
