# SymbolTable e as duas passagens

[Voltar ao README](../README.md)

- [Três tipos de símbolo](#três-tipos-de-símbolo)
- [SymbolTable](#symboltable)
- [Referência futura](#referência-futura)
- [Primeira passagem](#primeira-passagem)
- [Segunda passagem](#segunda-passagem)
- [Exemplo](#exemplo)
- [Erros](#erros)
- [Testes](#testes)
- [Diferenças em relação ao tutorial](#diferenças-em-relação-ao-tutorial)

## Três tipos de símbolo

Um símbolo do Assembly Hack é sempre um nome no lugar de um número. O número tem três origens possíveis.

| Tipo | Exemplo | Número representado | Quem define |
| --- | --- | --- | --- |
| Pré-definido | `@R0`, `@SCREEN` | Um endereço especial da RAM | A especificação do Hack |
| Rótulo | `@LOOP` | O endereço na ROM da instrução seguinte a `(LOOP)` | O programador, com a declaração `(LOOP)` |
| Variável | `@i` | Um endereço da RAM a partir de 16 | O montador, na ordem da primeira aparição |

Os três são resolvidos pela mesma tabela. A diferença está no momento em que cada um entra nela.

## SymbolTable

A `SymbolTable` é um mapa de símbolo para endereço. O código fica em `src/main/java/symboltable/SymbolTable.java`.

| Método | O que faz |
| --- | --- |
| `SymbolTable()` | Cria a tabela já com os 23 símbolos pré-definidos |
| `addEntry(símbolo, endereço)` | Acrescenta um par |
| `contains(símbolo)` | Indica se o símbolo já está na tabela |
| `getAddress(símbolo)` | Devolve o endereço, ou recusa o símbolo ausente |

| Símbolo | Endereço |
| --- | --- |
| `R0` a `R15` | 0 a 15 |
| `SP`, `LCL`, `ARG`, `THIS`, `THAT` | 0, 1, 2, 3, 4 |
| `SCREEN` | 16384 |
| `KBD` | 24576 |

Os nomes diferenciam maiúsculas de minúsculas, e `sp` não é o mesmo símbolo que `SP`.

## Referência futura

Um rótulo pode ser usado antes da declaração. No `Max.asm`, a instrução `@ITSR0` aparece na linha 15, e a declaração `(ITSR0)` só aparece na linha 22. Numa leitura única, de cima para baixo, o montador chegaria a `@ITSR0` sem saber o endereço do rótulo, e pela regra das variáveis trataria `ITSR0` como uma variável nova. As duas passagens resolvem esse problema.

## Primeira passagem

O `Main` percorre o arquivo com um contador de endereço da ROM, que começa em 0. Cada instrução de endereço ou de cálculo soma 1 ao contador. Cada declaração `(XXX)` registra `XXX` com o valor atual do contador e não soma nada, porque uma declaração de rótulo não gera instrução. Nada é traduzido nesta passagem.

Ao final, todos os rótulos do programa estão na tabela, declarados antes ou depois do uso.

## Segunda passagem

O `Main` cria um novo `Parser` e percorre o arquivo de novo, agora gerando o binário.

- Uma declaração de rótulo é ignorada.
- Uma instrução de cálculo é traduzida pelas três tabelas do `Code`.
- Uma instrução de endereço cujo símbolo começa com dígito é um número e é convertida direto.
- Uma instrução de endereço com um símbolo que já está na tabela usa o endereço registrado. Esse símbolo é um pré-definido, um rótulo ou uma variável já vista.
- Uma instrução de endereço com um símbolo que não está na tabela é a primeira aparição de uma variável. O símbolo recebe o próximo endereço livre, a partir de 16, e entra na tabela.

## Exemplo

No programa abaixo, `counter` aparece primeiro e recebe 16. `SCREEN` é pré-definido, e `END` é um rótulo, registrado com o endereço 5 na primeira passagem, por isso nenhum dos dois consome um endereço de variável. `x` recebe 17, e a segunda aparição de `counter` reusa o 16.

```
@counter    0000000000010000
@SCREEN     0100000000000000
@END        0000000000000101
@x          0000000000010001
@counter    0000000000010000
(END)
@END        0000000000000101
```

Esse programa é o teste `allocatesVariablesFromSixteenInOrderOfFirstUse`, baseado na quarta pergunta do teste rápido do tutorial.

## Erros

| Situação | Mensagem |
| --- | --- |
| Rótulo declarado duas vezes | `line 3: label 'LOOP' already defined` |
| Rótulo com o nome de um pré-definido | `line 1: label 'R0' already defined` |
| Símbolo que começa com dígito | `line 1: invalid address '1abc'` |
| Endereço acima de 32767 | `line 1: address 40000 out of range 0 to 32767` |

## Testes

A `SymbolTable` tem os testes em `src/test/java/symboltable/SymbolTableTest.java`.

| Teste | O que confere |
| --- | --- |
| `startsWithVirtualRegisters` | `R0` a `R15` e a ausência de `R16` |
| `startsWithPointersScreenAndKeyboard` | `SP`, `LCL`, `ARG`, `THIS`, `THAT`, `SCREEN` e `KBD` |
| `addsAndFindsEntries` | `addEntry`, `contains` e `getAddress` |
| `symbolsAreCaseSensitive` | `sp` e `screen` fora da tabela |
| `rejectsUnknownSymbol` | Mensagem de símbolo ausente |

Os testes do `Main` ficam em `src/test/java/main/MainTest.java`.

| Teste | O que confere |
| --- | --- |
| `assemblesChapterProgramWithoutSymbols` | A versão sem símbolos do programa do tutorial, comparada com a listagem binária do capítulo |
| `writesUnixLineEndingsForWindowsInput` | `.hack` com LF a partir de um `.asm` com CRLF |
| `rejectsFileWithoutAsmExtension` | Entrada sem a extensão `.asm` |
| `reportsFileAndLineOfError` | Mensagem com o arquivo e a linha, sem `.hack` gravado |
| `resolvesLabelsUsedBeforeDeclaration` | Rótulos `END`, `LOOP` e `HALT` com os números das variáveis já escritos |
| `resolvesPredefinedSymbols` | `SP`, `THAT`, `R15`, `SCREEN` e `KBD` |
| `rejectsDuplicateLabel` | Rótulo declarado duas vezes |
| `assemblesChapterProgramWithSymbols` | O programa do tutorial com símbolos, que gera a mesma listagem da versão sem símbolos |
| `allocatesVariablesFromSixteenInOrderOfFirstUse` | O exemplo acima |
| `rejectsInvalidAddresses` | `@32768` e `@1abc` |

## Diferenças em relação ao tutorial

O tutorial não diz o que fazer com um rótulo repetido. O `Main` recusa a segunda declaração, porque com ela o mesmo nome apontaria para dois endereços.

O tutorial decide se o símbolo é um número testando se ele é numérico. O `Main` olha só o primeiro caractere, e assim um símbolo como `1abc`, que a especificação não aceita, é recusado como endereço inválido em vez de virar variável.