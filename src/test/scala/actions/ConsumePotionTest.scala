package cl.uchile.dcc
package actions

import actions.actionlist.ConsumePotion
import usable.potions.HealingPotion
import munit.FunSuite

class ConsumePotionTest extends FunSuite {
  var potion: HealingPotion = null
  var consumePotion: ConsumePotion = null

  // beforeEach se ejecuta antes de cada test, dándote una acción de consumir poción completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    potion = new HealingPotion("Poción de Curación")
    consumePotion = new ConsumePotion("Consumir Poción", potion)
  }

  test("Un Consumir Poción debe inicializarse con el nombre correcto y la poción a consumir") {
    assertEquals(consumePotion.name, "Consumir Poción")
    assertEquals(consumePotion.potion, potion)
  }
}
