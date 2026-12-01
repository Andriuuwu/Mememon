# Mememon

Motor de un juego de combate por turnos por consola, escrito en **Scala 3**. Un grupo de personajes se enfrenta a un grupo de enemigos sobre un mapa de paneles: cada unidad llena una barra de acción, actúa cuando le toca y puede moverse, atacar, lanzar hechizos, usar pociones o cambiar de arma.

> Este repositorio contiene solo el código del motor y sus tests. La interfaz gráfica que se usó para visualizarlo venía con el enunciado del curso y no se incluye.

## Qué incluye

- **Sistema de turnos con barras de acción** (`TurnScheduler`): cada unidad llena su barra y actúa según su excedente; los empates se resuelven por nombre para que el orden sea determinista.
- **Entidades:** cinco clases de personajes (Caballero, Arquero, Ladrón, Mago Negro y Mago Blanco) y enemigos, con jerarquías de clases abstractas y traits.
- **Armas y pociones:** cada clase solo puede equipar ciertas armas, y solo los magos usan armas y pociones mágicas.
- **Acciones como objetos:** Ataque, Movimiento, Equipar arma, Consumir poción, Curación, Purificación, Rayo y Meteorito.
- **Mapa de paneles:** paneles conectados por direcciones (norte, sur, este y oeste); las unidades solo se mueven a paneles vecinos y Meteorito afecta a todas las unidades de un panel.
- **Patrón Observer:** el controlador observa a los jugadores y a sus unidades para detectar el fin de la partida.
- **Patrón Factory Method:** fábricas aleatorias de personajes, enemigos y utilizables.
- **Manejo de errores:** las acciones inválidas lanzan una `InvalidActionException` y no cambian el estado del juego.
- **Tests y documentación:** más de 170 tests unitarios y Scaladoc en las clases y métodos principales.

## Tecnologías

- **Scala 3** y **sbt**
- **MUnit** para los tests

## Estructura del proyecto

```
src/main/scala/
  actions/        # Contrato de acciones (Action, Source, Target) y sus implementaciones
  combatSystem/   # TurnScheduler: barras de acción y orden de turnos
  controller/     # GameController: flujo de la partida
  entities/       # Personajes, enemigos y magos (traits, clases abstractas y concretas)
  usable/         # Armas y pociones
  gamemap/        # Paneles y direcciones
  observer/       # Patrón Observer
  factory/        # Patrón Factory Method
  players/        # Jugadores
  exceptions/     # InvalidActionException
src/test/scala/   # Tests unitarios, organizados igual que el código principal
build.sbt         # Configuración del proyecto
```

## Decisiones de diseño

- **Dependencia de abstracciones:** el controlador y las fábricas usan traits (`Entity`, `Action`, `Target`, `CharacterFactory`, etc.), no clases concretas.
- **Acciones con origen y objetivo:** cada acción conoce a quien la ejecuta (`Source`) y a quien la recibe (`Target`), y cada tipo de objetivo decide cómo reacciona. Las armas y pociones también son `Target`, y rechazan curación y purificación.
- **Factory Method con aleatoriedad controlada:** cada fábrica recibe un `Random` por constructor, así los tests usan una semilla fija y son reproducibles. Un personaje recibe un arma que pueda equipar (`isEquippableBy`) y dos pociones.
- **Orden de creación:** la fábrica de personajes es cliente de la de utilizables, porque un arma necesita a su dueño desde que se construye.
- **Meteorito seguro:** el panel comprueba que ninguna unidad esté derrotada antes de dañar y, si alguna lo está, lanza una excepción sin afectar a nadie.
- **Desequipar:** `GameCharacter.unequip()` devuelve el arma al inventario y deja el espacio vacío; si no había arma, no hace nada.
- **Inicialización:** `GameController.initGame(characterFactory, enemyFactory, unitsPerSide)` reinicia la partida y crea ambos bandos con las fábricas.

## Tests

```bash
sbt test
```

## Mi aporte y créditos

Proyecto desarrollado de forma individual en el curso Metodologías de Diseño y Programación (Universidad de Chile, 2026): diseño e implementación del motor, patrones Observer y Factory Method, y todos los tests. La interfaz gráfica venía con el enunciado.

## Autor

Andres Donoso — [GitHub](https://github.com/Andriuuwu) · [LinkedIn](https://www.linkedin.com/in/andres-donoso-847304453/)
