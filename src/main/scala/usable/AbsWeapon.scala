package cl.uchile.dcc
package usable

import entities.GameCharacter

/** Implementación base de un arma no mágica.
 *
 * @param name nombre del arma
 * @param attackPoints puntos de ataque del arma
 * @param weight peso del arma
 * @param owner personaje dueño del arma
 */
abstract class AbsWeapon(val name: String, val attackPoints: Int, val weight: Int, val owner: GameCharacter)
  extends Weapon {

  /** Un arma no mágica no tiene poder mágico.
   *
   * @return `None`
   */
  def magicPower: Option[Int] = None
}