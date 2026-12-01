package cl.uchile.dcc
package exceptions

/** Excepción que se lanza cuando una acción incumple una restricción del juego.
 *
 * @param message descripción del motivo por el que la acción no es válida
 */
class InvalidActionException(message: String) extends RuntimeException(message)