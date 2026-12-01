package cl.uchile.dcc
package usable.potions

import entities.GameCharacter
import usable.AbsPotion

/** Poción que restaura maná.
 *
 * @param name nombre de la poción
 */
class ManaPotion(name: String) extends AbsPotion(name) {
  /** Restaura un 30% del maná máximo del personaje.
   *
   * @param character personaje que recibe el efecto
   * @return `true` si el maná se restauró
   */
  def applyTo(character: GameCharacter): Boolean = character.restoreMana(30)
}