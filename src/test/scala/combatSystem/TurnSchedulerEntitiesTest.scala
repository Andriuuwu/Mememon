package cl.uchile.dcc
package combatSystem

import entities.characters.Knight
import entities.enemies.BasicEnemy
import usable.weapons.Sword
import munit.FunSuite

class TurnSchedulerEntitiesTest extends FunSuite {

  // Testeo de "getMaxActionBars" y "getCurrentTurn" con un enemigo
  test("El TurnScheduler maneja enemigos usando su peso como barra máxima") {
    val scheduler = new TurnScheduler()
    val enemy = new BasicEnemy("Goblin", 50, 15, 10, 20)
    scheduler.addUnit(enemy)
    assertEquals(scheduler.getMaxActionBar(enemy), 20)
    scheduler.updateActionBars(20)
    assertEquals(scheduler.getCurrentTurn, Some(enemy))
  }

  // Testeo de "getMaxActionBars" con un personaje que tiene un arma equipada (peso + 0.5 * peso del arma)
  test("La barra máxima de un personaje considera la mitad del peso del arma equipada") {
    val scheduler = new TurnScheduler()
    val knight = new Knight("Andres", 100, 10, 50)
    knight.equip(new Sword("Excalibur", 25, 10, null))
    scheduler.addUnit(knight)
    assertEquals(scheduler.getMaxActionBar(knight), 55)
  }

  // Testeo del metodo "resetActionBar" con más de una unidad en el programador
  test("resetActionBar vacía solo la barra de la unidad indicada") {
    val scheduler = new TurnScheduler()
    val knight = new Knight("Andres", 100, 10, 50)
    val enemy = new BasicEnemy("Goblin", 50, 15, 10, 20)
    scheduler.addUnit(knight)
    scheduler.addUnit(enemy)
    scheduler.updateActionBars(15)
    scheduler.resetActionBar(knight)
    assertEquals(scheduler.getActionBar(knight), 0)
    assertEquals(scheduler.getActionBar(enemy), 15)
  }

  // Testeo de "readyUnits", "getCurrentTurn" y "getActionBars" con personajes y enemigos a la vez
  test("admite personajes y enemigos a la vez y los ordena por excedente decreciente") {
    val scheduler = new TurnScheduler()
    val knight = new Knight("Andres", 100, 10, 50)
    val enemy = new BasicEnemy("Goblin", 50, 15, 10, 20)
    scheduler.addUnit(knight)
    scheduler.addUnit(enemy)
    scheduler.updateActionBars(60)

    // knight: 60 - 50 = 10 de excedente; enemy: 60 - 20 = 40 de excedente
    assertEquals(scheduler.readyUnits, List(enemy, knight))
    assertEquals(scheduler.getCurrentTurn, Some(enemy))
    assertEquals(scheduler.getActionBar(knight), 60)
  }
}