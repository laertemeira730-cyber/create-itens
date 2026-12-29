# Create Itens

Mod para Minecraft 1.20.1 Forge que permite criar ferramentas com texturas desenhadas em 16×16 e raridade de 1 a 10.

## Como usar

1. Crie o **Kit de Criação** com papel, graveto e corante preto, ou obtenha-o na aba criativa.
2. Clique com o botão direito para abrir o editor.
3. Escolha o tipo da ferramenta no botão de tipo.
4. Desenhe usando a paleta ou abra o **Seletor de cores** para escolher cores com degradê real. Use o botão com o **ícone de borracha** para apagar pixels. O círculo e o seletor mantêm o formato pixelado.
5. Clique em **Criar item** para girar a roleta de raridade.
6. Quando a roleta parar, escolha uma habilidade disponível no menu.

O desenho, a raridade e a habilidade selecionada ficam salvos no NBT do item. A textura personalizada é renderizada pelo cliente.

## Habilidades

- O menu lista **20 habilidades**, mas apenas as compatíveis com o item e a raridade podem ser selecionadas.
- Com **raridade 1**, há apenas **3 habilidades nível 1** disponíveis.
- O **roxo** da roleta pode resultar em **raridade 8, 9 ou 10**.
- **Aspecto Flamejante** é exclusivo de espadas e exige raridade 4 ou maior.
- **Cortador de Gemas** dá chance de dropar uma gema extra — diamante, esmeralda, redstone ou ametista — ao quebrar minérios.
- Raridades maiores também aumentam dano, velocidade de mineração e durabilidade.

## Build

Requer Java 17.

```bash
./gradlew build
```

O JAR fica em `build/libs`.
