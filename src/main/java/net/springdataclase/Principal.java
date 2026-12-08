package net.springdataclase;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

import net.springdataclase.repositorios.AulaRepository;
import net.springdataclase.repositorios.OrdenadorRepository;
import net.springdataclase.servicios.AulaService;
import net.springdataclase.servicios.OrdenadorService;

/*
 * Equivale al Principal.java del proyecto Hibernate.
 *
 * Ya no hay ManagerPrincipal.setup() ni ManagerPrincipal.exit():
 * Spring Boot lee application.properties, crea el DataSource, el EntityManagerFactory
 * (el "SessionFactory" de JPA) y los repositorios, y los cierra al terminar.
 */
@SpringBootApplication
public class Principal {

	public static void main(String[] args) {
		SpringApplication.run(Principal.class, args);
	}

	// Lo que había en el main() de Hibernate. Se ejecuta al arrancar.
	@Bean
	@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true", matchIfMissing = true)
	CommandLineRunner demo(AulaService manageraula, OrdenadorService managerordenador,
			AulaRepository aulaRepository, OrdenadorRepository ordenadorRepository) {
		return args -> {
			System.out.println("\n===== MISMO EJEMPLO QUE EN HIBERNATE =====");
			manageraula.create();
			manageraula.informacion(1);

			managerordenador.create();
			managerordenador.informacion(1);

			System.out.println("\n===== EXTRAS QUE NOS DA SPRING DATA JPA =====");
			manageraula.create("Aula Informatica Segunda Planta", 55);
			managerordenador.update(3, null, "Portatil gaming", 2023);

			System.out.println("Numero de aulas (count): " + aulaRepository.count());
			System.out.println("Aulas de mas de 40 m2: " + aulaRepository.findByMetrosGreaterThan(40));
			System.out.println("Ordenadores Lenovo: " + ordenadorRepository.findByMarca("Lenovo"));
			System.out.println("Sobremesas posteriores a 2010: "
					+ ordenadorRepository.findByTipoAndAnnoGreaterThan("Sobremesa", 2010));
			System.out.println("Ordenadores del aula 1: " + ordenadorRepository.countByAulaId(1));
			System.out.println("Por titulo de aula (@Query): "
					+ ordenadorRepository.buscarPorTituloDeAula("Aula Taller Primera Planta"));
			System.out.println("==========================================\n");
		};
	}
}
