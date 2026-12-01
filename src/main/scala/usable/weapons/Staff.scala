package cl.uchile.dcc
package usable.weapons

import entities.GameCharacter
import usable.AbsMagicWeapon

/** Arma mágica de tipo bastón.
 *
 * @param name nombre del arma
 * @param attackPoints puntos de ataque físico
 * @param weight peso del arma
 * @param owner personaje dueño del arma
 * @param magicAttackPoints puntos de ataque mágico
 */
class Staff(name: String, attackPoints: Int, weight: Int, owner: GameCharacter, magicAttackPoints: Int)
  extends AbsMagicWeapon(name, attackPoints, weight, owner, magicAttackPoints) {

  /** Indica si `character` puede equipar este bastón.
   *
   * @param character personaje consultado
   * @return `true` si el personaje puede equiparlo
   */
  def isEquippableBy(character: GameCharacter): Boolean = character.canEquip(this)
}