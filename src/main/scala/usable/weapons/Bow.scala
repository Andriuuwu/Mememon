package cl.uchile.dcc
package usable.weapons

import entities.GameCharacter
import usable.AbsWeapon

/** Arma de tipo arco.
 *
 * @param name nombre del arma
 * @param attackPoints puntos de ataque
 * @param weight peso del arma
 * @param owner personaje dueño del arma
 */
class Bow(name: String, attackPoints: Int, weight: Int, owner: GameCharacter)
  extends AbsWeapon(name, attackPoints, weight, owner) {

  /** Indica si `character` puede equipar este arco.
   *
   * @param character personaje consultado
   * @return `true` si el personaje puede equiparlo
   */
  def isEquippableBy(character: GameCharacter): Boolean = character.canEquip(this)
}