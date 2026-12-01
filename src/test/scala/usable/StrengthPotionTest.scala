package cl.uchile.dcc
package usable

import usable.potions.StrengthPotion
import munit.FunSuite

class StrengthPotionTest extends FunSuite {
  var potion: StrengthPotion = null

  // beforeEach se ejecuta antes de cada test, dándote una poción de fortaleza completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    potion = new StrengthPotion("Poción de Fortaleza")
  }

  test("Una Poción de Fortaleza debe inicializarse con el nombre correcto") {
    assertEquals(potion.name, "Poción de Fortaleza")
  }
}