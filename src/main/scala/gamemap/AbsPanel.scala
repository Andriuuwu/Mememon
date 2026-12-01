package cl.uchile.dcc
package gamemap

import actions.actionlist.{Meteor, Move}
import entities.Entity
import scala.collection.mutable.ArrayBuffer
import exceptions.InvalidActionException

/** Implementación base de un panel del mapa.
 *
 * Mantiene las entidades del panel y sus paneles aledaños, y define el comportamiento
 * común de recibir movimientos y meteoritos.
 *
 * @param posX coordenada horizontal del panel
 * @param posY coordenada vertical del panel
 */
abstract class AbsPanel(val posX: Int, val posY: Int) extends Panel {
  val entityList: ArrayBuffer[Entity] = ArrayBuffer()
  private val neighborList: ArrayBuffer[Panel] = ArrayBuffer()

  /** Retorna una copia inmutable de los paneles aledaños. */
  def neighbors: List[Panel] = neighborList.toList

  /** Conecta este panel con `other` de forma simétrica.
   *
   * Solo se conectan paneles que están a una casilla de distancia; cualquier otro panel
   * se ignora. También ignora el propio panel y los vecinos repetidos, lo que además corta
   * la recursión entre ambos paneles.
   *
   * @param other panel que pasa a ser vecino
   */
  def addNeighbor(other: Panel): Unit = {
    if (other != this && isClosestTo(other) && !neighborList.contains(other)) {
      neighborList += other
      other.addNeighbor(this)
    }
  }

  /** Agrega `entity` a la lista de entidades y registra este panel como su panel actual.
   *
   * @param entity entidad que se agrega
   */
  def addEntity(entity: Entity): Unit = {
    entityList += entity
    entity.placeAt(this)
  }

  /** Quita `entity` de la lista de entidades del panel.
   *
   * @param entity entidad que se quita
   */
  def removeEntity(entity: Entity): Unit = {
    entityList -= entity
  }

  /** Indica si `other` está a exactamente una casilla de distancia.
   *
   * @param other panel consultado
   * @return `true` si la distancia Manhattan entre ambos paneles es 1
   */
  def isClosestTo(other: Panel): Boolean = math.abs(posX - other.posX) + math.abs(posY - other.posY) == 1

  /** Mueve `mover` a este panel si este panel es aledaño al panel actual de la entidad.
   *
   * La adyacencia se verifica con el grafo de paneles aledaños: el movimiento solo se
   * aplica si este panel fue registrado previamente como vecino del panel de origen.
   *
   * @param action acción de movimiento
   * @param mover entidad que se mueve
   * @return `true` si el movimiento se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si el panel no es aledaño al
   *         panel actual de la entidad
   */
  override def receiveMove(action: Move, mover: Entity): Boolean = mover.currentPanel match {
    case Some(origin) if origin.neighbors.contains(this) =>
      origin.removeEntity(mover)
      addEntity(mover)
      true
    case Some(origin) =>
      throw new InvalidActionException(
        s"${mover.name} no puede moverse al panel ($posX, $posY): " +
          s"no es aledaño a su panel actual (${origin.posX}, ${origin.posY})"
      )
    case None => false
  }

  /** Recibe un meteorito y daña a todas las unidades presentes en el panel.
   *
   * Primero verifica que ninguna unidad esté derrotada; si alguna lo está, no daña a nadie.
   *
   * @param action acción de meteorito recibida
   * @param damage daño mágico del hechizo
   * @return `true` si el meteorito se aplicó a todas las unidades
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si alguna unidad del panel está derrotada
   */
  override def receiveMeteor(action: Meteor, damage: Int): Boolean = {
    entityList.find(!_.isAlive).foreach(defeated =>
      throw new InvalidActionException(
        s"El panel ($posX, $posY) no puede recibir la acción '${action.name}': " +
          s"${defeated.name} está derrotada (sus puntos de vida son ${defeated.hp})"
      )
    )
    entityList.toList.foreach(entity => entity.takeDamage(damage))
    true
  }
}