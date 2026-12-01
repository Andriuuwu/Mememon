package cl.uchile.dcc
package actions

import actions.actionlist.Attack
import munit.FunSuite

class AttackTest extends FunSuite {
  var attack: Attack = null

  // beforeEach se ejecuta antes de cada test, dándote un ataque completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    attack = new Attack("Ataque Básico")
  }

  test("Un Ataque debe inicializarse con el nombre correcto") {
    assertEquals(attack.name, "Ataque Básico")
  }
}