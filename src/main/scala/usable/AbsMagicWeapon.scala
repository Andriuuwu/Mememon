package cl.uchile.dcc
package usable

import entities.GameCharacter

/** Implementación base de un arma mágica.
 *
 * @param name nombre del arma
 * @param attackPoints puntos de ataque físico
 * @param weight peso del arma
 * @param owner personaje dueño del arma
 * @param magicAttackPoints puntos de ataque mágico
 */
abstract class AbsMagicWeapon(name: String, attackPoints: Int, weight: Int, owner: GameCharacter, val magicAttackPoints: Int)
  extends AbsWeapon(name, attackPoints, weight, owner) with MagicWeapon {

  /** Un arma mágica siempre tiene poder mágico.
   *
   * @return `Some` con sus puntos de ataque mágico
   */
  override def magicPower: Option[Int] = Some(magicAttackPoints)
}