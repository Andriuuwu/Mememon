package cl.uchile.dcc
package actions.actionlist

import actions.{AbsAction, Source, Target}

/** Acción de trueno.
 *
 * Delega la ejecución en `Source.performThunder`.
 *
 * @param name nombre que identifica a la acción
 */
class Thunder(name: String) extends AbsAction(name) {
  /** Ejecuta el trueno desde `source` sobre `target`.
   *
   * @param source personaje que lanza el hechizo
   * @param target objetivo del hechizo
   * @return `true` si el hechizo se aplicó
   */
  def executeFrom(source: Source, target: Target): Boolean = source.performThunder(this, target)
}