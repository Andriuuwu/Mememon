package cl.uchile.dcc
package actions.actionlist

import actions.{AbsAction, Source, Target}

/** Acción de curación.
 *
 * Delega la ejecución en `Source.performHeal`.
 *
 * @param name nombre que identifica a la acción
 */
class Heal(name: String) extends AbsAction(name) {
  /** Ejecuta la curación desde `source` sobre `target`.
   *
   * @param source personaje que lanza la curación
   * @param target personaje que recibe la curación
   * @return `true` si la curación se aplicó
   */
  def executeFrom(source: Source, target: Target): Boolean = source.performHeal(this, target)
}