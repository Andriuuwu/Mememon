package cl.uchile.dcc
package factory

import entities.Enemy

/** Contrato de una fábrica de enemigos del juego.
 *
 * Su cliente es el controlador, que la usa para formar el bando de enemigos al iniciar una partida.
 */
trait EnemyFactory {
  /** Crea un enemigo listo para jugar.
   *
   * @return un enemigo con sus estadísticas definidas
   */
  def createEnemy(): Enemy
}