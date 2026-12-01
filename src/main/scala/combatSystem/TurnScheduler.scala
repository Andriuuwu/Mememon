package cl.uchile.dcc
package combatSystem

import entities.Entity

/** Administra las barras de acción de todas las unidades del juego y decide cuál actúa.
 *
 * Cada unidad registrada comienza con su barra vacía. En cada actualización se suma la misma
 * cantidad a todas las barras y una unidad queda lista cuando su barra alcanza el máximo que
 * ella misma define. Las unidades listas se atienden según su excedente decreciente: mientras
 * más haya superado su barra, antes actúa. Si dos unidades empatan en excedente, el orden se
 * decide por nombre para que el turno sea determinista.
 */
class TurnScheduler {
  private var actionBars: Map[Entity, Int] = Map.empty

  /** Registra `unit` con su barra de acción en cero.
   *
   * @param unit la unidad que se registra
   */
  def addUnit(unit: Entity): Unit =
    actionBars = actionBars.updated(unit, 0)

  /** Elimina `unit` del programador de turnos.
   *
   * @param unit la unidad que se elimina
   */
  def removeUnit(unit: Entity): Unit =
    actionBars = actionBars.removed(unit)

  /** Retorna la barra de acción actual de `unit`, o 0 si no está registrada.
   *
   * @param unit la unidad consultada
   * @return el valor actual de su barra de acción
   */
  def getActionBar(unit: Entity): Int =
    actionBars.getOrElse(unit, 0)

  /** Retorna el máximo de la barra de acción de `unit`.
   *
   * @param unit la unidad consultada
   * @return el máximo de barra definido por la unidad
   */
  def getMaxActionBar(unit: Entity): Int = unit.maxActionBar

  /** Retorna el máximo de la barra de acción de cada unidad registrada.
   *
   * @return un mapa desde cada unidad registrada hasta su máximo de barra
   */
  def getMaxActionBars: Map[Entity, Int] =
    actionBars.keys.map(unit => unit -> unit.maxActionBar).toMap

  /** Retorna la barra de acción actual de cada unidad registrada.
   *
   * @return un mapa desde cada unidad registrada hasta su barra actual
   */
  def getActionBars: Map[Entity, Int] = actionBars

  /** Reinicia a cero la barra de acción de `unit`.
   *
   * @param unit la unidad cuya barra se reinicia
   */
  def resetActionBar(unit: Entity): Unit =
    actionBars = actionBars.updated(unit, 0)

  /** Reinicia la barra de acción de todas las unidades registradas. */
  def resetAllActionBars(): Unit =
    actionBars.keys.foreach(resetActionBar)

  /** Suma `amount` a la barra de acción de todas las unidades registradas.
   *
   * @param amount la cantidad que se suma a cada barra
   */
  def updateActionBars(amount: Int): Unit =
    actionBars = actionBars.map { case (unit, bar) => unit -> (bar + amount) }

  /** Retorna las unidades que completaron su barra, ordenadas por excedente decreciente.
   *
   * Si dos unidades tienen el mismo excedente, se ordenan por nombre para que el turno sea
   * determinista.
   */
  def readyUnits: List[Entity] =
    actionBars.toList
      .filter { case (unit, bar) => bar >= unit.maxActionBar }
      .sortBy { case (unit, bar) => (-(bar - unit.maxActionBar), unit.name) }
      .map(_._1)

  /** Retorna la unidad a la que le corresponde actuar, si existe alguna. */
  def getCurrentTurn: Option[Entity] = readyUnits.headOption
}