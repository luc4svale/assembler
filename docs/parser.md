# Parser

[Voltar ao README](../README.md)

- [Funcionamento](#funcionamento)
- [Tipos de instrução](#tipos-de-instrução)
- [Interface](#interface)
- [Erros](#erros)
- [Testes](#testes)
- [Diferenças em relação ao tutorial](#diferenças-em-relação-ao-tutorial)

## Funcionamento

O `Parser` lê um arquivo `.asm` e entrega uma instrução por vez, já decomposta. O código fica no pacote `parser`, em `src/main/java/parser/`. O `Parser.java` contém o leitor, e o `InstructionType.java` define os tipos de instrução.

O construtor lê o arquivo inteiro de uma vez. Em cada linha, ele corta o `//` e tudo o que vem depois, remove todos os espaços e tabulações e pula as linhas que ficam vazias. Assim o comentário no fim da linha, como em `M=D // i = RAM[0]`, some junto com os comentários de linha inteira, e uma instrução escrita como `D = D + A` vira `D=D+A`.

Cada instrução vira um registro interno com o tipo, o símbolo, os três campos de uma instrução de cálculo e o número da linha no `.asm`. O `Parser` só conhece a sintaxe. Ele não sabe o que é um rótulo ou uma variável, nem traduz nada para binário.

A leitura aceita fim de linha CRLF, o formato dos `.asm` que vêm no pacote de software do Nand2Tetris.

## Tipos de instrução

| Tipo | Forma | `symbol()` | `dest()`, `comp()`, `jump()` |
| --- | --- | --- | --- |
| `A_INSTRUCTION` | `@xxx` | `xxx` | não existem |
| `C_INSTRUCTION` | `dest=comp;jump` | não existe | as três partes, com texto vazio para a parte ausente |
| `L_INSTRUCTION` | `(xxx)` | `xxx` | não existem |

Uma instrução de cálculo é quebrada pelas duas marcas da sintaxe. O que vem antes do `=` é o `dest`, o que vem depois do `;` é o `jump`, e o que sobra no meio é o `comp`.

| Instrução | `dest()` | `comp()` | `jump()` |
| --- | --- | --- | --- |
| `D=M+1;JGT` | `D` | `M+1` | `JGT` |
| `MD=M+1` | `MD` | `M+1` | vazio |
| `D;JGT` | vazio | `D` | `JGT` |
| `0;JMP` | vazio | `0` | `JMP` |

## Interface

| Método | O que faz |
| --- | --- |
| `Parser(arquivo)` | Lê o arquivo e decompõe todas as instruções |
| `hasMoreInstructions()` | Indica se ainda há instruções |
| `advance()` | Passa para a próxima instrução |
| `instructionType()` | Devolve o tipo da instrução corrente |
| `symbol()` | Devolve o símbolo de uma instrução de endereço ou de uma declaração de rótulo |
| `dest()`, `comp()`, `jump()` | Devolvem as três partes de uma instrução de cálculo |
| `lineNumber()` | Devolve a linha do `.asm` em que a instrução corrente está |

O `Main` chama `advance()` antes de ler cada instrução. Pedir o tipo antes do primeiro `advance()`, avançar depois da última instrução ou pedir uma parte que o tipo não tem gera um `IllegalStateException`, porque esses casos são erro de uso da classe, e não do arquivo de entrada.

## Erros

Os erros do arquivo de entrada saem como `IllegalArgumentException`, com o número da linha. O `Main` acrescenta o nome do arquivo antes da mensagem.

| Situação | Exemplo | Mensagem |
| --- | --- | --- |
| Instrução de endereço sem símbolo | `@` | `line 2: missing symbol in '@'` |
| Rótulo sem parêntese de fechamento | `(LOOP` | `line 4: missing ')' in '(LOOP'` |
| Rótulo vazio | `()` | `line 4: missing symbol in '()'` |
| Parte ausente depois de `=` ou `;`, ou `comp` vazio | `D=`, `=M`, `D;` | `line 7: incomplete instruction 'D='` |
| `;` antes do `=` | `0;JMP=D` | `line 7: invalid instruction '0;JMP=D'` |

Mnemônicos desconhecidos, como `D*A`, passam pelo `Parser` e são recusados pelo `Code`.

## Testes

Os testes ficam em `src/test/java/parser/ParserTest.java`. Cada teste grava um `.asm` pequeno numa pasta temporária e lê o arquivo com o `Parser`.

| Teste | O que confere |
| --- | --- |
| `skipsBlankLinesAndComments` | Linhas vazias, comentários de linha inteira, comentário no fim da linha e tabulação |
| `readsAInstruction` | Tipo e símbolo de `@21`, e `comp()` recusado |
| `readsLabelDeclaration` | Tipo e símbolo de `(LOOP)` e de `@LOOP` |
| `splitsCInstructionIntoFields` | As três partes nas quatro formas da tabela acima, e `symbol()` recusado |
| `removesSpacesInsideInstruction` | `D = D + A ; JGT` |
| `acceptsWindowsLineEndings` | Arquivo com fim de linha CRLF |
| `keepsSourceLineNumber` | Número da linha depois de comentários e linhas vazias |
| `rejectsMalformedInstructions` | Os casos da tabela de erros |
| `requiresAdvanceBeforeReading` | Leitura antes do primeiro `advance()` e avanço depois da última instrução |

## Diferenças em relação ao tutorial

O tutorial usa os nomes da edição anterior do Nand2Tetris, `hasMoreCommands`, `commandType` e `A_COMMAND`, `C_COMMAND` e `L_COMMAND`. Este `Parser` usa os nomes do enunciado do projeto, `hasMoreInstructions`, `instructionType` e `A_INSTRUCTION`, `C_INSTRUCTION` e `L_INSTRUCTION`.

O método `lineNumber()` não faz parte da interface do tutorial nem do enunciado. Ele existe para que as mensagens de erro do `Main` indiquem a linha do `.asm`.

O tutorial manda remover os espaços de cada linha. Este `Parser` remove também as tabulações, e confere a forma de cada instrução ainda no construtor.