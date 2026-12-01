package cl.uchile.dcc
package actions.actionlist

import actions.{AbsAction, Source, Target}

/** Acción de ataque.
 *
 * Delega la ejecución en `Source.performAttack`.
 *
 * @param name nombre que identifica a la acción
 */
class Attack(name: String) extends AbsAction(name) {
  /** Ejecuta el ataque desde `source` sobre `target`.
   *
   * @param source entidad que ataca
   * @param target objetivo del ataque
   * @return `true` si el ataque se aplicó
   */
  def executeFrom(source: Source, target: Target): Boolean = source.performAttack(this, target)
}