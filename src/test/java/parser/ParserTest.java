package parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ParserTest {

  @TempDir
  Path dir;

  private Parser parse(String source) throws IOException {
    Path file = dir.resolve("Test.asm");
    Files.writeString(file, source);
    return new Parser(file);
  }

  @Test
  void skipsBlankLinesAndComments() throws IOException {
    Parser parser = parse("""
        // full line comment

           @21   // trailing comment
        \tD=A
        """);
    assertTrue(parser.hasMoreInstructions());
    parser.advance();
    assertEquals(InstructionType.A_INSTRUCTION, parser.instructionType());
    parser.advance();
    assertEquals(InstructionType.C_INSTRUCTION, parser.instructionType());
    assertFalse(parser.hasMoreInstructions());
  }

  @Test
  void readsAInstruction() throws IOException {
    Parser parser = parse("@21\n");
    parser.advance();
    assertEquals(InstructionType.A_INSTRUCTION, parser.instructionType());
    assertEquals("21", parser.symbol());
    assertThrows(IllegalStateException.class, parser::comp);
  }

  @Test
  void readsLabelDeclaration() throws IOException {
    Parser parser = parse("(LOOP)\n@LOOP\n");
    parser.advance();
    assertEquals(InstructionType.L_INSTRUCTION, parser.instructionType());
    assertEquals("LOOP", parser.symbol());
    parser.advance();
    assertEquals(InstructionType.A_INSTRUCTION, parser.instructionType());
    assertEquals("LOOP", parser.symbol());
  }

  @Test
  void splitsCInstructionIntoFields() throws IOException {
    Parser parser = parse("D=M+1;JGT\nMD=M+1\nD;JGT\n0;JMP\n");
    parser.advance();
    assertEquals("D", parser.dest());
    assertEquals("M+1", parser.comp());
    assertEquals("JGT", parser.jump());
    parser.advance();
    assertEquals("MD", parser.dest());
    assertEquals("M+1", parser.comp());
    assertEquals("", parser.jump());
    parser.advance();
    assertEquals("", parser.dest());
    assertEquals("D", parser.comp());
    assertEquals("JGT", parser.jump());
    parser.advance();
    assertEquals("0", parser.comp());
    assertEquals("JMP", parser.jump());
    assertThrows(IllegalStateException.class, parser::symbol);
  }

  @Test
  void removesSpacesInsideInstruction() throws IOException {
    Parser parser = parse("  D = D + A ; JGT\n");
    parser.advance();
    assertEquals("D", parser.dest());
    assertEquals("D+A", parser.comp());
    assertEquals("JGT", parser.jump());
  }

  @Test
  void acceptsWindowsLineEndings() throws IOException {
    Parser parser = parse("@2\r\nD=A\r\n");
    parser.advance();
    assertEquals("2", parser.symbol());
    parser.advance();
    assertEquals("A", parser.comp());
  }

  @Test
  void keepsSourceLineNumber() throws IOException {
    Parser parser = parse("// comment\n\n@0\nD=M\n");
    parser.advance();
    assertEquals(3, parser.lineNumber());
    parser.advance();
    assertEquals(4, parser.lineNumber());
  }

  @Test
  void rejectsMalformedInstructions() {
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> parse("@1\n@\n"));
    assertEquals("line 2: missing symbol in '@'", e.getMessage());
    assertThrows(IllegalArgumentException.class, () -> parse("(LOOP\n"));
    assertThrows(IllegalArgumentException.class, () -> parse("()\n"));
    assertThrows(IllegalArgumentException.class, () -> parse("=M\n"));
    assertThrows(IllegalArgumentException.class, () -> parse("D=\n"));
    assertThrows(IllegalArgumentException.class, () -> parse("D;\n"));
    assertThrows(IllegalArgumentException.class, () -> parse("0;JMP=D\n"));
  }

  @Test
  void requiresAdvanceBeforeReading() throws IOException {
    Parser parser = parse("@0\n");
    assertThrows(IllegalStateException.class, parser::instructionType);
    parser.advance();
    assertThrows(IllegalStateException.class, parser::advance);
  }
}
