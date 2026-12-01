package cl.uchile.dcc
package controller

import actions.actionlist.{Attack, Heal, Move}
import entities.characters.Knight
import entities.enemies.BasicEnemy
import gamemap.BasicPanel
import munit.FunSuite
import entities.Entity
import players.BasicPlayer
import scala.collection.mutable.ArrayBuffer

class GameControllerTest extends FunSuite {
  var controller: GameController = null
  var knight: Knight = null
  var enemy: BasicEnemy = null

  // beforeEach se ejecuta antes de cada test, dándote un controlador con un caballero y un enemigo completamente nuevos
  override def beforeEach(context: BeforeEach): Unit = {
    controller = new GameController()
    knight = new Knight("Arthur", 100, 10, 50)
    enemy = new BasicEnemy("Goblin", 100, 30, 10, 20)
    controller.addUnit(knight)
    controller.addUnit(enemy)
  }

  // Testeo de "currentUnit" y "unitsInGame" antes de empezar el juego
  test("Al inicio no hay unidad con turno y se conocen las unidades del juego") {
    assertEquals(controller.currentUnit, None)
    assertEquals(controller.unitsInGame, List(knight, enemy))
  }

  // Testeo del metodo "nextTurn" (gana quien completa primero su barra)
  test("nextTurn entrega el turno a la unidad que primero completa su barra de acción") {
    assertEquals(controller.nextTurn(), Some(enemy))
    assertEquals(controller.currentUnit, Some(enemy))
  }

  // Testeo de "nextTurn" llamado dos veces sin ejecutar acciones
  test("nextTurn repetido sin ejecutar acciones mantiene la misma unidad") {
    controller.nextTurn()
    assertEquals(controller.nextTurn(), Some(enemy))
  }

  // Testeo de "nextTurn" cuando no hay unidades
  test("nextTurn sin unidades retorna None") {
    val empty = new GameController()
    assertEquals(empty.nextTurn(), None)
  }

  // Testeo del metodo "availableActions"
  test("availableActions entrega las acciones de la unidad") {
    assertEquals(controller.availableActions(knight).map(_.name), List("Attack", "Move"))
    assertEquals(controller.availableActions(enemy).map(_.name), List("Attack", "Move"))
  }

  // Testeo del metodo "executeAction" (acción exitosa)
  test("Una acción exitosa se aplica y termina el turno de la unidad") {
    controller.nextTurn()
    val attack = enemy.findAction("Attack").get
    assertEquals(controller.executeAction(enemy, attack, knight), true)
    assertEquals(knight.hp, 80)
    assertEquals(controller.currentUnit, Some(enemy))
  }

  // Testeo de "executeAction" (el turno pasa a la siguiente unidad)
  test("Después de una acción exitosa el turno pasa a la siguiente unidad") {
    val slowKnight = new Knight("Slow", 100, 10, 30)
    val fastEnemy = new BasicEnemy("Fast", 100, 30, 10, 20)
    val game = new GameController()
    game.addUnit(slowKnight)
    game.addUnit(fastEnemy)
    assertEquals(game.nextTurn(), Some(fastEnemy))
    assertEquals(game.executeAction(fastEnemy, fastEnemy.findAction("Attack").get, slowKnight), true)
    assertEquals(slowKnight.hp, 80)
    assertEquals(game.currentUnit, Some(slowKnight))
  }

  // Testeo de "executeAction" (acción fallida, el turno no cambia)
  test("Una acción fallida no cambia el turno") {
    controller.nextTurn()
    assertEquals(controller.executeAction(enemy, new Heal("Heal"), knight), false)
    assertEquals(controller.currentUnit, Some(enemy))
  }

  // Testeo de "executeAction" (una unidad sin turno no puede actuar)
  test("Solo la unidad con el turno actual puede ejecutar acciones") {
    controller.nextTurn()
    assertEquals(controller.executeAction(knight, new Attack("Attack"), enemy), false)
    assertEquals(enemy.hp, 100)
  }

  // Testeo de la eliminación de unidades derrotadas del juego y de su panel
  test("Las unidades derrotadas se eliminan del juego y de su panel") {
    val strong = new BasicEnemy("Ogre", 100, 500, 10, 20)
    val game = new GameController()
    val panel = new BasicPanel(1, 1)
    panel.addEntity(knight)
    game.addUnit(knight)
    game.addUnit(strong)
    game.nextTurn()
    assertEquals(game.executeAction(strong, new Attack("Attack"), knight), true)
    assertEquals(game.unitsInGame, List(strong))
    assertEquals(panel.entityList.length, 0)
    assertEquals(game.currentUnit, Some(strong))
  }

  // Testeo de "executeAction" cuando la única unidad queda derrotada
  test("Si no quedan unidades después de una acción no hay siguiente turno") {
    val lone = new BasicEnemy("Lone", 10, 500, 0, 10)
    val game = new GameController()
    game.addUnit(lone)
    game.nextTurn()
    assertEquals(game.executeAction(lone, new Attack("Attack"), lone), true)
    assertEquals(game.unitsInGame, List())
    assertEquals(game.currentUnit, None)
  }

  // Testeo del metodo "reset"
  test("reset deja el juego sin unidades ni turno actual") {
    controller.nextTurn()
    controller.reset()
    assertEquals(controller.currentUnit, None)
    assertEquals(controller.unitsInGame, List())
    assertEquals(controller.nextTurn(), None)
  }

