package cl.uchile.dcc
package usable

import actions.Action
import actions.actionlist.EquipWeapon
import entities.GameCharacter

/** Contrato de un utilizable de tipo arma. */
trait Weapon extends Item {
  /** Puntos de ataque del arma. */
  val attackPoints: Int

  /** Peso del arma; influye en la barra de acción de su portador. */
  val weight: Int

  /** Personaje dueño del arma. */
  val owner: GameCharacter

  /** Poder mágico del arma, si es mágica.
   *
   * @return `Some` con el poder mágico, o `None` si no es mágica
   */
  def magicPower: Option[Int]

  /** Indica si `character` puede equipar esta arma.
   *
   * @param character personaje consultado
   * @return `true` si el personaje puede equiparla
   */
  def isEquippableBy(character: GameCharacter): Boolean

  /** Acción de equipar esta arma.
   *
   * @return una acción `EquipWeapon` asociada a esta arma
   */
  def asAction: Action = new EquipWeapon("Equip " + name, this)
}