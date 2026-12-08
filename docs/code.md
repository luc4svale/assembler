# Code

[Voltar ao README](../README.md)

- [Funcionamento](#funcionamento)
- [Interface](#interface)
- [Instrução de endereço](#instrução-de-endereço)
- [Instrução de cálculo](#instrução-de-cálculo)
- [Erros](#erros)
- [Testes](#testes)
- [Diferenças em relação ao tutorial](#diferenças-em-relação-ao-tutorial)

## Funcionamento

O `Code` traduz os mnemônicos de cada campo para os bits correspondentes. O código fica em `src/main/java/code/Code.java`.

A classe não guarda estado. As três tabelas, `comp`, `dest` e `jump`, são mapas imutáveis, copiados da especificação do Assembly Hack, e os métodos são estáticos. Cada método consulta a tabela do campo e devolve os bits, ou recusa o mnemônico que não está nela.

## Interface

| Método | Entrada | Saída |
| --- | --- | --- |
| `comp(mnemônico)` | `D+1` | `0011111`, o bit `a` seguido dos seis bits `c` |
| `dest(mnemônico)` | `MD` | `011` |
| `jump(mnemônico)` | `JGT` | `001` |
| `address(valor)` | `21` | `0000000000010101` |

## Instrução de endereço

Uma instrução de endereço `@valor` vira o valor em binário com 16 bits. O valor cabe em 15 bits, de 0 a 32767, e por isso o bit mais à esquerda sai sempre 0, que é justamente o código de uma instrução de endereço.

```
@21    →    0000000000010101
```

O `address` completa com zeros à esquerda a representação binária do número, como no trecho em Java do tutorial, e recusa valores fora do limite.

## Instrução de cálculo

Uma instrução de cálculo vira o prefixo `111` seguido dos bits de `comp`, `dest` e `jump`, nessa ordem. O `Main` faz a concatenação, e o `Code` traduz cada parte de forma independente.

```
MD=M+1    →    111 + 1110111 + 011 + 000    →    1111110111011000
```

As duas colunas da tabela de `comp` compartilham os seis bits `c`. A única diferença entre `D+A` e `D+M` é o bit `a`, que escolhe entre o registrador `A` e a memória `M = RAM[A]`.

| `comp` com `a = 0` | `comp` com `a = 1` | `c1 c2 c3 c4 c5 c6` |
| --- | --- | --- |
| `0` | | `101010` |
| `1` | | `111111` |
| `-1` | | `111010` |
| `D` | | `001100` |
| `A` | `M` | `110000` |
| `!D` | | `001101` |
| `!A` | `!M` | `110001` |
| `-D` | | `001111` |
| `-A` | `-M` | `110011` |
| `D+1` | | `011111` |
| `A+1` | `M+1` | `110111` |
| `D-1` | | `001110` |
| `A-1` | `M-1` | `110010` |
| `D+A` | `D+M` | `000010` |
| `D-A` | `D-M` | `010011` |
| `A-D` | `M-D` | `000111` |
| `D&A` | `D&M` | `000000` |
| `D\|A` | `D\|M` | `010101` |

Em `dest`, cada bit é um destino. O primeiro guarda o resultado em `A`, o segundo em `D` e o terceiro em `RAM[A]`, e `MD` é `001` somado a `010`, que dá `011`.

| `dest` | Bits | `jump` | Bits |
| --- | --- | --- | --- |
| vazio | `000` | vazio | `000` |
| `M` | `001` | `JGT` | `001` |
| `D` | `010` | `JEQ` | `010` |
| `MD` ou `DM` | `011` | `JGE` | `011` |
| `A` | `100` | `JLT` | `100` |
| `AM` | `101` | `JNE` | `101` |
| `AD` | `110` | `JLE` | `110` |
| `AMD` ou `ADM` | `111` | `JMP` | `111` |

Em `jump`, cada bit é uma condição sobre o resultado. O primeiro salta se ele for negativo, o segundo se for zero e o terceiro se for positivo, e `JGE` é zero ou positivo, `011`.

`DM` e `ADM` são sinônimos de `MD` e `AMD`, aceitos pela especificação e exigidos pelo enunciado do projeto. O README explica por que os testes oficiais não exercitam essas duas formas.

## Erros

| Situação | Mensagem |
| --- | --- |
| `comp` desconhecido | `unknown comp 'D*A'` |
| `dest` desconhecido | `unknown dest 'X'` |
| `jump` desconhecido | `unknown jump 'JMQ'` |
| Endereço acima de 32767 | `address 32768 out of range 0 to 32767` |

O `Main` acrescenta o nome do arquivo e a linha antes da mensagem.

## Testes

Os testes ficam em `src/test/java/code/CodeTest.java`.

| Teste | O que confere |
| --- | --- |
| `compWithRegisterA` | Cinco valores de `comp` com `a = 0` |
| `compWithMemoryOnlyChangesBitA` | Pares como `A` e `M`, e `D+A` e `D+M`, com os mesmos bits `c` |
| `destBitsAreTheStoredRegisters` | Os oito valores de `dest` |
| `destAcceptsDmAndAdmAsSynonyms` | `DM` igual a `MD` e `ADM` igual a `AMD` |
| `jumpBitsAreTheConditions` | Os oito valores de `jump` |
| `addressHasSixteenBits` | 0, 21 e 32767, e a recusa de 32768 e de -1 |
| `chapterExamples` | As instruções completas dos exemplos do enunciado e do tutorial, incluindo o teste rápido `AM=M-1` |
| `rejectsUnknownMnemonics` | Um mnemônico desconhecido em cada campo |

As tabelas inteiras são conferidas pelo `validate.sh`, porque o `PongL.asm` usa quase todos os valores e o `.hack` gerado é comparado byte a byte com o do Assembler de referência.

## Diferenças em relação ao tutorial

A tabela de `dest` do tutorial não traz `DM` e `ADM`. O `Code` aceita as duas formas, como pede o enunciado do projeto.

O tutorial põe a conversão do endereço para 16 bits no `Main`. Aqui ela fica no `Code`, porque o enunciado trata essa conversão junto com as tabelas, e assim todo o binário gerado sai de uma só classe.