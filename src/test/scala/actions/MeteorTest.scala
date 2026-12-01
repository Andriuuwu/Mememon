package cl.uchile.dcc
package actions

import actions.actionlist.Meteor
import munit.FunSuite

class MeteorTest extends FunSuite {
  var meteor: Meteor = null

  // beforeEach se ejecuta antes de cada test, dándote un meteorito completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    meteor = new Meteor("Meteorito")
  }

  test("Un Meteorito debe inicializarse con el nombre correcto") {
    assertEquals(meteor.name, "Meteorito")
  }
}