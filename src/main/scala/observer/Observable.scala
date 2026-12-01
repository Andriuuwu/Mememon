package cl.uchile.dcc
package observer

import scala.collection.mutable.ArrayBuffer

/** Contrato de un sujeto observable.
 *
 * Mantiene una lista de observadores y permite notificarlos sin conocer su tipo concreto.
 *
 * @tparam O tipo de observador que acepta el sujeto
 */
trait Observable[O] {
  private val observers: ArrayBuffer[O] = ArrayBuffer()

  /** Registra `observer`; si ya estaba registrado, no hace nada.
   *
   * @param observer observador que se registra
   */
  def addObserver(observer: O): Unit =
    if (!observers.contains(observer)) observers += observer

  /** Aplica `notification` a cada observador registrado.
   *
   * @param notification función que invoca el aviso correspondiente en cada observador
   */
  protected def notifyObservers(notification: O => Unit): Unit =
    observers.toList.foreach(notification)
}