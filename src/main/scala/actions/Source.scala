package cl.uchile.dcc
package actions

import actions.actionlist.{Attack, ConsumePotion, EquipWeapon, Heal, Meteor, Move, Purify, Thunder}

/** Contrato de toda entidad que puede ejecutar acciones.
 *
 * Una fuente conoce su nombre, las acciones que puede realizar y delega cada tipo de acción
 * en un método `perform`. Por defecto todas las acciones están deshabilitadas; cada entidad
 * habilita las que le corresponden.
 */
trait Source {
  /** Nombre de la entidad que ejecuta la acción. */
  val name: String

  /** Acciones que la entidad puede ejecutar actualmente. */
  def actions: List[Action]

  /** Busca una acción por su nombre dentro de `actions`.
   *
   * @param id nombre de la acción buscada
   * @return la acción encontrada, o `None` si no existe
   */
  def findAction(id: String): Option[Action] = actions.find(_.name == id)

  /** Cede el control a la acción para que se ejecute desde esta fuente.
   *
   * @param action acción que se ejecuta
   * @param target objetivo de la acción
   * @return `true` si la acción se aplicó; `false` en caso contrario
   */
  def doAction(action: Action, target: Target): Boolean = action.executeFrom(this, target)

  /** Ejecuta una acción de ataque. Por defecto no está permitida.
   *
   * @param action acción de ataque
   * @param target objetivo del ataque
   * @return `false` por defecto
   */
  def performAttack(action: Attack, target: Target): Boolean = false

  /** Ejecuta una acción de movimiento. Por defecto no está permitida.
   *
   * @param action acción de movimiento
   * @param target panel de destino
   * @return `false` por defecto
   */
  def performMove(action: Move, target: Target): Boolean = false

  /** Ejecuta una acción de equipar arma. Por defecto no está permitida.
   *
   * @param action acción de equipar
   * @param target personaje que recibe el arma
   * @return `false` por defecto
   */
  def performEquip(action: EquipWeapon, target: Target): Boolean = false

  /** Ejecuta una acción de consumir poción. Por defecto no está permitida.
   *
   * @param action acción de consumo
   * @param target personaje que recibe la poción
   * @return `false` por defecto
   */
  def performConsume(action: ConsumePotion, target: Target): Boolean = false

  /** Ejecuta una acción de trueno. Por defecto no está permitida.
   *
   * @param action acción de trueno
   * @param target objetivo del hechizo
   * @return `false` por defecto
   */
  def performThunder(action: Thunder, target: Target): Boolean = false

  /** Ejecuta una acción de meteorito. Por defecto no está permitida.
   *
   * @param action acción de meteorito
   * @param target objetivo del hechizo
   * @return `false` por defecto
   */
  def performMeteor(action: Meteor, target: Target): Boolean = false

  /** Ejecuta una acción de curación. Por defecto no está permitida.
   *
   * @param action acción de curación
   * @param target objetivo de la curación
   * @return `false` por defecto
   */
  def performHeal(action: Heal, target: Target): Boolean = false

  /** Ejecuta una acción de purificación. Por defecto no está permitida.
   *
   * @param action acción de purificación
   * @param target objetivo de la purificación
   * @return `false` por defecto
   */
  def performPurify(action: Purify, target: Target): Boolean = false
}