  // Testeo de "executeAction" con una restricción incumplida (informa el motivo y el turno no cambia)
  test("executeAction captura la excepción, informa el motivo y no cambia el turno") {
    new BasicPanel(1, 1).addEntity(enemy)
    controller.nextTurn()
    assertEquals(controller.executeAction(enemy, new Move("Move"), new BasicPanel(5, 5)), false)
    assertEquals(controller.currentUnit, Some(enemy))
    assertEquals(
      controller.lastError,
      Some("Goblin no puede moverse al panel (5, 5): no es aledaño a su panel actual (1, 1)")
    )
  }

  // Testeo de "lastError" (se limpia en la siguiente acción)
  test("lastError se limpia después de una acción exitosa") {
    new BasicPanel(1, 1).addEntity(enemy)
    controller.nextTurn()
    controller.executeAction(enemy, new Move("Move"), new BasicPanel(5, 5))
    assert(controller.lastError.isDefined)
    assertEquals(controller.executeAction(enemy, new Attack("Attack"), knight), true)
    assertEquals(controller.lastError, None)
  }

  // Testeo de "reset" (también limpia el último error)
  test("reset limpia el último error") {
    new BasicPanel(1, 1).addEntity(enemy)
    controller.nextTurn()
    controller.executeAction(enemy, new Move("Move"), new BasicPanel(5, 5))
    controller.reset()
    assertEquals(controller.lastError, None)
  }

  // Testeo de la precondición de "barIncrement" (debe ser positivo)
  test("El incremento de la barra de acción debe ser positivo") {
    intercept[IllegalArgumentException] {
      new GameController(0)
    }
  }

  // Testeo del metodo "addPlayer"
  test("addPlayer agrega las unidades del grupo a la partida") {
    val hero = new Knight("Hero", 100, 10, 50)
    val goblin = new BasicEnemy("Goblin", 100, 30, 10, 20)
    val game = new GameController()

    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](hero)))
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](goblin)))

    assertEquals(game.unitsInGame, List(hero, goblin))
    assertEquals(game.isGameOver, false)
    assertEquals(game.gameOverMessage, None)
  }

  // Testeo de que el juego sigue mientras ningun grupo sea derrotado
  test("El juego no termina mientras ningún grupo sea derrotado") {
    val hero = new Knight("Hero", 100, 10, 50)
    val goblin = new BasicEnemy("Goblin", 100, 30, 10, 20)
    val game = new GameController()
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](hero)))
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](goblin)))

    game.nextTurn()
    assertEquals(game.executeAction(goblin, goblin.findAction("Attack").get, hero), true)

    assertEquals(hero.hp, 80)
    assertEquals(game.isGameOver, false)
    assertEquals(game.gameOverMessage, None)
    assert(game.currentUnit.isDefined)
  }

  // Testeo del fin de juego cuando el primer grupo es derrotado
  test("Cuando un grupo es derrotado el controlador es notificado y el juego termina") {
    val hero = new Knight("Hero", 20, 10, 50)
    val goblin = new BasicEnemy("Goblin", 100, 30, 10, 20)
    val game = new GameController()
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](hero)))
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](goblin)))

    assertEquals(game.nextTurn(), Some(goblin))
    assertEquals(game.executeAction(goblin, goblin.findAction("Attack").get, hero), true)

    assertEquals(game.isGameOver, true)
    assertEquals(game.gameOverMessage, Some("Fin del juego: el jugador 1 fue derrotado"))
    assertEquals(game.lastError, None)
    assertEquals(game.currentUnit, None)
    assertEquals(game.nextTurn(), None)
  }

  // Testeo del fin de juego cuando el segundo grupo es derrotado
  test("El mensaje de fin de juego identifica al grupo derrotado según el orden de registro") {
    val attacker = new BasicEnemy("Fast", 100, 30, 10, 20)
    val weak = new BasicEnemy("Weak", 20, 5, 10, 50)
    val game = new GameController()
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](attacker)))
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](weak)))

    assertEquals(game.nextTurn(), Some(attacker))
    assertEquals(game.executeAction(attacker, attacker.findAction("Attack").get, weak), true)

    assertEquals(game.gameOverMessage, Some("Fin del juego: el jugador 2 fue derrotado"))
  }

  // Testeo del rechazo de acciones una vez terminado el juego
  test("Una vez terminado el juego se rechaza cualquier acción") {
    val hero = new Knight("Hero", 20, 10, 50)
    val goblin = new BasicEnemy("Goblin", 100, 30, 10, 20)
    val game = new GameController()
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](hero)))
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](goblin)))
    game.nextTurn()
    game.executeAction(goblin, goblin.findAction("Attack").get, hero)

    assertEquals(game.executeAction(goblin, goblin.findAction("Attack").get, hero), false)
    assertEquals(game.lastError, Some("No se puede ejecutar la acción: el juego ya terminó"))
  }

  // Testeo del metodo "reset" despues de terminar el juego
  test("reset limpia el fin de juego y los grupos") {
    val hero = new Knight("Hero", 20, 10, 50)
    val goblin = new BasicEnemy("Goblin", 100, 30, 10, 20)
    val game = new GameController()
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](hero)))
    game.addPlayer(new BasicPlayer(ArrayBuffer[Entity](goblin)))
    game.nextTurn()
    game.executeAction(goblin, goblin.findAction("Attack").get, hero)

    game.reset()

    assertEquals(game.isGameOver, false)
    assertEquals(game.gameOverMessage, None)
    assertEquals(game.unitsInGame, List())
    assertEquals(game.currentUnit, None)
  }
}
