package cl.uchile.dcc
package gamemap

import munit.FunSuite

class PanelAdjacencyTest extends FunSuite {

  // Testeo del metodo "isClosestTo" (casos con adyacencia en horizontal y vertical)
  test("Un panel es adyacente a los que están a una casilla en horizontal o vertical") {
    val panel = new BasicPanel(2, 2)
    assert(panel.isClosestTo(new BasicPanel(1, 2)))
    assert(panel.isClosestTo(new BasicPanel(3, 2)))
    assert(panel.isClosestTo(new BasicPanel(2, 1)))
    assert(panel.isClosestTo(new BasicPanel(2, 3)))
  }

  // Testeo del metodo "isClosestTo" (casos sin adyacencia: mismo panel, diagonal y lejano)
  test("Un panel no es adyacente a sí mismo ni a diagonales ni a paneles lejanos") {
    val panel = new BasicPanel(2, 2)
    assertEquals(panel.isClosestTo(new BasicPanel(2, 2)), false)
    assertEquals(panel.isClosestTo(new BasicPanel(3, 3)), false)
    assertEquals(panel.isClosestTo(new BasicPanel(5, 2)), false)
  }
}