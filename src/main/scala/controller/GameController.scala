package cl.uchile.dcc
package controller

import actions.{Action, Target}
import combatSystem.TurnScheduler
import entities.Entity
import factory.{CharacterFactory, EnemyFactory}
import observer.PlayerObserver
import players.{BasicPlayer, Player}
import scala.collection.mutable.ArrayBuffer
import exceptions.InvalidActionException

/** Controlador principal del juego.
 *
 * Administra las unidades de la partida, el turno actual y la ejecución de acciones.
 * Cuando una acción incumple una restricción, guarda el motivo en `lastError` y no
 * cambia el turno.
 *
 * Observa a los grupos (`Player`) registrados: cuando uno de ellos es derrotado, el juego
 * termina, lo que se informa en `isGameOver` y `gameOverMessage`. Desde ese momento no hay
 * más turnos y se rechaza cualquier acción.
 *
 * @param barIncrement cantidad que se suma a la barra de acción de cada unidad en
 *        cada avance de turno
 * @throws java.lang.IllegalArgumentException si `barIncrement` no es positivo
 */
class GameController(barIncrement: Int = 10) extends PlayerObserver {
  require(barIncrement > 0)

  private var scheduler: TurnScheduler = new TurnScheduler
  private val units: ArrayBuffer[Entity] = ArrayBuffer()
  private val players: ArrayBuffer[Player] = ArrayBuffer()
  private var current: Option[Entity] = None
  private var error: Option[String] = None
  private var finalMessage: Option[String] = None

  /** Unidad a la que le corresponde actuar, si existe. */
  def currentUnit: Option[Entity] = current

  /** Unidades que siguen en juego. */
  def unitsInGame: List[Entity] = units.toList

  /** Motivo del último fallo, si la última acción ejecutada incumplió una restricción. */
  def lastError: Option[String] = error

  /** Indica si el juego terminó porque uno de los grupos fue derrotado. */
  def isGameOver: Boolean = finalMessage.isDefined

  /** Mensaje de fin de juego, si el juego terminó. */
  def gameOverMessage: Option[String] = finalMessage

  /** Agrega `unit` a la partida y al programador de turnos.
   *
   * @param unit unidad que se agrega
   */
  def addUnit(unit: Entity): Unit = {
    units += unit
    scheduler.addUnit(unit)
  }

  /** Agrega un grupo a la partida: suma sus unidades y pasa a observarlo.
   *
   * Los grupos se numeran según el orden en que se agregan, partiendo en 1.
   *
   * @param player grupo que se agrega
   */
  def addPlayer(player: Player): Unit = {
    players += player
    player.unitList.foreach(unit => addUnit(unit))
    player.addObserver(this)
  }

  /** Inicializa una partida nueva: genera los dos bandos con las fábricas recibidas.
   *
   * Primero reinicia la partida. Luego crea `unitsPerSide` personajes y `unitsPerSide` enemigos, los
   * agrupa en dos `Player` y los agrega con `addPlayer`. El bando de personajes queda como el
   * jugador 1 y el de enemigos como el jugador 2.
   *
   * @param characterFactory fábrica con la que se crean los personajes del primer bando
   * @param enemyFactory fábrica con la que se crean los enemigos del segundo bando
   * @param unitsPerSide cantidad de unidades de cada bando
   * @throws java.lang.IllegalArgumentException si `unitsPerSide` no es positivo
   */
  def initGame(characterFactory: CharacterFactory, enemyFactory: EnemyFactory, unitsPerSide: Int = 3): Unit = {
    require(unitsPerSide > 0)
    reset()
    val characters = ArrayBuffer.fill[Entity](unitsPerSide)(characterFactory.createCharacter())
    val enemies = ArrayBuffer.fill[Entity](unitsPerSide)(enemyFactory.createEnemy())
    addPlayer(new BasicPlayer(characters))
    addPlayer(new BasicPlayer(enemies))
  }

  /** Recibe el aviso de que un grupo fue derrotado y registra el fin del juego.
   *
   * Si el juego ya había terminado, conserva el primer mensaje.
   *
   * @param player grupo derrotado
   */
  override def playerDefeated(player: Player): Unit = {
    if (!isGameOver) {
      finalMessage = Some(s"Fin del juego: el jugador ${players.indexOf(player) + 1} fue derrotado")
    }
  }

  /** Avanza las barras de acción hasta que haya una unidad lista y retorna el turno.
   *
   * @return la unidad a la que le corresponde actuar, o `None` si no quedan unidades o el
   *         juego terminó
   */
  def nextTurn(): Option[Entity] = {
    if (units.isEmpty || isGameOver) current = None
    else {
      while (scheduler.getCurrentTurn.isEmpty) scheduler.updateActionBars(barIncrement)
      current = scheduler.getCurrentTurn
    }
    current
  }

  /** Retorna las acciones disponibles de `unit`.
   *
   * @param unit unidad consultada
   * @return la lista de acciones que puede ejecutar
   */
  def availableActions(unit: Entity): List[Action] = unit.actions

  /** Ejecuta `action` de `unit` sobre `target`.
   *
   * Si el juego ya terminó, rechaza la acción. Solo la unidad con el turno actual puede actuar.
   * Si la acción incumple una restricción, se guarda el motivo en `lastError`, se retorna
   * `false` y el turno no cambia. Si la acción derrota a un grupo completo, se aplica con
   * normalidad y el fin del juego queda informado en `gameOverMessage`.
   *
   * @param unit unidad que ejecuta la acción
   * @param action acción que se ejecuta
   * @param target objetivo de la acción
   * @return `true` si la acción se aplicó; `false` en caso contrario
   */
  def executeAction(unit: Entity, action: Action, target: Target): Boolean = {
    error = None
    if (isGameOver) {
      error = Some("No se puede ejecutar la acción: el juego ya terminó")
      false
    } else if (!current.contains(unit)) false
    else {
      val success =
        try unit.doAction(action, target)
        catch {
          case e: InvalidActionException =>
            error = Some(e.getMessage)
            false
        }
      if (success) finishTurn(unit)
      success
    }
  }

  /** Reinicia la partida, dejándola sin unidades, sin grupos, sin turno, sin último error y sin
   * fin de juego.
   */
  def reset(): Unit = {
    scheduler = new TurnScheduler
    units.clear()
    players.clear()
    current = None
    error = None
    finalMessage = None
  }

  /** Finaliza el turno de `unit`, elimina las unidades derrotadas y avanza al siguiente turno.
   *
   * @param unit unidad que acaba de actuar
   */
  private def finishTurn(unit: Entity): Unit = {
    scheduler.resetActionBar(unit)
    units.filterNot(_.isAlive).toList.foreach(defeated => removeUnit(defeated))
    nextTurn()
  }

  /** Elimina `unit` de la partida, del programador y de su panel.
   *
   * @param unit unidad que se elimina
   */
  private def removeUnit(unit: Entity): Unit = {
    units -= unit
    scheduler.removeUnit(unit)
    unit.currentPanel.foreach(panel => panel.removeEntity(unit))
  }
}