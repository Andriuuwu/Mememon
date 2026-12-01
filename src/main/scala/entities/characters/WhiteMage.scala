package cl.uchile.dcc
package entities.characters

import actions.{Action, Target}
import actions.actionlist.{Heal, Purify}
import entities.AbsMagicCharacter
import usable.weapons.{Bow, Staff, Wand}

/** Personaje mágico de tipo mago blanco.
 *
 * Puede equipar arcos, varitas y bastones, y lanza Curación y Purificación.
 *
 * @param name nombre que identifica al mago blanco
 * @param hp puntos de vida máximos
 * @param defense defensa inicial
 * @param weight peso del personaje
 * @param mana maná máximo del personaje
 */
class WhiteMage(name: String, hp: Int, defense: Int, weight: Int, mana: Int)
  extends AbsMagicCharacter(name, hp, defense, weight, mana) {

  /** Acciones disponibles: las heredadas más Curación y Purificación. */
  override def actions: List[Action] = super.actions ++ List(new Heal("Heal"), new Purify("Purify"))

  /** Un mago blanco puede equipar arcos.
   *
   * @param weapon arco consultado
   * @return `true`
   */
  override def canEquip(weapon: Bow): Boolean = true

  /** Un mago blanco puede equipar varitas.
   *
   * @param weapon varita consultada
   * @return `true`
   */
  override def canEquip(weapon: Wand): Boolean = true

  /** Un mago blanco puede equipar bastones.
   *
   * @param weapon bastón consultado
   * @return `true`
   */
  override def canEquip(weapon: Staff): Boolean = true

  /** Lanza Curación sobre `target`, consumiendo 15 de maná.
   *
   * @param action acción de curación
   * @param target personaje que recibe la curación
   * @return `true` si la curación se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si no hay arma mágica equipada o
   *         no hay maná suficiente
   */
  override def performHeal(action: Heal, target: Target): Boolean =
    castSpell(action, 15)(damage => target.receiveHeal(action, damage))

  /** Lanza Purificación sobre `target`, consumiendo 25 de maná.
   *
   * @param action acción de purificación
   * @param target enemigo que recibe la purificación
   * @return `true` si la purificación se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si no hay arma mágica equipada o
   *         no hay maná suficiente
   */
  override def performPurify(action: Purify, target: Target): Boolean =
    castSpell(action, 25)(damage => target.receivePurify(action, damage))
}