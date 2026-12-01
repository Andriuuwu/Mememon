package cl.uchile.dcc
package entities.characters

import actions.{Action, Target}
import actions.actionlist.{Meteor, Thunder}
import entities.AbsMagicCharacter
import usable.weapons.{Dagger, Staff, Wand}

/** Personaje mágico de tipo mago negro.
 *
 * Puede equipar dagas, varitas y bastones, y lanza los hechizos Trueno y Meteorito.
 *
 * @param name nombre que identifica al mago negro
 * @param hp puntos de vida máximos
 * @param defense defensa inicial
 * @param weight peso del personaje
 * @param mana maná máximo del personaje
 */
class BlackMage(name: String, hp: Int, defense: Int, weight: Int, mana: Int)
  extends AbsMagicCharacter(name, hp, defense, weight, mana) {

  /** Acciones disponibles: las heredadas más Trueno y Meteorito. */
  override def actions: List[Action] = super.actions ++ List(new Thunder("Thunder"), new Meteor("Meteor"))

  /** Un mago negro puede equipar dagas.
   *
   * @param weapon daga consultada
   * @return `true`
   */
  override def canEquip(weapon: Dagger): Boolean = true

  /** Un mago negro puede equipar varitas.
   *
   * @param weapon varita consultada
   * @return `true`
   */
  override def canEquip(weapon: Wand): Boolean = true

  /** Un mago negro puede equipar bastones.
   *
   * @param weapon bastón consultado
   * @return `true`
   */
  override def canEquip(weapon: Staff): Boolean = true

  /** Lanza Trueno sobre `target`, consumiendo 20 de maná.
   *
   * @param action acción de trueno
   * @param target objetivo del hechizo
   * @return `true` si el hechizo se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si no hay arma mágica equipada o
   *         no hay maná suficiente
   */
  override def performThunder(action: Thunder, target: Target): Boolean =
    castSpell(action, 20)(damage => target.receiveThunder(action, damage))

  /** Lanza Meteorito sobre `target`, consumiendo 50 de maná.
   *
   * @param action acción de meteorito
   * @param target objetivo del hechizo
   * @return `true` si el hechizo se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si no hay arma mágica equipada o
   *         no hay maná suficiente
   */
  override def performMeteor(action: Meteor, target: Target): Boolean =
    castSpell(action, 50)(damage => target.receiveMeteor(action, damage))
}