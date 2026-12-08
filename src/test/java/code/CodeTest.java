package code;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CodeTest {

  private static String cInstruction(String dest, String comp, String jump) {
    return "111" + Code.comp(comp) + Code.dest(dest) + Code.jump(jump);
  }

  @Test
  void compWithRegisterA() {
    assertEquals("0101010", Code.comp("0"));
    assertEquals("0111010", Code.comp("-1"));
    assertEquals("0011111", Code.comp("D+1"));
    assertEquals("0000111", Code.comp("A-D"));
    assertEquals("0010101", Code.comp("D|A"));
  }

  @Test
  void compWithMemoryOnlyChangesBitA() {
    assertEquals("0110000", Code.comp("A"));
    assertEquals("1110000", Code.comp("M"));
    assertEquals("0110111", Code.comp("A+1"));
    assertEquals("1110111", Code.comp("M+1"));
    assertEquals("0000010", Code.comp("D+A"));
    assertEquals("1000010", Code.comp("D+M"));
  }

  @Test
  void destBitsAreTheStoredRegisters() {
    assertEquals("000", Code.dest(""));
    assertEquals("001", Code.dest("M"));
    assertEquals("010", Code.dest("D"));
    assertEquals("011", Code.dest("MD"));
    assertEquals("100", Code.dest("A"));
    assertEquals("101", Code.dest("AM"));
    assertEquals("110", Code.dest("AD"));
    assertEquals("111", Code.dest("AMD"));
  }

  @Test
  void destAcceptsDmAndAdmAsSynonyms() {
    assertEquals(Code.dest("MD"), Code.dest("DM"));
    assertEquals(Code.dest("AMD"), Code.dest("ADM"));
  }

  @Test
  void jumpBitsAreTheConditions() {
    assertEquals("000", Code.jump(""));
    assertEquals("001", Code.jump("JGT"));
    assertEquals("010", Code.jump("JEQ"));
    assertEquals("011", Code.jump("JGE"));
    assertEquals("100", Code.jump("JLT"));
    assertEquals("101", Code.jump("JNE"));
    assertEquals("110", Code.jump("JLE"));
    assertEquals("111", Code.jump("JMP"));
  }

  @Test
  void addressHasSixteenBits() {
    assertEquals("0000000000000000", Code.address(0));
    assertEquals("0000000000010101", Code.address(21));
    assertEquals("0111111111111111", Code.address(32767));
    assertThrows(IllegalArgumentException.class, () -> Code.address(32768));
    assertThrows(IllegalArgumentException.class, () -> Code.address(-1));
  }

  @Test
  void chapterExamples() {
    assertEquals("1111110111011000", cInstruction("MD", "M+1", ""));
    assertEquals("1110011111011000", cInstruction("MD", "D+1", ""));
    assertEquals("1110001100000001", cInstruction("", "D", "JGT"));
    assertEquals("1110101010000111", cInstruction("", "0", "JMP"));
    assertEquals("1111110111010001", cInstruction("D", "M+1", "JGT"));
    assertEquals("1111110010101000", cInstruction("AM", "M-1", ""));
  }

  @Test
  void rejectsUnknownMnemonics() {
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Code.comp("D*M"));
    assertEquals("unknown comp 'D*M'", e.getMessage());
    assertThrows(IllegalArgumentException.class, () -> Code.dest("X"));
    assertThrows(IllegalArgumentException.class, () -> Code.jump("JMQ"));
  }
}
