package cl.uchile.dcc
package entities

import entities.enemies.BasicEnemy
import munit.FunSuite

class BasicEnemyTest extends FunSuite {
  var enemy: BasicEnemy = null

  // beforeEach se ejecuta antes de cada test, dándote un Enemigo completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    enemy = new BasicEnemy("Goblin", 50, 15, 10, 20)
  }

  test("Un Enemigo debe inicializarse con los atributos correctos") {
    assertEquals(enemy.name, "Goblin")
    assertEquals(enemy.hp, 50)
    assertEquals(enemy.attack, 15)
    assertEquals(enemy.defense, 10)
    assertEquals(enemy.weight, 20)
  }
}