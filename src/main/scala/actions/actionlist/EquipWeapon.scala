package cl.uchile.dcc
package actions.actionlist

import actions.{AbsAction, Source, Target}
import usable.Weapon

/** Acción de equipar un arma.
 *
 * Delega la ejecución en `Source.performEquip`.
 *
 * @param name nombre que identifica a la acción
 * @param weapon arma que se intenta equipar
 */
class EquipWeapon(name: String, val weapon: Weapon) extends AbsAction(name) {
  /** Ejecuta la acción de equipar desde `source` sobre `target`.
   *
   * @param source personaje que intenta equipar el arma
   * @param target personaje que recibe el arma
   * @return `true` si el arma se equipó
   */
  def executeFrom(source: Source, target: Target): Boolean = source.performEquip(this, target)
}