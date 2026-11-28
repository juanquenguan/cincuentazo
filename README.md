# Cincuentazo

## Integrantes

- Juan Paulo Quenguan Loaiza
- Andres Mauricio Molina Chilito


## Objetivo

Implementar el juego de cartas **Cincuentazo** en JavaFX usando el patrón MVC: los jugadores (uno humano y de 1 a 3 máquinas) juegan cartas sobre la mesa sin superar los 50 puntos; quien no puede jugar queda eliminado y gana el último jugador en pie.

## Estado actual

Parte 1 del plan: proyecto base creado con Maven + JavaFX. La clase `Main` abre una ventana en blanco para confirmar que JavaFX funciona. Las clases del modelo están declaradas (con Javadoc) pero aún sin lógica; se implementarán en las historias HU-1 a HU-6.

## Requisitos

- **JDK 21 o superior** (el proyecto compila con `release 21`; probado con JDK 27).
- Maven no es necesario: se usa el *Maven Wrapper* incluido (`mvnw` / `mvnw.cmd`).
- IntelliJ IDEA (Community funciona) o cualquier editor que sepa importar un `pom.xml`.

## Cómo ejecutar

### Desde IntelliJ IDEA

1. `File → Open…` y seleccionar la carpeta `pom.xml` (o la raíz del proyecto).
2. Esperar a que IntelliJ descargue las dependencias de Maven.
3. Ejecutar `co.edu.univalle.cincuentazo.Main` (botón ▶ junto a `main`), o desde la ventana *Maven*: `cincuentazo → Plugins → javafx → javafx:run`.

### Desde la terminal

```powershell
# Windows (PowerShell)
.\mvnw.cmd clean javafx:run
```

```bash
# macOS / Linux
./mvnw clean javafx:run
```

### Pruebas unitarias

```powershell
.\mvnw.cmd test
```

Las tres clases de pruebas previstas son `CardTest`, `DeckTest` y `GameTest`, en `src/test/java/co/edu/univalle/cincuentazo/model/`.

## Estructura

```text
src/main/java/co/edu/univalle/cincuentazo/
├── Main.java              # entrada de la aplicación (ventana en blanco)
├── model/                 # Card, Deck, Player, HumanPlayer, MachinePlayer, Table, Game
├── view/                  # pantallas de inicio y de juego
├── controller/            # controladores JavaFX
└── exception/             # excepciones propias
src/main/resources/co/edu/univalle/cincuentazo/
├── fxml/                  # archivos .fxml de Scene Builder
├── css/                   # estilos
└── images/                # imágenes de cartas
src/test/java/co/edu/univalle/cincuentazo/model/
```

Los paquetes `view`, `controller`, `exception` y las carpetas de recursos incluyen un `package-info.java` o `.gitkeep` para que Git conserve las carpetas vacías.

## Convenciones de Git

- `main` siempre funcional; cada persona trabaja en `feature/modelo` o `feature/vista`.
- `pull` antes de empezar cada día; commits pequeños con mensajes claros.
- Publicar el repo en GitHub y agregar al compañero como *Collaborator* (`Settings → Collaborators`).

## Sustentación

La sustentación incluye hacer un cambio en 30 minutos y responder preguntas sobre el código, por lo que **ambos deben entender todo el proyecto**, aunque el trabajo esté repartido por capas.
