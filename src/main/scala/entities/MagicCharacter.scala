package cl.uchile.dcc
package entities

/** Contrato de un personaje mágico.
 *
 * Un personaje mágico, además de comportarse como personaje, administra puntos de maná.
 */
trait MagicCharacter extends GameCharacter {
  /** Maná actual del personaje. */
  def mana: Int

  /** Maná máximo del personaje. */
  def maxMana: Int
}