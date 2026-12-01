package cl.uchile.dcc
package combatSystem

import combatSystem.TurnScheduler
import entities.characters.Knight
import munit.FunSuite

class TurnSchedulerTest extends FunSuite {

  // Testeo del metodo "addUnit"
  test("Agregar una unidad al TurnScheduler") {
    val scheduler = new TurnScheduler()
    val andres = new Knight("Andres", 100, 10, 50)

    scheduler.addUnit(andres)

    assert(scheduler.getActionBar(andres) == 0)
  }

  // Testeo del metodo "removeUnit"
  test("Remover una unidad del TurnScheduler") {
    val scheduler = new TurnScheduler()
    val andres = new Knight("Andres", 100, 10, 50)

    scheduler.addUnit(andres)
    scheduler.updateActionBars(35)
    assert(scheduler.getActionBar(andres) == 35)

    scheduler.removeUnit(andres)

    assert(scheduler.getActionBar(andres) == 0)
    assert(!scheduler.getMaxActionBars.contains(andres))
  }

  // Testeo del metodo "getActionBar"
  test("Obtener el valor actual de la barra de acción de una unidad") {
    val scheduler = new TurnScheduler()
    val andres = new Knight("Andres", 100, 10, 50)

    scheduler.addUnit(andres)
    assert(scheduler.getActionBar(andres) == 0)

    scheduler.updateActionBars(35)
    assert(scheduler.getActionBar(andres) == 35)
  }

  // Testeo del metodo "getMaxActionBars"
  test("Obtener todos los máximos de barra de acción") {
    val scheduler = new TurnScheduler()
    val andres = new Knight("Andres", 100, 10, 50)

    scheduler.addUnit(andres)
    val allMax = scheduler.getMaxActionBars

    assert(allMax(andres) == 50)
  }

  // Testeo del metodo "resetAllActionBars"
  test("Reiniciar la barra de acción de todas las unidades") {
    val scheduler = new TurnScheduler()
    val andres = new Knight("Andres", 100, 10, 50)

    scheduler.addUnit(andres)
    scheduler.updateActionBars(30)
    assert(scheduler.getActionBar(andres) == 30)

    scheduler.resetAllActionBars()
    assert(scheduler.getActionBar(andres) == 0)
  }

  // Testeo del metodo "updateActionBars"
  test("Aumentar la barra de acción de todas las unidades") {
    val scheduler = new TurnScheduler()
    val andres = new Knight("Andres", 100, 10, 50)

    scheduler.addUnit(andres)
    scheduler.updateActionBars(25)

    assert(scheduler.getActionBar(andres) == 25)
  }

  // Testeo del metodo "getCurrentTurn" (con personaje con turno)
  test("Obtener la unidad con turno actual cuando hay una con barra completa") {
    val scheduler = new TurnScheduler()
    val andres = new Knight("Andres", 100, 10, 50)

    scheduler.addUnit(andres)
    scheduler.updateActionBars(50)

    val currentTurn = scheduler.getCurrentTurn
    assert(currentTurn.isDefined)
    assert(currentTurn.get == andres)
  }

  // Testeo del metodo "getCurrentTurn" (sin personaje con turno)
  test("Obtener la unidad con turno actual cuando ninguna tiene barra completa") {
    val scheduler = new TurnScheduler()
    val andres = new Knight("Andres", 100, 10, 50)

    scheduler.addUnit(andres)
    scheduler.updateActionBars(30)

    val currentTurn = scheduler.getCurrentTurn
    assert(currentTurn.isEmpty)
  }

  // Testeo de "readyUnits" (desempate determinista por nombre)
  test("readyUnits desempata por nombre cuando dos unidades tienen el mismo excedente") {
    val scheduler = new TurnScheduler()
    val zoe = new Knight("Zoe", 100, 10, 50)
    val arthur = new Knight("Arthur", 100, 10, 50)

    // Se registran en orden inverso al alfabético para probar que el desempate no depende del registro
    scheduler.addUnit(zoe)
    scheduler.addUnit(arthur)
    scheduler.updateActionBars(60)

    // Ambos tienen excedente 10, así que desempata el nombre
    assertEquals(scheduler.readyUnits, List(arthur, zoe))
    assertEquals(scheduler.getCurrentTurn, Some(arthur))
  }
}