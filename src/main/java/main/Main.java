package main;

import code.Code;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import parser.Parser;

public class Main {

  public static void main(String[] args) {
    if (args.length != 1) {
      System.err.println("usage: java -jar assembler.jar <file.asm>");
      System.exit(2);
    }
    try {
      System.out.println(assemble(Path.of(args[0])));
    } catch (IOException | IllegalArgumentException | IllegalStateException e) {
      System.err.println("error: " + e.getMessage());
      System.exit(1);
    }
  }

  public static Path assemble(Path input) throws IOException {
    Path source = input.toAbsolutePath().normalize();
    String name = source.getFileName().toString();
    if (!Files.isRegularFile(source) || !name.endsWith(".asm")) {
      throw new IllegalArgumentException("input must be a .asm file: " + input);
    }
    String hack;
    try {
      hack = translate(source);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(name + ": " + e.getMessage(), e);
    }
    Path output = source.resolveSibling(name.substring(0, name.length() - ".asm".length()) + ".hack");
    Files.writeString(output, hack);
    return output;
  }

  private static String translate(Path file) throws IOException {
    Parser parser = new Parser(file);
    StringBuilder out = new StringBuilder();
    while (parser.hasMoreInstructions()) {
      parser.advance();
      try {
        switch (parser.instructionType()) {
          case A_INSTRUCTION -> emit(out, Code.address(number(parser.symbol())));
          case C_INSTRUCTION -> emit(out, "111" + Code.comp(parser.comp()) + Code.dest(parser.dest()) + Code.jump(parser.jump()));
          case L_INSTRUCTION -> {
          }
        }
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("line " + parser.lineNumber() + ": " + e.getMessage(), e);
      }
    }
    return out.toString();
  }

  private static int number(String symbol) {
    if (!symbol.matches("\\d{1,5}")) {
      throw new IllegalArgumentException("invalid address '" + symbol + "'");
    }
    return Integer.parseInt(symbol);
  }

  private static void emit(StringBuilder out, String bits) {
    out.append(bits).append('\n');
  }
}
