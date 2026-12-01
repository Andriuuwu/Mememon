package cl.uchile.dcc
package gamemap

import munit.FunSuite

class BasicPanelTest extends FunSuite {
  var panel: BasicPanel = null

  // beforeEach se ejecuta antes de cada test, dándote un Panel completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    panel = new BasicPanel(2, 5)
  }

  test("Un Panel debe inicializarse con los atributos correctos") {
    assertEquals(panel.posX, 2)
    assertEquals(panel.posY, 5)
    assertEquals(panel.entityList.length, 0)
    assertEquals(panel.neighbors.size, 0)
  }

  // Testeo del metodo "addNeighbor" (la conexion es simetrica)
  test("addNeighbor conecta ambos paneles como vecinos") {
    val other = new BasicPanel(2, 6)
    panel.addNeighbor(other)
    assertEquals(panel.neighbors, List(other))
    assertEquals(other.neighbors, List(panel))
  }

  // Testeo del metodo "addNeighbor" (un panel puede tener varios vecinos)
  test("Un panel puede tener varios paneles adyacentes") {
    val north = new BasicPanel(2, 6)
    val south = new BasicPanel(2, 4)
    panel.addNeighbor(north)
    panel.addNeighbor(south)
    assertEquals(panel.neighbors, List(north, south))
    assertEquals(north.neighbors, List(panel))
    assertEquals(south.neighbors, List(panel))
  }

  // Testeo del metodo "addNeighbor" (no se aceptan repetidos)
  test("addNeighbor no agrega dos veces al mismo vecino") {
    val other = new BasicPanel(3, 5)
    panel.addNeighbor(other)
    panel.addNeighbor(other)
    other.addNeighbor(panel)
    assertEquals(panel.neighbors.length, 1)
    assertEquals(other.neighbors.length, 1)
  }

  // Testeo del metodo "addNeighbor" (un panel no puede ser vecino de si mismo)
  test("addNeighbor ignora al propio panel") {
    panel.addNeighbor(panel)
    assertEquals(panel.neighbors, List())
  }

  // Testeo del metodo "addNeighbor" (solo conecta paneles a una casilla de distancia)
  test("addNeighbor ignora paneles que no estan a una casilla de distancia") {
    val diagonal = new BasicPanel(3, 6)
    val lejano = new BasicPanel(5, 5)
    panel.addNeighbor(diagonal)
    panel.addNeighbor(lejano)
    assertEquals(panel.neighbors, List())
    assertEquals(diagonal.neighbors, List())
    assertEquals(lejano.neighbors, List())
  }
}