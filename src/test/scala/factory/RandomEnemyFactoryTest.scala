package cl.uchile.dcc
package factory

import munit.FunSuite
import scala.util.Random

class RandomEnemyFactoryTest extends FunSuite {
  var factory: RandomEnemyFactory = null

  // beforeEach se ejecuta antes de cada test, dándote objetos completamente nuevos (semilla fija)
  override def beforeEach(context: BeforeEach): Unit = {
    factory = new RandomEnemyFactory(new Random(5))
  }

  // Testeo de las estadísticas de los enemigos
  test("Los enemigos creados tienen sus estadísticas dentro de los rangos definidos") {
    for (_ <- 1 to 100) {
      val enemy = factory.createEnemy()
      assert(enemy.hp >= RandomEnemyFactory.MinHp && enemy.hp <= RandomEnemyFactory.MaxHp)
      assertEquals(enemy.hp, enemy.maxHp)
      assert(enemy.attack >= RandomEnemyFactory.MinAttack && enemy.attack <= RandomEnemyFactory.MaxAttack)
      assert(enemy.defense >= RandomEnemyFactory.MinDefense && enemy.defense <= RandomEnemyFactory.MaxDefense)
      assert(enemy.weight >= RandomEnemyFactory.MinWeight && enemy.weight <= RandomEnemyFactory.MaxWeight)
      assert(enemy.isAlive)
    }
  }

  // Testeo de los nombres correlativos
  test("Los nombres de los enemigos llevan un número correlativo") {
    assertEquals(factory.createEnemy().name, "BasicEnemy 1")
    assertEquals(factory.createEnemy().name, "BasicEnemy 2")
    assertEquals(factory.createEnemy().name, "BasicEnemy 3")
  }

  // Testeo del tipo de enemigo creado
  test("La fábrica crea enemigos básicos") {
    assertEquals(factory.createEnemy().getClass.getSimpleName, "BasicEnemy")
  }

  // Testeo de que cada llamada crea una instancia distinta
  test("Cada llamada crea un enemigo distinto") {
    val first = factory.createEnemy()
    val second = factory.createEnemy()
    assertNotEquals(first, second)
  }

  // Testeo de la reproducibilidad con la misma semilla
  test("Dos fábricas con la misma semilla crean los mismos enemigos") {
    val other = new RandomEnemyFactory(new Random(5))
    for (_ <- 1 to 20) {
      val a = factory.createEnemy()
      val b = other.createEnemy()
      assertEquals(a.name, b.name)
      assertEquals(a.hp, b.hp)
      assertEquals(a.attack, b.attack)
      assertEquals(a.defense, b.defense)
      assertEquals(a.weight, b.weight)
    }
  }

  // Testeo del constructor por defecto
  test("Una fábrica sin generador explícito también crea enemigos") {
    val defaultFactory = new RandomEnemyFactory()
    val enemy = defaultFactory.createEnemy()
    assert(enemy.isAlive)
    assertEquals(enemy.name, "BasicEnemy 1")
  }
}