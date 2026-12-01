package cl.uchile.dcc
package actions

/** Clase base de todas las acciones del juego.
 *
 * Aporta el nombre que identifica a la acción. Cada subclase define cómo se ejecuta
 * mediante `Action.executeFrom`.
 *
 * @param name nombre que identifica a la acción
 */
abstract class AbsAction(val name: String) extends Action {}