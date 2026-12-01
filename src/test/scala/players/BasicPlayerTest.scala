package cl.uchile.dcc
package players

import entities.Entity
import munit.FunSuite
import scala.collection.mutable.ArrayBuffer
import entities.characters.Knight
import entities.enemies.BasicEnemy
import observer.PlayerObserver

class BasicPlayerTest extends FunSuite {
  var player: BasicPlayer = null

  // beforeEach se ejecuta antes de cada test, dándote un Jugador completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    player = new BasicPlayer(ArrayBuffer[Entity]())
  }

  test("Un Jugador debe inicializarse con una lista de unidades vacía y sin estar derrotado") {
    assertEquals(player.unitList.length, 0)
    assertEquals(player.isDefeated, false)
  }

  // Observador de prueba: registra los grupos que le avisan como derrotados
  private class PlayerRecorder extends PlayerObserver {
    val defeated: ArrayBuffer[Player] = ArrayBuffer()

    override def playerDefeated(player: Player): Unit = defeated += player
  }

  test("Un Jugador se marca derrotado y notifica cuando todas sus unidades son derrotadas") {
    val knight = new Knight("Arthur", 100, 50, 80)
    val goblin = new BasicEnemy("Goblin", 50, 15, 20, 20)
    val group = new BasicPlayer(ArrayBuffer[Entity](knight, goblin))
    val recorder = new PlayerRecorder
    group.addObserver(recorder)

    knight.takeDamage(500)
    goblin.takeDamage(500)

    assert(group.isDefeated)
    assertEquals(recorder.defeated.toList, List[Player](group))
  }

  test("Un Jugador no se marca derrotado mientras le quede una unidad con vida") {
    val knight = new Knight("Arthur", 100, 50, 80)
    val goblin = new BasicEnemy("Goblin", 50, 15, 20, 20)
    val group = new BasicPlayer(ArrayBuffer[Entity](knight, goblin))
    val recorder = new PlayerRecorder
    group.addObserver(recorder)

    knight.takeDamage(500)

    assertEquals(group.isDefeated, false)
    assert(recorder.defeated.isEmpty)
  }

  test("Un Jugador notifica su derrota una sola vez") {
    val knight = new Knight("Arthur", 100, 50, 80)
    val group = new BasicPlayer(ArrayBuffer[Entity](knight))
    val recorder = new PlayerRecorder
    group.addObserver(recorder)

    knight.takeDamage(500)
    knight.takeDamage(500)
    group.unitDefeated(knight)

    assertEquals(recorder.defeated.length, 1)
  }

  test("La derrota de un Jugador no afecta a otro grupo") {
    val knight = new Knight("Arthur", 100, 50, 80)
    val goblin = new BasicEnemy("Goblin", 50, 15, 20, 20)
    val heroes = new BasicPlayer(ArrayBuffer[Entity](knight))
    val enemies = new BasicPlayer(ArrayBuffer[Entity](goblin))
    val recorder = new PlayerRecorder
    heroes.addObserver(recorder)
    enemies.addObserver(recorder)

    goblin.takeDamage(500)

    assert(enemies.isDefeated)
    assertEquals(heroes.isDefeated, false)
    assertEquals(recorder.defeated.toList, List[Player](enemies))
  }
}