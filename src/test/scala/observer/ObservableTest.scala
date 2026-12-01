package cl.uchile.dcc
package observer

import munit.FunSuite
import scala.collection.mutable.ArrayBuffer

class ObservableTest extends FunSuite {

  // Observador mínimo: clase normal, por lo que dos instancias distintas nunca son iguales
  private class Recorder {
    val log: ArrayBuffer[String] = ArrayBuffer()
  }

  // Sujeto mínimo para probar el trait: expone el aviso protegido
  private class Subject extends Observable[Recorder] {
    def fire(message: String): Unit = notifyObservers(recorder => recorder.log += message)
  }

  test("Un observador registrado recibe la notificación") {
    val subject = new Subject
    val recorder = new Recorder

    subject.addObserver(recorder)
    subject.fire("hola")

    assertEquals(recorder.log.toList, List("hola"))
  }

  test("Todos los observadores registrados reciben la notificación") {
    val subject = new Subject
    val recorder1 = new Recorder
    val recorder2 = new Recorder

    subject.addObserver(recorder1)
    subject.addObserver(recorder2)
    subject.fire("hola")

    assertEquals(recorder1.log.toList, List("hola"))
    assertEquals(recorder2.log.toList, List("hola"))
  }

  test("Registrar dos veces el mismo observador no duplica la notificación") {
    val subject = new Subject
    val recorder = new Recorder

    subject.addObserver(recorder)
    subject.addObserver(recorder)
    subject.fire("hola")

    assertEquals(recorder.log.toList, List("hola"))
  }

  test("Sin observadores, notificar no hace nada") {
    val subject = new Subject

    subject.fire("hola")
  }
}