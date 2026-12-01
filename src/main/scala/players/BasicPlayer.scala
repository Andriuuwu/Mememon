package cl.uchile.dcc
package players

import entities.Entity
import scala.collection.mutable.ArrayBuffer

/** Jugador básico de la partida.
 *
 * Al crearse, se registra como observador de cada una de sus unidades. Cuando una de ellas es
 * derrotada, revisa si todas lo están y, de ser así, se marca como derrotado y lo notifica una
 * única vez a sus observadores.
 *
 * @param unitList unidades que pertenecen al jugador
 * @param isDefeated indica si el jugador ya fue derrotado
 */
class BasicPlayer(val unitList: ArrayBuffer[Entity], var isDefeated: Boolean = false) extends Player {
  unitList.foreach(unit => unit.addObserver(this))

  /** Reacciona a la derrota de `unit`.
   *
   * @param unit unidad derrotada
   */
  override def unitDefeated(unit: Entity): Unit = {
    if (!isDefeated && unitList.forall(member => !member.isAlive)) {
      isDefeated = true
      notifyObservers(observer => observer.playerDefeated(this))
    }
  }
}