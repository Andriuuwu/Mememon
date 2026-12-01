package cl.uchile.dcc
package actions.actionlist

import actions.{AbsAction, Source, Target}
import usable.Potion

/** Acción de consumir una poción.
 *
 * Delega la ejecución en `Source.performConsume`.
 *
 * @param name nombre que identifica a la acción
 * @param potion poción que se intenta consumir
 */
class ConsumePotion(name: String, val potion: Potion) extends AbsAction(name) {
  /** Ejecuta la acción de consumo desde `source` sobre `target`.
   *
   * @param source personaje que intenta consumir la poción
   * @param target personaje que recibe la poción
   * @return `true` si la poción se consumió
   */
  def executeFrom(source: Source, target: Target): Boolean = source.performConsume(this, target)
}