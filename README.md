# Cincuentazo

## Integrantes

- Juan Paulo Quenguan Loaiza
- Andres Mauricio Molina Chilito


## Objetivo

Implementar el juego de cartas **Cincuentazo** en JavaFX usando el patrón MVC: los jugadores (uno humano y de 1 a 3 máquinas) juegan cartas sobre la mesa sin superar los 50 puntos; quien no puede jugar queda eliminado y gana el último jugador en pie.

## Estado actual

HU-1 y HU-2 implementadas. La pantalla inicial permite seleccionar 1, 2 o 3 jugadores máquina; al iniciar se crea una partida que reparte 4 cartas a cada jugador y coloca una carta boca arriba en la mesa. La pantalla de juego muestra la mano del humano boca arriba, las manos de las máquinas boca abajo, la carta inicial, la suma de la mesa y las cartas restantes del mazo. **Volver al inicio** permite elegir otra configuración.

Los turnos, las reglas de jugada y el fin del juego corresponden a las historias HU-3 a HU-6 y están pendientes.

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
├── Main.java              # entrada de la aplicación
├── model/                 # Card, Deck, Player, HumanPlayer, MachinePlayer, Table, Game
├── view/                  # pantallas de inicio y de juego
│   └── CincuentazoApp.java # crea la ventana principal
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
