package cl.uchile.dcc
package entities

import actions.{Action, Target}
import actions.actionlist.{Attack, ConsumePotion, EquipWeapon, Heal, Move}
import usable.{Item, Weapon}
import usable.weapons.{Bow, Dagger, Staff, Sword, Wand}
import scala.collection.mutable.ArrayBuffer
import exceptions.InvalidActionException

/** Implementación base compartida por todos los personajes.
 *
 * Agrega el inventario, el arma equipada y las acciones de atacar, equipar y consumir
 * pociones. El máximo de barra de acción es el peso del personaje más la mitad del peso
 * del arma equipada.
 *
 * @param name nombre que identifica al personaje
 * @param initialHp puntos de vida máximos
 * @param initialDefense defensa inicial
 * @param initialWeight peso del personaje
 */
abstract class AbsGameCharacter(name: String, initialHp: Int, initialDefense: Int, initialWeight: Int)
  extends AbsEntity(name, initialHp, initialDefense, initialWeight) with GameCharacter {

  private var currentWeapon: Option[Weapon] = None
  val inventory: ArrayBuffer[Item] = ArrayBuffer()

  /** Arma equipada actualmente, si existe. */
  def equippedWeapon: Option[Weapon] = currentWeapon

  /** Máximo de la barra de acción: peso del personaje más la mitad del peso del arma equipada.
   *
   * La división es entera, por lo que un peso impar se trunca (por ejemplo, 15 / 2 = 7).
   */
  override def maxActionBar: Int = weight + currentWeapon.map(_.weight / 2).getOrElse(0)

  /** Acciones disponibles: atacar, moverse y una acción por cada utilizable del inventario. */
  def actions: List[Action] = List(new Attack("Attack"), new Move("Move")) ++ inventory.map(_.asAction).toList

  /** Equipa `newWeapon`: la retira del inventario y devuelve la anterior al inventario.
   *
   * @param newWeapon arma que pasa a estar equipada
   */
  def equip(newWeapon: Weapon): Unit = {
    inventory -= newWeapon
    currentWeapon.foreach(previous => inventory += previous)
    currentWeapon = Some(newWeapon)
  }

  /** Desequipa el arma actual: la devuelve al inventario y deja el slot de arma vacío.
   *
   * Si el personaje no tiene un arma equipada, no hace nada.
   */
  def unequip(): Unit = {
    currentWeapon.foreach(weapon => inventory += weapon)
    currentWeapon = None
  }

  /** Un personaje no mágico no tiene maná; por defecto retorna `false`.
   *
   * @param percent porcentaje de maná que se intentaría restaurar
   * @return `false` por defecto
   */
  def restoreMana(percent: Int): Boolean = false

  /** Un personaje no mágico no potencia hechizos; por defecto retorna `false`.
   *
   * @return `false` por defecto
   */
  def boostNextSpell(): Boolean = false

  /** Por defecto un personaje no puede equipar espadas.
   *
   * @param weapon espada consultada
   * @return `false` por defecto
   */
  def canEquip(weapon: Sword): Boolean = false

  /** Por defecto un personaje no puede equipar dagas.
   *
   * @param weapon daga consultada
   * @return `false` por defecto
   */
  def canEquip(weapon: Dagger): Boolean = false

  /** Por defecto un personaje no puede equipar arcos.
   *
   * @param weapon arco consultado
   * @return `false` por defecto
   */
  def canEquip(weapon: Bow): Boolean = false

  /** Por defecto un personaje no puede equipar varitas.
   *
   * @param weapon varita consultada
   * @return `false` por defecto
   */
  def canEquip(weapon: Wand): Boolean = false

  /** Por defecto un personaje no puede equipar bastones.
   *
   * @param weapon bastón consultado
   * @return `false` por defecto
   */
  def canEquip(weapon: Staff): Boolean = false

  /** Ataca a `target` con el poder del arma equipada.
   *
   * @param action acción de ataque
   * @param target objetivo del ataque
   * @return `true` si el ataque se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si no hay un arma equipada
   */
  override def performAttack(action: Attack, target: Target): Boolean = currentWeapon match {
    case Some(weapon) => target.receiveAttack(action, weapon.attackPoints)
    case None =>
      throw new InvalidActionException(
        s"$name no puede realizar la acción '${action.name}': no tiene un arma equipada"
      )
  }

  /** Delega la acción de equipar en el objetivo.
   *
   * @param action acción de equipar
   * @param target personaje que recibe el arma
   * @return `true` si el arma se equipó
   */
  override def performEquip(action: EquipWeapon, target: Target): Boolean = target.receiveEquip(action)

  /** Delega la acción de consumir en el objetivo.
   *
   * @param action acción de consumo
   * @param target personaje que recibe la poción
   * @return `true` si la poción se consumió
   */
  override def performConsume(action: ConsumePotion, target: Target): Boolean = target.receiveConsume(action)

  /** Recibe un arma y la equipa si el personaje puede usarla y la tiene en el inventario.
   *
   * @param action acción de equipar con el arma solicitada
   * @return `true` si el arma se equipó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si la entidad está derrotada o el
   *         tipo de arma no está permitido para su clase
   */
  override def receiveEquip(action: EquipWeapon): Boolean = {
    canReceive(action)
    val weapon = action.weapon
    if (!weapon.isEquippableBy(this)) {
      throw new InvalidActionException(
        s"$name (${getClass.getSimpleName}) no puede equipar '${weapon.name}' (${weapon.getClass.getSimpleName}): " +
          "ese tipo de arma no está permitido para su clase"
      )
    }
    if (inventory.contains(weapon)) {
      equip(weapon)
      true
    } else false
  }

  /** Recibe una poción y la consume si está en el inventario y puede aplicarse.
   *
   * @param action acción de consumo con la poción solicitada
   * @return `true` si la poción se consumió
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si la entidad está derrotada
   */
  override def receiveConsume(action: ConsumePotion): Boolean = {
    canReceive(action)
    if (inventory.contains(action.potion) && action.potion.applyTo(this)) {
      inventory -= action.potion
      true
    } else false
  }

  /** Recibe una curación que restaura un 20% de la vida máxima más un cuarto del poder mágico.
   *
   * @param action acción de curación
   * @param damage poder mágico de la curación
   * @return `true` si la curación se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si la entidad está derrotada
   */
  override def receiveHeal(action: Heal, damage: Int): Boolean = {
    canReceive(action)
    heal(maxHp * 20 / 100 + damage / 4)
    true
  }
}