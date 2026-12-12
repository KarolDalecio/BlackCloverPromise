# Black Clover | The Promise

Projeto de arte digital animada em Java, inspirado na promessa de Asta e Yuno em Black Clover.

Uma única matriz visual é processada em três estilos: ASCII colorido, pontilhismo e grãos de areia. A cena apresenta partículas luminosas pulsantes e deslocamento suave na região do céu.

## Preview

### ASCII colorido
![ASCII](preview-1.png)

### Pontilhismo
![Pontilhismo](preview-2.png)

### Grãos de areia
![Grãos de areia](preview-3.png)

## Tecnologias

- Java 21 (versão recomendada)
- Swing e Java 2D
- BufferedImage e renderização procedural
- Sem bibliotecas externas

## Execução

Na raiz do repositório, com o JDK instalado:

```sh
javac BlackCloverPromise.java
java BlackCloverPromise
```

## Controles

| Tecla | Ação |
| --- | --- |
| 1 | ASCII colorido |
| 2 | Pontilhismo |
| 3 | Grãos de areia |
| Espaço | Pausar ou continuar |
| S | Salvar quadro atual em PNG |

## Exportação das prévias

```sh
java BlackCloverPromise --preview
```

O comando exporta os três estilos no instante inicial da animação, sem abrir a janela. Os arquivos existentes com os mesmos nomes são substituídos.

## Implementação

A animação utiliza um ciclo de 24 segundos e um temporizador de 50 ms (20 FPS nominais). O movimento do céu é produzido por deslocamento localizado de pixels. Os vagalumes utilizam gradientes radiais e funções periódicas para movimento e luminosidade. O ASCII utiliza caracteres monoespaçados e correção de gama; o pontilhismo utiliza círculos coloridos; a granulação utiliza variações determinísticas de intensidade.

## Estrutura

```text
BlackCloverPromise/
├── BlackCloverPromise.java
├── assets/
│   ├── scene.png
│   └── fireflies.txt
├── preview-1.png
├── preview-2.png
├── preview-3.png
├── README.md
└── .gitignore
```

## Créditos

Projeto de estudo de renderização e animação. Black Clover e seus personagens pertencem aos respectivos titulares de direitos. Projeto não oficial.
