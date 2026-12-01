package cl.uchile.dcc
package entities

import actions.{Action, Target}
import actions.actionlist.{Attack, Move, Thunder}
import gamemap.Panel
import exceptions.InvalidActionException

/** Implementación base compartida por personajes y enemigos.
 *
 * Administra la vida, la defensa, el panel actual y el comportamiento común de recibir
 * ataques y truenos. El máximo de barra de acción por defecto es el peso de la entidad.
 *
 * @param name nombre que identifica a la entidad
 * @param maxHp puntos de vida máximos
 * @param initialDefense defensa inicial
 * @param weight peso de la entidad
 */
abstract class AbsEntity(val name: String, val maxHp: Int, initialDefense: Int, val weight: Int) extends Entity {
  private var currentHp: Int = maxHp
  private var currentDefense: Int = initialDefense
  private var panel: Option[Panel] = None

  /** Puntos de vida actuales. */
  def hp: Int = currentHp

  /** Defensa actual. */
  def defense: Int = currentDefense

  /** Máximo de la barra de acción; por defecto es el peso de la entidad. */
  def maxActionBar: Int = weight

  /** Indica si la entidad sigue con vida. */
  def isAlive: Boolean = currentHp > 0

  /** Panel en el que se encuentra la entidad, si está ubicada en el mapa. */
  def currentPanel: Option[Panel] = panel

  /** Reduce la vida en `amount`, sin bajar de cero.
   *
   * Si la entidad estaba viva y este daño la derrota, avisa a sus observadores.
   *
   * @param amount cantidad de daño recibido
   */
  def takeDamage(amount: Int): Unit = {
    val wasAlive = isAlive
    currentHp = math.max(0, currentHp - amount)
    if (wasAlive && !isAlive) notifyObservers(observer => observer.unitDefeated(this))
  }

  /** Restaura vida sin superar `maxHp`.
   *
   * @param amount cantidad de vida curada
   */
  def heal(amount: Int): Unit = {
    currentHp = math.min(maxHp, currentHp + amount)
  }

  /** Aumenta la defensa en `percent` por ciento de su valor actual.
   *
   * @param percent porcentaje de aumento
   */
  def increaseDefense(percent: Int): Unit = {
    currentDefense = currentDefense + currentDefense * percent / 100
  }

  /** Ubica la entidad en `newPanel`.
   *
   * @param newPanel panel de destino
   */
  def placeAt(newPanel: Panel): Unit = {
    panel = Some(newPanel)
  }

  /** Ejecuta una acción si la entidad sigue con vida.
   *
   * @param action acción que se ejecuta
   * @param target objetivo de la acción
   * @return `true` si la acción se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si la entidad está derrotada
   */
  override def doAction(action: Action, target: Target): Boolean = {
    if (!isAlive) {
      throw new InvalidActionException(
        s"$name no puede realizar la acción '${action.name}': sus puntos de vida son $hp y deben ser positivos"
      )
    }
    super.doAction(action, target)
  }

  /** Delega el movimiento en el panel objetivo.
   *
   * @param action acción de movimiento
   * @param target panel de destino
   * @return `true` si el movimiento se aplicó
   */
  override def performMove(action: Move, target: Target): Boolean = target.receiveMove(action, this)

  /** Verifica que la entidad pueda recibir una acción.
   *
   * @param action acción que se intenta recibir
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si la entidad está derrotada
   */
  protected def canReceive(action: Action): Unit = {
    if (!isAlive) {
      throw new InvalidActionException(
        s"$name no puede recibir la acción '${action.name}': está derrotada (sus puntos de vida son $hp)"
      )
    }
  }

  /** Recibe un ataque y aplica el daño descontando la defensa.
   *
   * @param action acción de ataque recibida
   * @param power poder de ataque antes de la defensa
   * @return `true` si el ataque se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si la entidad está derrotada
   */
  override def receiveAttack(action: Attack, power: Int): Boolean = {
    canReceive(action)
    takeDamage(math.max(0, power - defense))
    true
  }

  /** Recibe un trueno; este daño ignora la defensa.
   *
   * @param action acción de trueno recibida
   * @param damage daño mágico del hechizo
   * @return `true` si el hechizo se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si la entidad está derrotada
   */
  override def receiveThunder(action: Thunder, damage: Int): Boolean = {
    canReceive(action)
    takeDamage(damage)
    true
  }
}