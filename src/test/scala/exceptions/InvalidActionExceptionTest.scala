package cl.uchile.dcc
package exceptions

import munit.FunSuite

class InvalidActionExceptionTest extends FunSuite {
  test("La excepción conserva el mensaje que explica el motivo del fallo") {
    val e = intercept[InvalidActionException] {
      throw new InvalidActionException("motivo del fallo")
    }
    assertEquals(e.getMessage, "motivo del fallo")
  }
}