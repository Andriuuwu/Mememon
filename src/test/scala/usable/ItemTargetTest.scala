package cl.uchile.dcc
package usable

import actions.Target
import actions.actionlist.{Attack, ConsumePotion, EquipWeapon, Heal, Meteor, Move, Purify, Thunder}
import entities.characters.Knight
import exceptions.InvalidActionException
import usable.potions.HealingPotion
import usable.weapons.Sword
import munit.FunSuite

class ItemTargetTest extends FunSuite {
  var knight: Knight = null
  var sword: Sword = null
  var potion: HealingPotion = null

  // beforeEach se ejecuta antes de cada test, dándote objetos completamente nuevos
  override def beforeEach(context: BeforeEach): Unit = {
    knight = new Knight("Arthur", 100, 10, 20)
    sword = new Sword("Excalibur", 25, 10, knight)
    potion = new HealingPotion("Poción de vida")
  }

  // Testeo de que un arma es un Target y no tiene efecto al recibir acciones
  test("Un arma es un objetivo que no reacciona a ataque, movimiento, equipar, consumir ni hechizos") {
    val target: Target = sword
    assertEquals(target.receiveAttack(new Attack("Attack"), 10), false)
    assertEquals(target.receiveMove(new Move("Move"), knight), false)
    assertEquals(target.receiveEquip(new EquipWeapon("Equip", sword)), false)
    assertEquals(target.receiveConsume(new ConsumePotion("Consume", potion)), false)
    assertEquals(target.receiveThunder(new Thunder("Thunder"), 10), false)
    assertEquals(target.receiveMeteor(new Meteor("Meteor"), 10), false)
  }

  // Testeo de que una poción es un Target y no tiene efecto al recibir acciones
  test("Una poción es un objetivo que no reacciona a ataque, movimiento, equipar, consumir ni hechizos") {
    val target: Target = potion
    assertEquals(target.receiveAttack(new Attack("Attack"), 10), false)
    assertEquals(target.receiveMove(new Move("Move"), knight), false)
    assertEquals(target.receiveEquip(new EquipWeapon("Equip", sword)), false)
    assertEquals(target.receiveConsume(new ConsumePotion("Consume", potion)), false)
    assertEquals(target.receiveThunder(new Thunder("Thunder"), 10), false)
    assertEquals(target.receiveMeteor(new Meteor("Meteor"), 10), false)
  }

  // Testeo de las excepciones al recibir Curación y Purificación
  test("Un arma y una poción lanzan una excepción con el motivo al recibir Curación o Purificación") {
    val weaponTarget: Target = sword
    val potionTarget: Target = potion
    val healError = intercept[InvalidActionException](weaponTarget.receiveHeal(new Heal("Heal"), 10))
    assertEquals(
      healError.getMessage,
      "Sword no puede recibir la acción 'Heal': solo los personajes pueden recibir Curación"
    )
    val purifyError = intercept[InvalidActionException](potionTarget.receivePurify(new Purify("Purify"), 10))
    assertEquals(
      purifyError.getMessage,
      "HealingPotion no puede recibir la acción 'Purify': solo los enemigos pueden recibir Purificación"
    )
  }
}