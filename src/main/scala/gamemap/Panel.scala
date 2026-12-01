package cl.uchile.dcc
package gamemap

import actions.Target
import entities.Entity
import scala.collection.mutable.ArrayBuffer

/** Contrato de un panel del mapa del juego.
 *
 * Cada panel tiene coordenadas discretas, conoce las entidades que contiene y puede
 * reconocer cuáles son sus paneles aledaños.
 */
trait Panel extends Target {
  /** Coordenada horizontal del panel, medida en casillas. */
  val posX: Int

  /** Coordenada vertical del panel, medida en casillas. */
  val posY: Int

  /** Entidades que se encuentran actualmente en el panel. */
  val entityList: ArrayBuffer[Entity]

  /** Paneles aledaños al panel actual. */
  def neighbors: List[Panel]

  /** Conecta `other` como panel aledaño.
   *
   * @param other panel que pasa a ser vecino
   */
  def addNeighbor(other: Panel): Unit

  /** Agrega una entidad al panel y actualiza su posición.
   *
   * @param entity entidad que se agrega
   */
  def addEntity(entity: Entity): Unit

  /** Quita una entidad del panel.
   *
   * @param entity entidad que se quita
   */
  def removeEntity(entity: Entity): Unit

  /** Indica si `other` está a exactamente una casilla de distancia.
   *
   * @param other panel consultado
   * @return `true` si es adyacente en distancia Manhattan
   */
  def isClosestTo(other: Panel): Boolean
}