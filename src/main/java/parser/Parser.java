package parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Parser {

  private record Instruction(InstructionType type, String symbol, String dest, String comp, String jump, int line) {
  }

  private final List<Instruction> instructions = new ArrayList<>();
  private int current = -1;

  public Parser(Path file) throws IOException {
    List<String> lines = Files.readAllLines(file);
    for (int i = 0; i < lines.size(); i++) {
      String text = clean(lines.get(i));
      if (!text.isEmpty()) {
        instructions.add(parse(text, i + 1));
      }
    }
  }

  public boolean hasMoreInstructions() {
    return current + 1 < instructions.size();
  }

  public void advance() {
    if (!hasMoreInstructions()) {
      throw new IllegalStateException("no more instructions");
    }
    current++;
  }

  public InstructionType instructionType() {
    return instruction().type();
  }

  public String symbol() {
    return switch (instructionType()) {
      case A_INSTRUCTION, L_INSTRUCTION -> instruction().symbol();
      default -> throw new IllegalStateException("symbol is not defined for " + instructionType());
    };
  }

  public String dest() {
    return cInstruction().dest();
  }

  public String comp() {
    return cInstruction().comp();
  }

  public String jump() {
    return cInstruction().jump();
  }

  public int lineNumber() {
    return instruction().line();
  }

  private Instruction instruction() {
    if (current < 0) {
      throw new IllegalStateException("advance must be called before reading an instruction");
    }
    return instructions.get(current);
  }

  private Instruction cInstruction() {
    Instruction instruction = instruction();
    if (instruction.type() != InstructionType.C_INSTRUCTION) {
      throw new IllegalStateException("dest, comp and jump are not defined for " + instruction.type());
    }
    return instruction;
  }

  private static String clean(String line) {
    int index = line.indexOf("//");
    String code = index < 0 ? line : line.substring(0, index);
    return code.replaceAll("\\s", "");
  }

  private static Instruction parse(String text, int line) {
    if (text.startsWith("@")) {
      return new Instruction(InstructionType.A_INSTRUCTION, symbol(text.substring(1), text, line), "", "", "", line);
    }
    if (text.startsWith("(")) {
      if (!text.endsWith(")")) {
        throw new IllegalArgumentException("line " + line + ": missing ')' in '" + text + "'");
      }
      String label = symbol(text.substring(1, text.length() - 1), text, line);
      return new Instruction(InstructionType.L_INSTRUCTION, label, "", "", "", line);
    }
    return cInstruction(text, line);
  }

  private static Instruction cInstruction(String text, int line) {
    int equals = text.indexOf('=');
    int semicolon = text.indexOf(';');
    if (semicolon >= 0 && equals > semicolon) {
      throw new IllegalArgumentException("line " + line + ": invalid instruction '" + text + "'");
    }
    String dest = equals < 0 ? "" : text.substring(0, equals);
    String comp = text.substring(equals + 1, semicolon < 0 ? text.length() : semicolon);
    String jump = semicolon < 0 ? "" : text.substring(semicolon + 1);
    if ((equals >= 0 && dest.isEmpty()) || comp.isEmpty() || (semicolon >= 0 && jump.isEmpty())) {
      throw new IllegalArgumentException("line " + line + ": incomplete instruction '" + text + "'");
    }
    return new Instruction(InstructionType.C_INSTRUCTION, "", dest, comp, jump, line);
  }

  private static String symbol(String symbol, String text, int line) {
    if (symbol.isEmpty()) {
      throw new IllegalArgumentException("line " + line + ": missing symbol in '" + text + "'");
    }
    return symbol;
  }
}
