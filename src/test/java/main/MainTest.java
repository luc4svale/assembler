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
  void rejectsSymbolsAndAddressesOutOfRange() throws IOException {
    Path symbol = write("Symbol.asm", "@LOOP\n");
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Main.assemble(symbol));
    assertEquals("Symbol.asm: line 1: invalid address 'LOOP'", e.getMessage());
    Path big = write("Big.asm", "@32768\n");
    assertThrows(IllegalArgumentException.class, () -> Main.assemble(big));
  }
}
