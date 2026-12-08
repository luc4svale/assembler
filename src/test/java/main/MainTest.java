package main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainTest {

  private static final String CHAPTER_HACK = """
      0000000000000000
      1111110000010000
      0000000000010000
      1110001100001000
      0000000000010001
      1110101010001000
      0000000000010000
      1111110000010000
      0000000000010100
      1110001100000010
      0000000000010001
      1111110000010000
      0000000000010000
      1111000010010000
      0000000000010001
      1110001100001000
      0000000000010000
      1111110010001000
      0000000000000110
      1110101010000111
      0000000000010001
      1111110000010000
      0000000000000001
      1110001100001000
      0000000000011000
      1110101010000111
      """;

  @TempDir
  Path dir;

  private Path write(String name, String source) throws IOException {
    Path file = dir.resolve(name);
    Files.writeString(file, source);
    return file;
  }

  @Test
  void assemblesChapterProgramWithoutSymbols() throws IOException {
    Path source = write("Sum.asm", """
        // Computes RAM[1] = 1 + 2 + ... + RAM[0]
        @0
        D=M
        @16
        M=D
        @17
        M=0
        @16
        D=M
        @20
        D;JEQ
        @17
        D=M
        @16
        D=D+M
        @17
        M=D
        @16
        M=M-1
        @6
        0;JMP
        @17
        D=M
        @1
        M=D
        @24
        0;JMP
        """);
    Path output = Main.assemble(source);
    assertEquals(dir.resolve("Sum.hack").toAbsolutePath(), output);
    assertEquals(CHAPTER_HACK, Files.readString(output));
  }

  @Test
  void writesUnixLineEndingsForWindowsInput() throws IOException {
    Path source = write("Add.asm", "@2\r\nD=A\r\n");
    assertEquals("0000000000000010\n1110110000010000\n", Files.readString(Main.assemble(source)));
  }

  @Test
  void rejectsFileWithoutAsmExtension() throws IOException {
    Path source = write("Add.txt", "@2\n");
    assertThrows(IllegalArgumentException.class, () -> Main.assemble(source));
  }

  @Test
  void reportsFileAndLineOfError() throws IOException {
    Path source = write("Bad.asm", "@2\nD=D*A\n");
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Main.assemble(source));
    assertEquals("Bad.asm: line 2: unknown comp 'D*A'", e.getMessage());
    assertFalse(Files.exists(dir.resolve("Bad.hack")));
  }

  @Test
  void resolvesLabelsUsedBeforeDeclaration() throws IOException {
    Path source = write("Labels.asm", """
            @R0
            D=M
            @16
            M=D
            @17
            M=0
        (LOOP)
            @16
            D=M
            @END
            D;JEQ
            @17
            D=M
            @16
            D=D+M
            @17
            M=D
            @16
            M=M-1
            @LOOP
            0;JMP
        (END)
            @17
            D=M
            @R1
            M=D
        (HALT)
            @HALT
            0;JMP
        """);
    assertEquals(CHAPTER_HACK, Files.readString(Main.assemble(source)));
  }

  @Test
  void resolvesPredefinedSymbols() throws IOException {
    Path source = write("Predefined.asm", "@SP\n@THAT\n@R15\n@SCREEN\n@KBD\n");
    assertEquals("""
        0000000000000000
        0000000000000100
        0000000000001111
        0100000000000000
        0110000000000000
        """, Files.readString(Main.assemble(source)));
  }

  @Test
  void rejectsDuplicateLabel() throws IOException {
    Path source = write("Twice.asm", "(LOOP)\n@LOOP\n(LOOP)\n");
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Main.assemble(source));
    assertEquals("Twice.asm: line 3: label 'LOOP' already defined", e.getMessage());
  }

  @Test
  void assemblesChapterProgramWithSymbols() throws IOException {
    Path source = write("Sum.asm", """
        // Computes RAM[1] = 1 + 2 + ... + RAM[0]
            @R0
            D=M
            @i
            M=D        // i = RAM[0]
            @sum
            M=0        // sum = 0
        (LOOP)
            @i
            D=M
            @END
            D;JEQ      // if i == 0 goto END
            @sum
            D=M
            @i
            D=D+M
            @sum
            M=D        // sum = sum + i
            @i
            M=M-1      // i = i - 1
            @LOOP
            0;JMP
        (END)
            @sum
            D=M
            @R1
            M=D        // RAM[1] = sum
        (HALT)
            @HALT
            0;JMP
        """);
    assertEquals(CHAPTER_HACK, Files.readString(Main.assemble(source)));
  }

  @Test
  void allocatesVariablesFromSixteenInOrderOfFirstUse() throws IOException {
    Path source = write("Vars.asm", """
        @counter
        @SCREEN
        @END
        @x
        @counter
        (END)
        @END
        """);
    assertEquals("""
        0000000000010000
        0100000000000000
        0000000000000101
        0000000000010001
        0000000000010000
        0000000000000101
        """, Files.readString(Main.assemble(source)));
  }

  @Test
  void rejectsInvalidAddresses() throws IOException {
    Path big = write("Big.asm", "@32768\n");
    assertThrows(IllegalArgumentException.class, () -> Main.assemble(big));
    Path digit = write("Digit.asm", "@1abc\n");
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Main.assemble(digit));
    assertEquals("Digit.asm: line 1: invalid address '1abc'", e.getMessage());
  }
}
