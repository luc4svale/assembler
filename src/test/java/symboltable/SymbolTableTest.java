package symboltable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SymbolTableTest {

  @Test
  void startsWithVirtualRegisters() {
    SymbolTable table = new SymbolTable();
    for (int i = 0; i < 16; i++) {
      assertEquals(i, table.getAddress("R" + i));
    }
    assertFalse(table.contains("R16"));
  }

  @Test
  void startsWithPointersScreenAndKeyboard() {
    SymbolTable table = new SymbolTable();
    assertEquals(0, table.getAddress("SP"));
    assertEquals(1, table.getAddress("LCL"));
    assertEquals(2, table.getAddress("ARG"));
    assertEquals(3, table.getAddress("THIS"));
    assertEquals(4, table.getAddress("THAT"));
    assertEquals(16384, table.getAddress("SCREEN"));
    assertEquals(24576, table.getAddress("KBD"));
  }

  @Test
  void addsAndFindsEntries() {
    SymbolTable table = new SymbolTable();
    assertFalse(table.contains("LOOP"));
    table.addEntry("LOOP", 6);
    assertTrue(table.contains("LOOP"));
    assertEquals(6, table.getAddress("LOOP"));
  }

  @Test
  void symbolsAreCaseSensitive() {
    SymbolTable table = new SymbolTable();
    assertFalse(table.contains("sp"));
    assertFalse(table.contains("screen"));
  }

  @Test
  void rejectsUnknownSymbol() {
    IllegalArgumentException e =
        assertThrows(IllegalArgumentException.class, () -> new SymbolTable().getAddress("i"));
    assertEquals("unknown symbol 'i'", e.getMessage());
  }
}
