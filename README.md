# assembler

Montador do Assembly Hack escrito em Java. O Hack é o computador construído no curso Nand2Tetris, e o Assembly Hack é a linguagem de montagem dele. O montador lê um programa `.asm` e gera o arquivo `.hack` correspondente, com uma instrução de máquina de 16 bits por linha. Esse arquivo roda no CPU Emulator, o simulador oficial do Hack.

O projeto segue o tutorial do livro didático da disciplina de Compiladores do curso de Engenharia da Computação da Universidade Federal do Maranhão. A construção passou por duas etapas. A primeira monta programas sem símbolos, em que toda instrução de endereço traz um número. A segunda acrescenta a tabela de símbolos e as duas passagens, e passa a aceitar rótulos, variáveis e os símbolos pré-definidos do Hack. Este README descreve o montador completo e aponta para a documentação detalhada de cada módulo.

## Sumário

- [Autores](#autores)
- [Material de referência](#material-de-referência)
- [Requisitos](#requisitos)
- [Arquivos de build](#arquivos-de-build)
- [Como compilar e executar](#como-compilar-e-executar)
- [Como rodar no CPU Emulator](#como-rodar-no-cpu-emulator)
- [Funcionalidades](#funcionalidades)
- [Testes e validação](#testes-e-validação)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Documentação detalhada](#documentação-detalhada)
- [Decisões de projeto](#decisões-de-projeto)
- [Limitações conhecidas](#limitações-conhecidas)
- [Desafios e aprendizados](#desafios-e-aprendizados)
- [Uso de inteligência artificial](#uso-de-inteligência-artificial)
- [Vídeo de Apresentação](#vídeo-de-apresentação)
- [Licença](#licença)

## Autores

- ANTONIO LUCAS DA SILVA VALE | 20250013480
- HIGOR PINHEIRO COSTA | 20250013695

## Material de referência

Três fontes aparecem ao longo deste repositório.

A primeira é o livro didático da disciplina, *Compiladores com Nand2Tetris*, escrito pelo grupo LambdaGeo da UFMA e publicado em [lambdageo-edu.github.io](https://lambdageo-edu.github.io). O capítulo 15, "Construindo o Assembler", traz a teoria e a arquitetura do montador, o capítulo 11 e o apêndice C especificam o Assembly Hack, e o apêndice D apresenta as ferramentas. Neste repositório, a palavra tutorial se refere ao capítulo 15.

A segunda é o livro em que o tutorial se baseia, *The Elements of Computing Systems*, de Noam Nisan e Shimon Schocken, publicado pela MIT Press. O livro é a base do curso Nand2Tetris e divide o conteúdo em projetos numerados. O montador é o Project 6, tratado no capítulo 6 do livro.

A terceira é o pacote de software que os autores do livro distribuem no site [nand2tetris.org](https://www.nand2tetris.org/). O pacote traz os programas de teste do Project 6 e as ferramentas oficiais, entre elas o Assembler de referência e o CPU Emulator.

A dupla também consultou a implementação [lambdageo-edu/hackassembler-go](https://github.com/lambdageo-edu/hackassembler-go), um montador em Go publicado pelo mesmo grupo LambdaGeo, para comparar a organização dos módulos.

## Requisitos

O projeto usa Java 17 ou superior. A dupla escolheu Java porque já tinha usado a linguagem no [jackcompiler](https://github.com/higorcos/jackcompiler) e no [vmtranslator](https://github.com/luc4svale/vmtranslator), o compilador Jack que os dois escreveram nas unidades anteriores da disciplina e o tradutor da máquina virtual que escreveram logo antes deste projeto, e pôde reaproveitar a organização de build, testes e validação desses projetos.

Não é preciso instalar o Maven, porque o repositório traz o Maven Wrapper, que baixa o Maven 3.9.16 na primeira execução. No Linux e no macOS, os comandos usam o script `./mvnw`. No Windows, o equivalente é o `mvnw.cmd`. O script de validação, `scripts/validate.sh`, precisa de um terminal bash, como o Git Bash ou o WSL no Windows.

## Arquivos de build

| Arquivo | Papel |
| --- | --- |
| `pom.xml` | Configura o Maven. Define o Java 17, a dependência do JUnit 5 para os testes e o plugin que gera o `target/assembler.jar` com a classe `main.Main` como ponto de entrada |
| `mvnw` e `mvnw.cmd` | Os scripts do Maven Wrapper, para Linux e macOS e para Windows |
| `.mvn/wrapper/` | A configuração do Maven Wrapper, com a versão do Maven que ele baixa |
| `.gitignore` | Deixa fora do Git as classes compiladas, as saídas geradas, os arquivos `.hack` e os arquivos de IDE |
| `.gitattributes` | Mantém os scripts com fim de linha LF e preserva sem conversão os arquivos de teste e das ferramentas |

## Como compilar e executar

O `package` roda os testes antes de montar o jar.

```bash
./mvnw package
java -jar target/assembler.jar caminho/Prog.asm
```

O montador grava o `Prog.hack` na mesma pasta do `Prog.asm` e imprime o caminho completo do arquivo gerado. Para não misturar arquivos gerados com os testes oficiais, o exemplo abaixo copia o teste para `output/`, uma pasta que o Git ignora.

```bash
mkdir -p output/max
cp src/test/resources/projects/6/max/Max.asm output/max/
java -jar target/assembler.jar output/max/Max.asm
```

O começo do `Max.hack` fica assim. A primeira linha é `@R0`, e a segunda é `D=M`.

```
0000000000000000
1111110000010000
0000000000000001
1111010011010000
```

O `.hack` sai sempre com fim de linha LF, o mesmo formato do Assembler de referência, mesmo quando o `.asm` usa CRLF, como os arquivos do pacote.

### Erros

Diante de um erro, o montador mostra o arquivo, a linha do `.asm` e o problema, termina com código 1 e não grava o `.hack`.

```
error: Bad.asm: line 2: unknown comp 'D*A'
error: Bad.asm: line 7: incomplete instruction 'D='
error: Bad.asm: line 4: label 'LOOP' already defined
error: Bad.asm: line 9: address 40000 out of range 0 to 32767
```

Um caminho que não existe, ou um arquivo sem a extensão `.asm`, gera a mensagem `input must be a .asm file`.

## Como rodar no CPU Emulator

O CPU Emulator faz parte do pacote de software do Nand2Tetris e não está neste repositório, porque a validação não precisa dele. Com o pacote extraído, o script `tools/CPUEmulator.sh` do pacote abre a janela do emulador.

1. Monte o programa com o assembler. O `./scripts/validate.sh` monta os sete testes de uma vez em `output/`.
2. No CPU Emulator, carregue o `.hack` pelo menu *File*, opção *Load Program*.
3. Prepare a memória quando o programa pede. No `Max`, ponha valores em `RAM[0]` e `RAM[1]`. No `Rect`, ponha a altura do retângulo em `RAM[0]`.
4. Clique em *Run* e confira o resultado. O `Add` deixa 5 em `RAM[0]`, o `Max` deixa o maior valor em `RAM[2]`, o `Rect` desenha o retângulo no canto superior esquerdo da tela, e o `Pong` começa o jogo, controlado pelas setas do teclado.

## Funcionalidades

- Instruções de endereço com número decimal de 0 a 32767
- Instruções de cálculo com os 28 valores de `comp`, os 8 de `dest` e os 8 de `jump` da especificação
- `DM` e `ADM` aceitos como sinônimos de `MD` e `AMD`
- Comentários de linha inteira e no fim da linha, linhas vazias, espaços e tabulações em qualquer posição
- Os 23 símbolos pré-definidos do Hack
- Rótulos declarados com `(XXX)`, inclusive usados antes da declaração
- Variáveis alocadas a partir de `RAM[16]`, na ordem em que aparecem pela primeira vez
- Mensagens de erro com o arquivo e a linha para instrução incompleta, mnemônico desconhecido, endereço inválido ou fora do limite e rótulo repetido

## Testes e validação

O Maven roda os testes automatizados com JUnit 5.

```bash
./mvnw test
```

O resumo do Maven mostra os 32 testes passando. São 9 do `Parser`, 8 do `Code`, 5 da `SymbolTable` e 10 do `Main`.

```
[INFO] Tests run: 32, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

O script `validate.sh` compila o jar e roda os sete testes oficiais do Project 6. Para cada teste, ele copia o `.asm` para `output/`, monta a cópia com o assembler, monta outra cópia em `output/reference/` com o Assembler de referência da pasta `tools/` e compara os dois `.hack` byte a byte. Depois, confere se `Max`, `Rect` e `Pong` geraram exatamente o mesmo `.hack` que as versões sem símbolos `MaxL`, `RectL` e `PongL`. O script mostra uma linha OK ou FAIL por verificação, com o motivo da falha, e os arquivos de `src/test/resources` não mudam.

```bash
./scripts/validate.sh
```

```
OK   6/add/Add
OK   6/max/MaxL
OK   6/rect/RectL
OK   6/pong/PongL
OK   6/max/Max
OK   6/rect/Rect
OK   6/pong/Pong
OK   6/max/Max = MaxL
OK   6/rect/Rect = RectL
OK   6/pong/Pong = PongL
10/10 OK
```

| Teste | Etapa | O que exercita | Resultado |
| --- | --- | --- | --- |
| `add/Add` | 1 | `RAM[0] = 2 + 3`, sem símbolos | idêntico à referência |
| `max/MaxL` | 1 | Maior entre `RAM[0]` e `RAM[1]`, com números no lugar dos símbolos | idêntico à referência |
| `rect/RectL` | 1 | Retângulo na tela, com números no lugar dos símbolos | idêntico à referência |
| `pong/PongL` | 1 | O jogo Pong, com 27483 instruções | idêntico à referência |
| `max/Max` | 2 | Rótulos e os símbolos pré-definidos `R0`, `R1` e `R2` | idêntico à referência e ao `MaxL` |
| `rect/Rect` | 2 | Rótulos, as variáveis `n` e `addr` e o símbolo `SCREEN` | idêntico à referência e ao `RectL` |
| `pong/Pong` | 2 | Milhares de rótulos e variáveis | idêntico à referência e ao `PongL` |

A tag `etapa1` marca o commit em que os quatro testes da primeira etapa passaram pela primeira vez.

### Instruções DM e ADM

O enunciado do projeto informa que `Rect.asm` e `Pong.asm` usam `DM=M-1` e `DM=M+1`, mas os arquivos do Project 6 distribuídos para o projeto usam `MD=M-1` e `MD=M+1`, e nenhum dos sete testes usa `DM` ou `ADM`. O Assembler de referência da pasta `tools/`, na versão 2.5, recusa `DM=M-1` com a mensagem `Destination expected`, e por isso não serve para conferir essas duas formas. O montador aceita as duas, e o teste `destAcceptsDmAndAdmAsSynonyms` do `CodeTest` confere que elas geram os mesmos bits de `MD` e `AMD`.

## Estrutura do repositório

| Pasta | Conteúdo |
| --- | --- |
| `src/main/java/` | Os pacotes `parser`, `code`, `symboltable` e `main` |
| `src/test/java/` | Os testes JUnit, no mesmo pacote de cada classe |
| `src/test/resources/projects/6/` | Os sete programas de teste do Project 6, nas pastas `add`, `max`, `rect` e `pong` |
| `scripts/` | O `validate.sh` |
| `tools/` | O Assembler de referência do pacote de software do Nand2Tetris, com o `NOTICE.md` |
| `docs/` | A documentação detalhada |
| `output/` | As cópias dos testes e os `.hack` gerados pelo `validate.sh`, fora do Git |

O pacote `main` depende dos outros três, e `parser`, `code` e `symboltable` não dependem uns dos outros. A pasta de testes traz só os arquivos `.asm`, porque as referências são geradas a cada validação.

## Documentação detalhada

- [Parser](docs/parser.md)
- [Code](docs/code.md)
- [SymbolTable e as duas passagens](docs/symboltable.md)

Os documentos descrevem o funcionamento de cada módulo, os testes e as diferenças em relação ao tutorial.

## Decisões de projeto

O enunciado do projeto sugere as pastas `parser/`, `code/`, `symbol_table/` e `main/` e pede as boas práticas da linguagem escolhida. Em Java, nomes de pacote usam só letras minúsculas, sem sublinhado, e por isso a tabela de símbolos fica no pacote `symboltable`.

Os nomes da interface do `Parser` seguem o enunciado do projeto, com `hasMoreInstructions`, `instructionType` e `A_INSTRUCTION`. O tutorial usa os nomes da edição anterior do Nand2Tetris, `hasMoreCommands`, `commandType` e `A_COMMAND`.

O `Code` é uma classe sem estado, com métodos estáticos e as três tabelas em mapas imutáveis. Ele também converte o endereço de uma instrução de endereço para os 16 bits, com a conferência do limite de 32767, porque o enunciado trata essa conversão junto com as tabelas.

O `Parser` lê o arquivo inteiro no construtor e acusa as instruções malformadas antes de qualquer tradução. Além dos métodos do enunciado, ele tem o `lineNumber()`, que devolve a linha do `.asm` da instrução corrente e entra nas mensagens de erro do `Main`.

A segunda passagem cria um novo `Parser` para ler o arquivo do início, como no esboço do `Main` no tutorial. O `.hack` é montado em memória e só é gravado depois que as duas passagens terminam sem erro, e assim um erro nunca deixa um `.hack` incompleto.

O `validate.sh` gera as referências a cada execução com o Assembler do pacote, em vez de guardar arquivos `.hack` no repositório. A pasta `tools/` traz só os quatro arquivos de que esse Assembler precisa em linha de comando, levantados ao remover os outros um a um e conferir se ele continuava gerando o `.hack`.

## Limitações conhecidas

- O montador não confere os caracteres dos símbolos. Um nome que a especificação não aceita, como `a-b`, vira uma variável comum. Só um símbolo que começa com dígito é recusado, porque é lido como número.
- A alocação de variáveis não para em `RAM[16383]`. Um programa com mais de 16368 variáveis passaria a usar endereços da tela sem aviso.
- O montador não confere o tamanho do programa. Um programa com mais de 32768 instruções não cabe na ROM do Hack, e só um rótulo além desse limite é recusado, pelo limite de 32767 do endereço.

## Desafios e aprendizados

O ponto central do montador é a referência futura. Num programa como o `Max.asm`, a instrução `@ITSR0` aparece antes da declaração `(ITSR0)`, e numa leitura única o montador ainda não saberia o endereço do rótulo e o trataria como variável. A primeira passagem só registra os rótulos, e a segunda já encontra todos na tabela.

Um bit errado numa tabela não gera erro. Ele gera outra instrução válida, e o programa montado faz outra coisa. Por isso o `validate.sh` compara cada `.hack` com o do Assembler de referência e mostra a primeira linha diferente, o que leva direto à instrução com o bit trocado.

Os testes também mostraram uma divergência entre o enunciado e os arquivos distribuídos, descrita em [Instruções DM e ADM](#instruções-dm-e-adm). A dupla manteve as duas formas no montador e passou a cobri-las com testes unitários.

Os arquivos `.asm` do pacote usam fim de linha CRLF, e o Assembler de referência gera o `.hack` com LF. O `Parser` descarta o `\r`, e o `Main` grava o `.hack` sempre com LF, para que a comparação byte a byte funcione no Linux e no Windows.

## Uso de inteligência artificial

A dupla usou o Claude, assistente de IA da Anthropic, pelo site claude.ai com o recurso Projetos. O modelo foi o Claude Opus 5.5.

O livro da disciplina traz a teoria, as tabelas de codificação e a arquitetura do montador, mas não traz o código do montador passo a passo. A IA ajudou nas tarefas abaixo.

- Criar o tutorial a partir do livro da disciplina, com um passo a passo explicado para seguir na implementação.
- Sugerir a divisão do trabalho entre os integrantes e a sequência de commits, com as mensagens de cada um.
- Tirar dúvidas e aprofundar partes do livro, como a codificação das instruções e as duas passagens da tabela de símbolos.
- Preparar o script de validação contra o Assembler de referência.
- Escrever testes unitários com JUnit.
- Escrever e revisar a documentação, incluindo este README.

Tudo o que a IA sugeriu passou pelos testes descritos em [Testes e validação](#testes-e-validação) antes de entrar no repositório.

## Vídeo de Apresentação

[Vídeo de Apresentação](https://drive.google.com/file/d/14jLQ0luRBEInb9VLiCt6gEv5JRd4N8k8/view?usp=sharing)

## Licença

O código do projeto está sob a licença MIT, conforme o arquivo [LICENSE](LICENSE). A pasta `tools/` fica fora dessa licença. A origem das ferramentas e as declarações de licença do Nand2Tetris estão em [tools/NOTICE.md](tools/NOTICE.md).