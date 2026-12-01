package cl.uchile.dcc
package actions.actionlist

import actions.{AbsAction, Source, Target}

/** Acción de purificación.
 *
 * Delega la ejecución en `Source.performPurify`.
 *
 * @param name nombre que identifica a la acción
 */
class Purify(name: String) extends AbsAction(name) {
  /** Ejecuta la purificación desde `source` sobre `target`.
   *
   * @param source personaje que lanza la purificación
   * @param target enemigo que recibe la purificación
   * @return `true` si la purificación se aplicó
   */
  def executeFrom(source: Source, target: Target): Boolean = source.performPurify(this, target)
}