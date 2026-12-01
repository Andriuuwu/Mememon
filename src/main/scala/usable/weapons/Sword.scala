package cl.uchile.dcc
package usable.weapons

import entities.GameCharacter
import usable.AbsWeapon

/** Arma de tipo espada.
 *
 * @param name nombre del arma
 * @param attackPoints puntos de ataque
 * @param weight peso del arma
 * @param owner personaje dueño del arma
 */
class Sword(name: String, attackPoints: Int, weight: Int, owner: GameCharacter)
  extends AbsWeapon(name, attackPoints, weight, owner) {

  /** Indica si `character` puede equipar esta espada.
   *
   * @param character personaje consultado
   * @return `true` si el personaje puede equiparla
   */
  def isEquippableBy(character: GameCharacter): Boolean = character.canEquip(this)
}