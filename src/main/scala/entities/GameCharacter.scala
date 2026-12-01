package cl.uchile.dcc
package entities

import usable.Weapon
import usable.weapons.{Bow, Dagger, Staff, Sword, Wand}
import usable.Item
import scala.collection.mutable.ArrayBuffer

/** Contrato de una entidad de tipo personaje.
 *
 * Además de lo común a toda entidad, un personaje tiene un inventario de utilizables,
 * un slot de arma y la capacidad de indicar qué tipos de arma puede equipar.
 */
trait GameCharacter extends Entity {
  /** Inventario de armas y pociones que posee el personaje. */
  val inventory: ArrayBuffer[Item]

  /** Arma equipada actualmente, si existe. */
  def equippedWeapon: Option[Weapon]

  /** Equipa `weapon`, retirándola del inventario y devolviendo la anterior. */
  def equip(weapon: Weapon): Unit

  /** Desequipa el arma actual, devolviéndola al inventario. Si no hay arma equipada, no hace nada. */
  def unequip(): Unit

  /** Restaura maná en un porcentaje del máximo. Por defecto no aplica a personajes no mágicos.
   *
   * @param percent porcentaje de maná restaurado
   * @return `false` por defecto
   */
  def restoreMana(percent: Int): Boolean

  /** Potencia el próximo hechizo lanzado. Por defecto no aplica a personajes no mágicos.
   *
   * @return `false` por defecto
   */
  def boostNextSpell(): Boolean

  /** Indica si el personaje puede equipar una espada.
   *
   * @param weapon espada consultada
   * @return `false` por defecto
   */
  def canEquip(weapon: Sword): Boolean

  /** Indica si el personaje puede equipar una daga.
   *
   * @param weapon daga consultada
   * @return `false` por defecto
   */
  def canEquip(weapon: Dagger): Boolean

  /** Indica si el personaje puede equipar un arco.
   *
   * @param weapon arco consultado
   * @return `false` por defecto
   */
  def canEquip(weapon: Bow): Boolean

  /** Indica si el personaje puede equipar una varita.
   *
   * @param weapon varita consultada
   * @return `false` por defecto
   */
  def canEquip(weapon: Wand): Boolean

  /** Indica si el personaje puede equipar un bastón.
   *
   * @param weapon bastón consultado
   * @return `false` por defecto
   */
  def canEquip(weapon: Staff): Boolean
}