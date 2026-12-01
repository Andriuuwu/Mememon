package cl.uchile.dcc
package usable

import usable.weapons.Dagger
import munit.FunSuite

class DaggerTest extends FunSuite {
  var dagger: Dagger = null

  // beforeEach se ejecuta antes de cada test, dándote una daga completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    dagger = new Dagger("Kunai", 15, 3, null)
  }

  test("Una Daga debe inicializarse con los atributos correctos") {
    assertEquals(dagger.name, "Kunai")
    assertEquals(dagger.attackPoints, 15)
    assertEquals(dagger.weight, 3)
    assertEquals(dagger.owner, null)
  }
}