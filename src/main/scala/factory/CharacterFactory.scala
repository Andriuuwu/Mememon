package cl.uchile.dcc
package factory

import entities.GameCharacter

/** Contrato de una fábrica de personajes del juego.
 *
 * Su cliente es el controlador, que la usa para formar el bando de personajes al iniciar una partida.
 */
trait CharacterFactory {
  /** Crea un personaje completo: con sus estadísticas, un arma equipada y sus pociones.
   *
   * @return un personaje listo para jugar
   */
  def createCharacter(): GameCharacter
}