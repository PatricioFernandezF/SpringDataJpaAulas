package net.springdataclase.managers;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.springdataclase.entidades.Aula;
import net.springdataclase.entidades.Ordenador;
import net.springdataclase.repositorios.OrdenadorRepository;

/*
 * Equivale al OrdenadorManager del proyecto Hibernate (mismo nombre y mismos métodos).
 */
@Service
public class OrdenadorManager {

	private final OrdenadorRepository ordenadorRepository;
	private final AulaManager aulaManager;

	public OrdenadorManager(OrdenadorRepository ordenadorRepository, AulaManager aulaManager) {
		this.ordenadorRepository = ordenadorRepository;
		this.aulaManager = aulaManager;
	}

	@Transactional
	public List<Ordenador> create() {
		Ordenador ordenador = new Ordenador();
		ordenador.setMarca("Acer");
		ordenador.setAnno(2005);
		ordenador.setTipo("Sobremesa");

		Ordenador ordenador2 = new Ordenador("Lenovo", 2022, "Sobremesa");
		Ordenador ordenador3 = new Ordenador("HP", 2020, "Portatil");

		// En Hibernate: session.save() x3 dentro de una transacción manual.
		// Aquí: saveAll() y @Transactional hace el begin/commit/rollback.
		List<Ordenador> guardados = ordenadorRepository.saveAll(List.of(ordenador, ordenador2, ordenador3));

		for (Ordenador o : guardados) {
			setAula(o.getId(), 1);
		}
		return guardados;
	}

	@Transactional
	public Ordenador setAula(long idOr, long idAul) {
		Ordenador ordenador = obtener(idOr);
		Aula aula = aulaManager.obtener(idAul);
		ordenador.setAula(aula);
		return ordenadorRepository.save(ordenador);
	}

	public Ordenador obtener(long id) {
		return ordenadorRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("No existe el ordenador con id " + id));
	}

	public List<Ordenador> obtenerDeAula(long idAula) {
		return ordenadorRepository.findByAulaId(idAula);
	}

	public void informacion(long id) {
		Ordenador ordenador = obtener(id);
		System.out.println("Marca: " + ordenador.getMarca());
		System.out.println("Tipo: " + ordenador.getTipo());
		System.out.println("Año: " + ordenador.getAnno());
		if (ordenador.getAula() != null)
			System.out.println("Aula: " + ordenador.getAula().getTituloAula());
	}

	@Transactional
	public Ordenador update(long id, String marca, String tipo, int anno) {
		Ordenador ordenador = obtener(id);

		if (marca != null)
			ordenador.setMarca(marca);

		if (tipo != null)
			ordenador.setTipo(tipo);

		if (anno > -1)
			ordenador.setAnno(anno);

		return ordenadorRepository.save(ordenador);
	}

	public void delete(long id) {
		ordenadorRepository.deleteById(id);
	}
}
