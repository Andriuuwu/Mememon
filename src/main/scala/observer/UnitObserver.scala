package cl.uchile.dcc
package observer

import entities.Entity

/** Observador de unidades: se entera cuando una unidad es derrotada. */
trait UnitObserver {
  /** Aviso de que `unit` fue derrotada.
   *
   * @param unit unidad derrotada
   */
  def unitDefeated(unit: Entity): Unit
}