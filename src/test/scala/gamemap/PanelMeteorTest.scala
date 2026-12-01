package cl.uchile.dcc
package gamemap

import actions.actionlist.Meteor
import entities.characters.{BlackMage, Knight}
import entities.enemies.BasicEnemy
import exceptions.InvalidActionException
import usable.weapons.Staff
import munit.FunSuite

class PanelMeteorTest extends FunSuite {
  var knight: Knight = null
  var enemy: BasicEnemy = null
  var mage: BlackMage = null
  var panel: BasicPanel = null

  // beforeEach se ejecuta antes de cada test, dándote objetos completamente nuevos
  override def beforeEach(context: BeforeEach): Unit = {
    knight = new Knight("Arthur", 100, 50, 80)
    enemy = new BasicEnemy("Goblin", 100, 30, 10, 60)
    mage = new BlackMage("Vivi", 100, 10, 40, 200)
    panel = new BasicPanel(1, 1)
    val staff = new Staff("Baston", 5, 5, null, 40)
    mage.inventory += staff
    assert(mage.doAction(staff.asAction, mage))
  }

  // Testeo de un meteorito sobre un panel con un personaje derrotado
  test("Un meteorito sobre un panel con un personaje derrotado lanza una excepción y no gasta maná") {
    knight.takeDamage(100)
    panel.addEntity(knight)
    val error = intercept[InvalidActionException](mage.doAction(new Meteor("Meteor"), panel))
    assertEquals(
      error.getMessage,
      "El panel (1, 1) no puede recibir la acción 'Meteor': Arthur está derrotada (sus puntos de vida son 0)"
    )
    assertEquals(mage.mana, 200)
  }

  // Testeo de un meteorito sobre un panel con un enemigo derrotado
  test("Un meteorito sobre un panel con un enemigo derrotado lanza una excepción con el motivo") {
    enemy.takeDamage(100)
    panel.addEntity(enemy)
    val error = intercept[InvalidActionException](panel.receiveMeteor(new Meteor("Meteor"), 40))
    assertEquals(
      error.getMessage,
      "El panel (1, 1) no puede recibir la acción 'Meteor': Goblin está derrotada (sus puntos de vida son 0)"
    )
  }

  // Testeo de que el meteorito no daña a nadie si alguna unidad del panel está derrotada
  test("Un meteorito sobre un panel con una unidad derrotada no daña a las unidades vivas") {
    enemy.takeDamage(100)
    panel.addEntity(knight)
    panel.addEntity(enemy)
    intercept[InvalidActionException](panel.receiveMeteor(new Meteor("Meteor"), 40))
    assertEquals(knight.hp, 100)
  }
}