package net.springdataclase.managers;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.springdataclase.entidades.Aula;
import net.springdataclase.repositorios.AulaRepository;

/*
 * Equivale al AulaManager del proyecto Hibernate (mismo nombre y mismos métodos).
 *
 * La anotación @Service le dice a Spring que cree un objeto de esta clase y lo
 * inyecte donde haga falta. En Spring a estas clases se les suele llamar "Service";
 * aquí mantenemos "Manager" para compararlo con el proyecto Hibernate.
 *
 * Hibernate puro:  openSession() -> beginTransaction() -> save() -> commit() -> close()
 * Spring Data JPA: aulaRepository.save(aula)   (la transacción y la sesión las gestiona Spring)
 */
@Service
public class AulaManager {

	private final AulaRepository aulaRepository;

	// Inyección de dependencias por constructor: Spring nos pasa el repositorio.
	// Ya no hace falta una clase ManagerPrincipal con un SessionFactory estático.
	public AulaManager(AulaRepository aulaRepository) {
		this.aulaRepository = aulaRepository;
	}

	public Aula create() {
		Aula aula = new Aula();
		aula.setTituloAula("Aula Taller Primera Planta");
		aula.setMetros(30);
		return aulaRepository.save(aula);
	}

	public Aula create(String titulo, float metros) {
		return aulaRepository.save(new Aula(titulo, metros));
	}

	public Aula obtener(long id) {
		// findById devuelve un Optional: obliga a pensar qué pasa si no existe
		return aulaRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("No existe el aula con id " + id));
	}

	public List<Aula> obtenerTodas() {
		return aulaRepository.findAll();
	}

	public void informacion(long id) {
		Aula aula = obtener(id);
		System.out.println("Titulo Aula: " + aula.getTituloAula());
		System.out.println("Metros: " + aula.getMetros());
	}

	@Transactional
	public Aula update(long id, String nombre, int metros) {
		Aula aula = obtener(id);

		if (nombre != null)
			aula.setTituloAula(nombre);

		if (metros > -1)
			aula.setMetros(metros);

		// Dentro de @Transactional la entidad está "gestionada": los cambios se
		// guardarían solos al hacer commit. Llamamos a save() para que se vea claro.
		return aulaRepository.save(aula);
	}

	public void delete(long id) {
		aulaRepository.deleteById(id);
	}
}
