package cl.uchile.dcc
package actions

import actions.actionlist.{Attack, ConsumePotion, EquipWeapon, Heal, Meteor, Move, Purify, Thunder}
import entities.Entity
import exceptions.InvalidActionException

/** Contrato de toda entidad o panel que puede recibir acciones.
 *
 * Cada método `receive` corresponde a una acción concreta. Por defecto las acciones no tienen
 * efecto; cada objetivo habilita las que puede recibir.
 */
trait Target {
  /** Recibe un ataque.
   *
   * @param action acción de ataque recibida
   * @param power poder de ataque antes de aplicar la defensa
   * @return `false` por defecto
   */
  def receiveAttack(action: Attack, power: Int): Boolean = false

  /** Recibe un movimiento desde otro panel.
   *
   * @param action acción de movimiento recibida
   * @param mover entidad que se mueve
   * @return `false` por defecto
   */
  def receiveMove(action: Move, mover: Entity): Boolean = false

  /** Recibe una acción de equipar un arma.
   *
   * @param action acción de equipar
   * @return `false` por defecto
   */
  def receiveEquip(action: EquipWeapon): Boolean = false

  /** Recibe una acción de consumir una poción.
   *
   * @param action acción de consumo
   * @return `false` por defecto
   */
  def receiveConsume(action: ConsumePotion): Boolean = false

  /** Recibe un trueno.
   *
   * @param action acción de trueno recibida
   * @param damage daño mágico del hechizo
   * @return `false` por defecto
   */
  def receiveThunder(action: Thunder, damage: Int): Boolean = false

  /** Recibe un meteorito.
   *
   * @param action acción de meteorito recibida
   * @param damage daño mágico del hechizo
   * @return `false` por defecto
   */
  def receiveMeteor(action: Meteor, damage: Int): Boolean = false

  /** Recibe una curación. Solo los personajes pueden recibirla.
   *
   * @param action acción de curación
   * @param damage poder mágico de la curación
   * @return `true` si la curación se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si el objetivo no es un personaje
   */
  def receiveHeal(action: Heal, damage: Int): Boolean =
    throw new InvalidActionException(
      s"${getClass.getSimpleName} no puede recibir la acción '${action.name}': solo los personajes pueden recibir Curación"
    )

  /** Recibe una purificación. Solo los enemigos pueden recibirla.
   *
   * @param action acción de purificación
   * @param damage poder mágico de la purificación
   * @return `true` si la purificación se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si el objetivo no es un enemigo
   */
  def receivePurify(action: Purify, damage: Int): Boolean =
    throw new InvalidActionException(
      s"${getClass.getSimpleName} no puede recibir la acción '${action.name}': solo los enemigos pueden recibir Purificación"
    )
}