# Create Itens

Mod para Minecraft 1.20.1 Forge que permite criar ferramentas com texturas desenhadas em 16×16 e raridade de 1 a 10.

## Como usar

1. Crie o **Kit de Criação** com papel, graveto e corante preto, ou obtenha-o na aba criativa.
2. Clique com o botão direito para abrir o editor.
3. Escolha o tipo da ferramenta no botão de tipo.
4. Desenhe usando a paleta. A primeira cor da paleta apaga pixels.
5. Clique em **Criar item**. O servidor sorteia a raridade e entrega a ferramenta.

O desenho e a raridade ficam salvos no NBT do item. A textura personalizada é renderizada pelo cliente.

## Habilidades

- Raridade 3+: **Pressa III** por 10 segundos ao quebrar blocos.
- Raridade 5+: quebrar uma área **4×4** do mesmo bloco, exceto enquanto agacha.
- Raridade 7+: ataques incendiários.
- Raridades maiores também aumentam dano, velocidade de mineração e durabilidade.

## Build

Requer Java 17.

```bash
./gradlew build
```

O JAR fica em `build/libs`.
