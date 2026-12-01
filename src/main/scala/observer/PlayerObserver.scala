package cl.uchile.dcc
package observer

import players.Player

/** Observador de grupos: se entera cuando un grupo de unidades es derrotado. */
trait PlayerObserver {
  /** Aviso de que `player` quedó sin unidades vivas.
   *
   * @param player grupo derrotado
   */
  def playerDefeated(player: Player): Unit
}