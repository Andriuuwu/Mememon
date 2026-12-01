package cl.uchile.dcc
package usable.potions

import entities.GameCharacter
import usable.AbsPotion

/** Poción que potencia el próximo hechizo.
 *
 * @param name nombre de la poción
 */
class MagicStrengthPotion(name: String) extends AbsPotion(name) {
  /** Activa el potenciador del próximo hechizo del personaje.
   *
   * @param character personaje que recibe el efecto
   * @return `true` si el potenciador quedó activo
   */
  def applyTo(character: GameCharacter): Boolean = character.boostNextSpell()
}