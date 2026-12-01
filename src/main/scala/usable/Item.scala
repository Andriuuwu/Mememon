package cl.uchile.dcc
package usable

import actions.{Action, Target}

/** Contrato de un objeto utilizable del juego, ya sea un arma o una poción.
 *
 * Todo utilizable tiene un nombre, sabe convertirse en la acción que lo usa y es un objetivo
 * válido para las acciones. Por defecto no tiene efecto al recibirlas; Curación y Purificación
 * lanzan `InvalidActionException`, porque solo personajes y enemigos pueden recibirlas.
 */
trait Item extends Target {
  /** Nombre del objeto. */
  val name: String

  /** Acción que representa usar este objeto. */
  def asAction: Action
}