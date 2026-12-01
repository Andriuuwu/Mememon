package cl.uchile.dcc
package usable

import usable.weapons.Bow
import munit.FunSuite

class BowTest extends FunSuite {
  var bow: Bow = null

  // beforeEach se ejecuta antes de cada test, dándote un arco completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    bow = new Bow("Longbow", 20, 6, null)
  }

  test("Un Arco debe inicializarse con los atributos correctos") {
    assertEquals(bow.name, "Longbow")
    assertEquals(bow.attackPoints, 20)
    assertEquals(bow.weight, 6)
    assertEquals(bow.owner, null)
  }
}