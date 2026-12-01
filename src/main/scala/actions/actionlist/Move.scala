package cl.uchile.dcc
package actions.actionlist

import actions.{AbsAction, Source, Target}

/** Acción de movimiento.
 *
 * Delega la ejecución en `Source.performMove`.
 *
 * @param name nombre que identifica a la acción
 */
class Move(name: String) extends AbsAction(name) {
  /** Ejecuta el movimiento desde `source` hacia `target`.
   *
   * @param source entidad que se mueve
   * @param target panel de destino
   * @return `true` si el movimiento se aplicó
   */
  def executeFrom(source: Source, target: Target): Boolean = source.performMove(this, target)
}