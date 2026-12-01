package cl.uchile.dcc
package actions.actionlist

import actions.{AbsAction, Source, Target}

/** Acción de meteorito.
 *
 * Delega la ejecución en `Source.performMeteor`.
 *
 * @param name nombre que identifica a la acción
 */
class Meteor(name: String) extends AbsAction(name) {
  /** Ejecuta el meteorito desde `source` sobre `target`.
   *
   * @param source personaje que lanza el hechizo
   * @param target objetivo del hechizo
   * @return `true` si el hechizo se aplicó
   */
  def executeFrom(source: Source, target: Target): Boolean = source.performMeteor(this, target)
}