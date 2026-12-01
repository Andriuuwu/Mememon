package cl.uchile.dcc
package actions

/** Contrato común de toda acción del juego.
 *
 * Una acción conoce su nombre y sabe ejecutarse desde una fuente sobre un objetivo.
 */
trait Action {
  /** Nombre que identifica a la acción dentro de la lista de acciones de una fuente. */
  val name: String

  /** Ejecuta la acción desde `source` sobre `target`.
   *
   * @param source entidad que realiza la acción
   * @param target entidad o panel que recibe la acción
   * @return `true` si la acción se aplicó; `false` en caso contrario
   */
  def executeFrom(source: Source, target: Target): Boolean
}