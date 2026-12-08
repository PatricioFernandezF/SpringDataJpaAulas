# SpringDataJpaAulas

Es el mismo ejercicio de **[HibernateAulas](https://github.com/PatricioFernandezF/HibernateAulas)** (`Aula` 1 — N `Ordenador`), pero hecho con **Spring Boot + Spring Data JPA**.

La idea de la práctica es abrir los dos proyectos a la vez y comparar: las entidades son las mismas, pero desaparece casi todo el código de `Session`, de transacciones y de configuración.

## Cómo ejecutarlo

No hace falta instalar Maven. El proyecto trae el *Maven Wrapper* (`mvnw`).

**Opción A: con MySQL (XAMPP), igual que el proyecto Hibernate**

1. Arranca MySQL desde el panel de XAMPP (usuario `root` sin contraseña, puerto 3306).
2. Ejecuta:

```bash
mvnw spring-boot:run          # Windows (cmd / PowerShell: .\mvnw spring-boot:run)
./mvnw spring-boot:run        # Linux / Mac
```

La base de datos `ejemplo` se crea sola (`createDatabaseIfNotExist=true`) y las tablas también (`ddl-auto=create`).

**Opción B: sin MySQL (H2 en memoria)**

```bash
mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

**Tests** (usan H2, no necesitan MySQL):

```bash
mvnw test
```

En Eclipse o IntelliJ: *Import → Existing Maven Project* y ejecuta `Principal.java` como *Java Application*.

## Equivalencias archivo a archivo

| HibernateAulas | SpringDataJpaAulas | Qué cambia |
|---|---|---|
| `hibernate.cfg.xml` | `application.properties` | Las mismas propiedades (url, usuario, `show_sql`, `hbm2ddl.auto`) en formato clave=valor. Ya no hay que listar las entidades con `<mapping class>`. |
| `Entidades/Aula.java`, `Ordenador.java` | `entidades/Aula.java`, `Ordenador.java` | **Nada.** Son anotaciones JPA (`jakarta.persistence`) y valen igual. |
| `Managers/ManagerPrincipal.java` (`SessionFactory` estático, `setup()`, `exit()`) | *(no existe)* | Spring Boot crea y cierra el `EntityManagerFactory` solo. |
| *(no existe)* | `repositorios/AulaRepository.java`, `OrdenadorRepository.java` | Interfaces vacías que extienden `JpaRepository`. Spring genera la implementación. |
| `Managers/AulaManager.java`, `OrdenadorManager.java` | `managers/AulaManager.java`, `OrdenadorManager.java` | Mismo nombre y mismos métodos (`create`, `obtener`, `informacion`, `update`, `delete`). Ya no tocan la `Session`: llaman al repositorio. |
| `Principal.java` (`main`) | `Principal.java` (`@SpringBootApplication` + `CommandLineRunner`) | Hace lo mismo. Además enseña consultas derivadas. |

## ¿Por qué el Manager se divide en Manager + Repository?

En Hibernate, cada Manager hacía dos trabajos:

1. **Acceso a datos**: abrir la `Session`, `save`, `get`, `update`, `delete`, `commit` y `close`. Esa parte pasa al **Repository**, y no hay que programarla.
2. **Lógica**: crear el aula de ejemplo, comprobar los `null` antes de actualizar, imprimir la información... Esa parte se queda en el **Manager**, que lleva la anotación `@Service`.

> En los proyectos Spring reales a estos Managers se les llama *Services* (`AulaService`). Aquí se mantiene el nombre *Manager* para compararlo con el proyecto original. A Spring le da igual el nombre: solo mira la anotación `@Service`.

## La diferencia clave en código

**Guardar un aula con Hibernate:**

```java
Session session = ManagerPrincipal.sessionFactory.openSession();
session.beginTransaction();
session.save(aula);
session.getTransaction().commit();
session.close();
```

**Con Spring Data JPA:**

```java
aulaRepository.save(aula);
```

**El repositorio entero:**

```java
public interface AulaRepository extends JpaRepository<Aula, Long> {
    List<Aula> findByMetrosGreaterThan(float metros);   // SQL generado solo
}
```

Sin escribir ninguna implementación ya tenemos `save`, `saveAll`, `findById`, `findAll`, `count`, `existsById`, `deleteById`, `deleteAll`, paginación y ordenación.

## Conceptos nuevos que aparecen

- **Inyección de dependencias**: los Managers reciben el repositorio por el constructor. No usamos `new` ni variables `static`.
- **`@Transactional`**: sustituye a `beginTransaction()` / `commit()` y también hace *rollback* si algo falla. En Hibernate puro había que programarlo a mano.
- **`Optional`**: `findById` devuelve un `Optional<Aula>`, así que hay que decidir qué hacer si el aula no existe. Con `session.get` recibíamos `null` y el programa fallaba más tarde con un `NullPointerException`.
- **Consultas derivadas**: `findByMarca`, `findByAulaId`, `countByAulaId`, `findByTipoAndAnnoGreaterThan`... Spring lee el nombre del método y genera la consulta.
- **`@Query`**: para consultas a medida seguimos pudiendo escribir JPQL (`buscarPorTituloDeAula`).
- **Hibernate sigue ahí**: Spring Data JPA usa Hibernate por debajo. Por eso en la consola siguen saliendo las líneas `Hibernate: insert into ...`.

## Detalles corregidos respecto al original

Al portar el código se han arreglado dos fallos de `OrdenadorManager` (buen ejercicio para buscarlos en el original):

1. `setAula(idOr, idAul)` ignoraba `idAul` y asignaba siempre el aula 1.
2. `update(...)` hacía `setMarca(tipo)` en vez de `setTipo(tipo)`.

## Ejercicios propuestos

1. Añade a `OrdenadorRepository` un método que devuelva los portátiles ordenados por año (`findByTipoOrderByAnnoDesc`).
2. Añade la relación inversa `@OneToMany(mappedBy = "aula")` en `Aula` y muestra los ordenadores de cada aula.
3. Crea un método en `AulaManager` que mueva todos los ordenadores de un aula a otra dentro de una única transacción.
4. Haz el mismo método con Hibernate puro en el proyecto original y compara cuántas líneas ocupa cada versión.

## Versiones

Java 21 · Spring Boot 4.2 · Hibernate 7 · MySQL Connector/J · H2 (tests y perfil `h2`).

> Con el MySQL de XAMPP (que en realidad es MariaDB) Hibernate muestra un *WARN* sobre la versión del dialecto (`5.5.5`). Es solo un aviso y todo funciona.
