package symboltable;

import java.util.HashMap;
import java.util.Map;

public class SymbolTable {

  private static final int REGISTERS = 16;

  private final Map<String, Integer> table = new HashMap<>();

  public SymbolTable() {
    for (int i = 0; i < REGISTERS; i++) {
      table.put("R" + i, i);
    }
    table.put("SP", 0);
    table.put("LCL", 1);
    table.put("ARG", 2);
    table.put("THIS", 3);
    table.put("THAT", 4);
    table.put("SCREEN", 16384);
    table.put("KBD", 24576);
  }

  public void addEntry(String symbol, int address) {
    table.put(symbol, address);
  }

  public boolean contains(String symbol) {
    return table.containsKey(symbol);
  }

  public int getAddress(String symbol) {
    Integer address = table.get(symbol);
    if (address == null) {
      throw new IllegalArgumentException("unknown symbol '" + symbol + "'");
    }
    return address;
  }
}
