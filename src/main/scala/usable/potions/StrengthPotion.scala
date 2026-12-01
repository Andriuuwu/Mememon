package cl.uchile.dcc
package usable.potions

import entities.GameCharacter
import usable.AbsPotion

/** Poción que aumenta la defensa.
 *
 * @param name nombre de la poción
 */
class StrengthPotion(name: String) extends AbsPotion(name) {
  /** Aumenta la defensa del personaje en un 15%.
   *
   * @param character personaje que recibe el efecto
   * @return `true`
   */
  def applyTo(character: GameCharacter): Boolean = {
    character.increaseDefense(15)
    true
  }
}