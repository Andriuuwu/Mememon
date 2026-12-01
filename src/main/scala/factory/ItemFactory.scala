package cl.uchile.dcc
package factory

import entities.GameCharacter
import usable.{Potion, Weapon}

/** Contrato de una fábrica de utilizables del juego.
 *
 * Sus clientes son las fábricas de personajes, que la usan para armar el inventario de cada
 * personaje que crean.
 */
trait ItemFactory {
  /** Crea un arma que `owner` puede equipar.
   *
   * @param owner personaje dueño del arma
   * @return un arma equipable por `owner`
   */
  def createWeapon(owner: GameCharacter): Weapon

  /** Crea una poción común, que puede consumir cualquier personaje.
   *
   * @return una poción común
   */
  def createCommonPotion(): Potion

  /** Crea una poción mágica, que solo afecta a los personajes mágicos.
   *
   * @return una poción mágica
   */
  def createMagicPotion(): Potion
}