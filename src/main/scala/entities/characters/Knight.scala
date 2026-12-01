package cl.uchile.dcc
package entities.characters

import entities.AbsGameCharacter
import usable.weapons.{Bow, Dagger, Sword}

/** Personaje de tipo caballero.
 *
 * Puede equipar espadas, dagas y arcos.
 *
 * @param name nombre que identifica al caballero
 * @param hp puntos de vida máximos
 * @param defense defensa inicial
 * @param weight peso del personaje
 */
class Knight(name: String, hp: Int, defense: Int, weight: Int)
  extends AbsGameCharacter(name, hp, defense, weight) {

  /** Un caballero puede equipar espadas.
   *
   * @param weapon espada consultada
   * @return `true`
   */
  override def canEquip(weapon: Sword): Boolean = true

  /** Un caballero puede equipar dagas.
   *
   * @param weapon daga consultada
   * @return `true`
   */
  override def canEquip(weapon: Dagger): Boolean = true

  /** Un caballero puede equipar arcos.
   *
   * @param weapon arco consultado
   * @return `true`
   */
  override def canEquip(weapon: Bow): Boolean = true
}