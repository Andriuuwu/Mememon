package cl.uchile.dcc
package usable.weapons

import entities.GameCharacter
import usable.AbsMagicWeapon

/** Arma mágica de tipo varita.
 *
 * @param name nombre del arma
 * @param attackPoints puntos de ataque físico
 * @param weight peso del arma
 * @param owner personaje dueño del arma
 * @param magicAttackPoints puntos de ataque mágico
 */
class Wand(name: String, attackPoints: Int, weight: Int, owner: GameCharacter, magicAttackPoints: Int)
  extends AbsMagicWeapon(name, attackPoints, weight, owner, magicAttackPoints) {

  /** Indica si `character` puede equipar esta varita.
   *
   * @param character personaje consultado
   * @return `true` si el personaje puede equiparla
   */
  def isEquippableBy(character: GameCharacter): Boolean = character.canEquip(this)
}