package cl.uchile.dcc
package entities

import entities.characters.Knight
import entities.enemies.BasicEnemy
import gamemap.BasicPanel
import munit.FunSuite
import observer.UnitObserver
import scala.collection.mutable.ArrayBuffer

class AbsEntityTest extends FunSuite {

  // Testeo de los metodos "takeDamage" e "isAlive"
  test("takeDamage reduce la vida sin bajar de 0 y isAlive refleja el estado") {
    val knight = new Knight("Arthur", 100, 50, 80)
    knight.takeDamage(30)
    assertEquals(knight.hp, 70)
    assert(knight.isAlive)
    knight.takeDamage(500)
    assertEquals(knight.hp, 0)
    assertEquals(knight.isAlive, false)
  }

  // Testeo del metodo "heal"
  test("heal restaura vida sin pasar de la vida máxima") {
    val knight = new Knight("Arthur", 100, 50, 80)
    knight.takeDamage(30)
    knight.heal(10)
    assertEquals(knight.hp, 80)
    knight.heal(500)
    assertEquals(knight.hp, 100)
    assertEquals(knight.maxHp, 100)
  }

  // Testeo del metodo "increaseDefense"
  test("increaseDefense aumenta la defensa en un porcentaje") {
    val enemy = new BasicEnemy("Goblin", 50, 15, 20, 20)
    enemy.increaseDefense(50)
    assertEquals(enemy.defense, 30)
  }

  // Testeo de "maxActionBar" (peso de la entidad + 0.5 * peso del arma equipada si existe)
  test("La barra de acción máxima de un enemigo es su peso y la de un personaje incluye la mitad del arma") {
    val enemy = new BasicEnemy("Goblin", 50, 15, 20, 20)
    val knight = new Knight("Arthur", 100, 50, 80)
    assertEquals(enemy.maxActionBar, 20)
    assertEquals(knight.maxActionBar, 80)
    knight.equip(new usable.weapons.Sword("Excalibur", 25, 10, null))
    assertEquals(knight.maxActionBar, 85)
  }

  // Testeo de "maxActionBar" con un arma de peso impar (la mitad se trunca por division entera)
  test("La mitad del peso de un arma impar se trunca en la barra de acción máxima") {
    val knight = new Knight("Arthur", 100, 50, 80)
    knight.equip(new usable.weapons.Sword("Excalibur", 25, 15, null))
    assertEquals(knight.maxActionBar, 87)
  }

  // Testeo de los metodos "placeAt" y "currentPanel"
  test("placeAt guarda el panel actual de la entidad") {
    val knight = new Knight("Arthur", 100, 50, 80)
    val panel = new BasicPanel(1, 1)
    assertEquals(knight.currentPanel, None)
    knight.placeAt(panel)
    assertEquals(knight.currentPanel, Some(panel))
  }

  // Observador de prueba: registra las unidades que le avisan como derrotadas
  private class DefeatRecorder extends UnitObserver {
    val defeated: ArrayBuffer[Entity] = ArrayBuffer()

    override def unitDefeated(unit: Entity): Unit = defeated += unit
  }

  // Testeo de la notificacion al ser derrotada
  test("takeDamage notifica a los observadores cuando la unidad es derrotada") {
    val knight = new Knight("Arthur", 100, 50, 80)
    val recorder = new DefeatRecorder
    knight.addObserver(recorder)

    knight.takeDamage(100)

    assertEquals(recorder.defeated.toList, List(knight))
  }

  test("takeDamage no notifica si la unidad sigue con vida") {
    val knight = new Knight("Arthur", 100, 50, 80)
    val recorder = new DefeatRecorder
    knight.addObserver(recorder)

    knight.takeDamage(99)

    assert(recorder.defeated.isEmpty)
  }

  test("takeDamage notifica una sola vez aunque la unidad ya derrotada reciba más daño") {
    val enemy = new BasicEnemy("Goblin", 50, 15, 20, 20)
    val recorder = new DefeatRecorder
    enemy.addObserver(recorder)

    enemy.takeDamage(500)
    enemy.takeDamage(500)

    assertEquals(recorder.defeated.toList, List(enemy))
  }

  test("takeDamage notifica a todos los observadores registrados") {
    val knight = new Knight("Arthur", 100, 50, 80)
    val recorder1 = new DefeatRecorder
    val recorder2 = new DefeatRecorder
    knight.addObserver(recorder1)
    knight.addObserver(recorder2)

    knight.takeDamage(500)

    assertEquals(recorder1.defeated.toList, List(knight))
    assertEquals(recorder2.defeated.toList, List(knight))
  }
  
}