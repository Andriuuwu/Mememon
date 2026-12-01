package cl.uchile.dcc
package entities

import actions.{Source, Target}
import gamemap.Panel
import observer.{Observable, UnitObserver}

/** Contrato común de toda entidad del juego, ya sea un personaje o un enemigo.
 *
 * Una entidad puede ejecutar acciones (`Source`) y recibirlas (`Target`). Además es observable:
 * avisa a sus observadores cuando es derrotada. También tiene vida, defensa, peso y una
 * posición en el mapa.
 */
trait Entity extends Source with Target with Observable[UnitObserver] {
  /** Nombre que identifica a la entidad. */
  val name: String

  /** Peso de la entidad, usado para calcular su barra de acción máxima. */
  val weight: Int

  /** Puntos de vida actuales. */
  def hp: Int

  /** Puntos de vida máximos. */
  def maxHp: Int

  /** Defensa actual de la entidad. */
  def defense: Int

  /** Valor máximo de la barra de acción, definido por el tipo de entidad. */
  def maxActionBar: Int

  /** Indica si la entidad sigue con vida. */
  def isAlive: Boolean

  /** Reduce los puntos de vida en `amount`, sin bajar de cero.
   *
   * @param amount cantidad de daño recibido
   */
  def takeDamage(amount: Int): Unit

  /** Restaura puntos de vida sin superar `maxHp`.
   *
   * @param amount cantidad de vida curada
   */
  def heal(amount: Int): Unit

  /** Aumenta la defensa en un porcentaje de su valor actual.
   *
   * @param percent porcentaje de aumento
   */
  def increaseDefense(percent: Int): Unit

  /** Panel en el que se encuentra la entidad, si está ubicada en el mapa. */
  def currentPanel: Option[Panel]

  /** Ubica la entidad en el panel indicado.
   *
   * @param panel panel de destino
   */
  def placeAt(panel: Panel): Unit
}