package cl.uchile.dcc
package entities.characters

import entities.AbsGameCharacter
import usable.weapons.{Bow, Sword, Wand}

/** Personaje de tipo arquero.
 *
 * Puede equipar espadas, arcos y varitas.
 *
 * @param name nombre que identifica al arquero
 * @param hp puntos de vida máximos
 * @param defense defensa inicial
 * @param weight peso del personaje
 */
class Archer(name: String, hp: Int, defense: Int, weight: Int)
  extends AbsGameCharacter(name, hp, defense, weight) {

  /** Un arquero puede equipar espadas.
   *
   * @param weapon espada consultada
   * @return `true`
   */
  override def canEquip(weapon: Sword): Boolean = true

  /** Un arquero puede equipar arcos.
   *
   * @param weapon arco consultado
   * @return `true`
   */
  override def canEquip(weapon: Bow): Boolean = true

  /** Un arquero puede equipar varitas.
   *
   * @param weapon varita consultada
   * @return `true`
   */
  override def canEquip(weapon: Wand): Boolean = true
}