package cl.uchile.dcc
package entities.characters

import entities.AbsGameCharacter
import usable.weapons.{Dagger, Sword}

/** Personaje de tipo ladrón.
 *
 * Puede equipar espadas y dagas.
 *
 * @param name nombre que identifica al ladrón
 * @param hp puntos de vida máximos
 * @param defense defensa inicial
 * @param weight peso del personaje
 */
class Thief(name: String, hp: Int, defense: Int, weight: Int)
  extends AbsGameCharacter(name, hp, defense, weight) {

  /** Un ladrón puede equipar espadas.
   *
   * @param weapon espada consultada
   * @return `true`
   */
  override def canEquip(weapon: Sword): Boolean = true

  /** Un ladrón puede equipar dagas.
   *
   * @param weapon daga consultada
   * @return `true`
   */
  override def canEquip(weapon: Dagger): Boolean = true
}