package net.springdataclase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import net.springdataclase.entidades.Aula;
import net.springdataclase.entidades.Ordenador;
import net.springdataclase.repositorios.AulaRepository;
import net.springdataclase.repositorios.OrdenadorRepository;
import net.springdataclase.managers.AulaManager;
import net.springdataclase.managers.OrdenadorManager;

/*
 * Los tests usan H2 en memoria (perfil "h2"), así no necesitan MySQL.
 */
@SpringBootTest(properties = "app.demo.enabled=false")
@ActiveProfiles("h2")
class AulasOrdenadoresTest {

	@Autowired AulaManager aulaManager;
	@Autowired OrdenadorManager ordenadorManager;
	@Autowired AulaRepository aulaRepository;
	@Autowired OrdenadorRepository ordenadorRepository;

	@BeforeEach
	void limpiar() {
		ordenadorRepository.deleteAll();
		aulaRepository.deleteAll();
	}

	@Test
	void crudAula() {
		Aula aula = aulaManager.create();
		assertEquals("Aula Taller Primera Planta", aulaManager.obtener(aula.getId()).getTituloAula());

		aulaManager.update(aula.getId(), "Aula Renombrada", 45);
		assertEquals(45f, aulaManager.obtener(aula.getId()).getMetros());

		aulaManager.delete(aula.getId());
		assertFalse(aulaRepository.existsById(aula.getId()));
		assertThrows(IllegalArgumentException.class, () -> aulaManager.obtener(aula.getId()));
	}

	@Test
	void ordenadoresAsignadosAlAula() {
		Aula aula = aulaManager.create();
		Aula otra = aulaManager.create("Aula 2", 80);

		List<Ordenador> creados = ordenadorRepository.saveAll(List.of(
				new Ordenador("Acer", 2005, "Sobremesa"),
				new Ordenador("Lenovo", 2022, "Sobremesa"),
				new Ordenador("HP", 2020, "Portatil")));
		creados.forEach(o -> ordenadorManager.setAula(o.getId(), aula.getId()));
		ordenadorManager.setAula(creados.get(2).getId(), otra.getId());

		assertEquals(2, ordenadorRepository.countByAulaId(aula.getId()));
		assertEquals(1, ordenadorRepository.findByAulaId(otra.getId()).size());
		assertEquals(1, ordenadorRepository.findByMarca("Lenovo").size());
		assertEquals(1, ordenadorRepository.findByTipoAndAnnoGreaterThan("Sobremesa", 2010).size());
		assertEquals(1, aulaRepository.findByMetrosGreaterThan(50).size());
		assertEquals("Lenovo", ordenadorRepository.buscarPorTituloDeAula("Aula Taller Primera Planta").get(0).getMarca());

		Ordenador hp = ordenadorManager.update(creados.get(2).getId(), null, "Portatil gaming", 2023);
		assertEquals("HP", hp.getMarca());
		assertEquals("Portatil gaming", hp.getTipo());
	}
}
