package cl.uchile.dcc
package entities

/** Contrato de una entidad de tipo enemigo.
 *
 * Un enemigo, además de comportarse como entidad, tiene un valor de ataque propio.
 */
trait Enemy extends Entity {
  /** Puntos de ataque del enemigo. */
  val attack: Int
}