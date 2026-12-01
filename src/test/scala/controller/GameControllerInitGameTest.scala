package cl.uchile.dcc
package controller

import entities.{Enemy, GameCharacter}
import entities.characters.Knight
import factory.{CharacterFactory, EnemyFactory, RandomCharacterFactory, RandomEnemyFactory, RandomItemFactory}
import munit.FunSuite
import scala.util.Random

class GameControllerInitGameTest extends FunSuite {
  var game: GameController = null
  var characterFactory: RandomCharacterFactory = null
  var enemyFactory: RandomEnemyFactory = null

  // beforeEach se ejecuta antes de cada test, dándote objetos completamente nuevos (semilla fija)
  override def beforeEach(context: BeforeEach): Unit = {
    game = new GameController()
    characterFactory = new RandomCharacterFactory(new RandomItemFactory(new Random(1)), new Random(2))
    enemyFactory = new RandomEnemyFactory(new Random(3))
  }

  // Testeo de initGame con la cantidad por defecto
  test("initGame crea tres personajes y tres enemigos por defecto, en ese orden") {
    game.initGame(characterFactory, enemyFactory)
    val units = game.unitsInGame
    assertEquals(units.length, 6)
    assert(units.take(3).forall(unit => unit.isInstanceOf[GameCharacter]))
    assert(units.drop(3).forall(unit => unit.isInstanceOf[Enemy]))
  }

  // Testeo de initGame con una cantidad explícita
  test("initGame crea la cantidad de unidades por bando indicada") {
    game.initGame(characterFactory, enemyFactory, 5)
    val units = game.unitsInGame
    assertEquals(units.length, 10)
    assert(units.take(5).forall(unit => unit.isInstanceOf[GameCharacter]))
    assert(units.drop(5).forall(unit => unit.isInstanceOf[Enemy]))
  }

  // Testeo de los recursos de los personajes generados
  test("Los personajes generados por initGame tienen un arma equipada") {
    game.initGame(characterFactory, enemyFactory)
    val characters = game.unitsInGame.collect { case character: GameCharacter => character }
    assertEquals(characters.length, 3)
    assert(characters.forall(character => character.equippedWeapon.isDefined))
  }

  // Testeo de que la partida queda lista para jugar
  test("Después de initGame la partida está lista para el primer turno") {
    game.initGame(characterFactory, enemyFactory)
    assert(game.nextTurn().isDefined)
    assertEquals(game.isGameOver, false)
    assertEquals(game.gameOverMessage, None)
  }

  // Testeo de que initGame reinicia la partida
  test("initGame descarta las unidades de una partida anterior") {
    val old = new Knight("Old", 100, 10, 50)
    game.addUnit(old)
    game.initGame(characterFactory, enemyFactory)
    assertEquals(game.unitsInGame.length, 6)
    assertEquals(game.unitsInGame.contains(old), false)
  }

  // Testeo de la validación de la cantidad por bando
  test("initGame con una cantidad no positiva lanza una excepción y no modifica la partida") {
    val old = new Knight("Old", 100, 10, 50)
    game.addUnit(old)
    intercept[IllegalArgumentException](game.initGame(characterFactory, enemyFactory, 0))
    intercept[IllegalArgumentException](game.initGame(characterFactory, enemyFactory, -1))
    assertEquals(game.unitsInGame, List(old))
  }

  // Testeo de que el controlador es cliente de las dos fábricas
  test("initGame pide a las fábricas recibidas una unidad por cada lugar de cada bando") {
    var characters = 0
    var enemies = 0
    val countingCharacters = new CharacterFactory {
      override def createCharacter(): GameCharacter = {
        characters += 1
        characterFactory.createCharacter()
      }
    }
    val countingEnemies = new EnemyFactory {
      override def createEnemy(): Enemy = {
        enemies += 1
        enemyFactory.createEnemy()
      }
    }
    game.initGame(countingCharacters, countingEnemies, 4)
    assertEquals(characters, 4)
    assertEquals(enemies, 4)
  }

  // Testeo del fin de juego con los bandos generados
  test("Al derrotar al bando de enemigos generado el juego termina y lo informa como jugador 2") {
    game.initGame(characterFactory, enemyFactory)
    game.unitsInGame.drop(3).foreach(unit => unit.takeDamage(1000))
    assertEquals(game.isGameOver, true)
    assertEquals(game.gameOverMessage, Some("Fin del juego: el jugador 2 fue derrotado"))
  }
}