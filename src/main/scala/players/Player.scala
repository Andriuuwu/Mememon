package cl.uchile.dcc
package players

import entities.Entity
import observer.{Observable, PlayerObserver, UnitObserver}
import scala.collection.mutable.ArrayBuffer

/** Contrato de un jugador de la partida.
 *
 * Un jugador administra sus unidades y conoce si fue derrotado. Observa a sus unidades para
 * enterarse de sus derrotas y es observable: avisa a sus observadores cuando todas sus
 * unidades han sido derrotadas.
 */
trait Player extends Observable[PlayerObserver] with UnitObserver {
  /** Unidades que pertenecen al jugador. */
  val unitList: ArrayBuffer[Entity]

  /** Indica si el jugador fue derrotado. */
  var isDefeated: Boolean
}