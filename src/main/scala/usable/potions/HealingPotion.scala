package cl.uchile.dcc
package usable.potions

import entities.GameCharacter
import usable.AbsPotion

/** Poción que restaura vida.
 *
 * @param name nombre de la poción
 */
class HealingPotion(name: String) extends AbsPotion(name) {
  /** Cura al personaje en un 20% de su vida máxima.
   *
   * @param character personaje que recibe la curación
   * @return `true`
   */
  def applyTo(character: GameCharacter): Boolean = {
    character.heal(character.maxHp * 20 / 100)
    true
  }
}