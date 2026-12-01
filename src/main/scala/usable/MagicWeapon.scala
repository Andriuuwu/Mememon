package cl.uchile.dcc
package usable

/** Contrato de un arma mágica, que además es un arma normal. */
trait MagicWeapon extends Weapon {
  /** Puntos de ataque mágico del arma. */
  val magicAttackPoints: Int
}