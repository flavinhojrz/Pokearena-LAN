# PokéArena LAN

Aplicação Cliente/Servidor desenvolvida em Java para a disciplina de Redes de Computadores. O sistema simula uma batalha por turnos inspirada em Pokémon, onde dois jogadores se conectam a um servidor, escolhem seus Pokémon e enviam comandos de ataque por meio de um protocolo textual próprio.

## 1. Objetivo

O objetivo da aplicação é demonstrar o funcionamento de uma arquitetura Cliente/Servidor utilizando sockets TCP em Java, com implementação de um protocolo de comunicação proprietário para coordenar a interação entre dois clientes e um servidor central.

A aplicação foi projetada para fins acadêmicos, priorizando clareza arquitetural, reprodutibilidade, protocolo próprio e funcionamento em terminal.

## 2. Estrutura do projeto

```txt
.
├── BattleServer/
│   ├── Server.java
│   ├── ClientHandler.java
│   ├── GameSession.java
│   ├── Pokemon.java
│   ├── PokemonFactory.java
│   └── Attack.java
│
├── BattleClient/
│   └── Client.java
│
├── Especificacao_Tecnica_PokeArena_Flavio_Oliveira.pdf
├── Makefile
└── README.md
```

## 3. Componentes da aplicação

### 3.1 BattleServer

O módulo `BattleServer` contém o servidor da aplicação e toda a lógica central da batalha.

Responsabilidades principais:

* Abrir uma porta TCP para receber conexões.
* Aguardar dois jogadores.
* Criar uma sessão de batalha.
* Criar uma thread para cada cliente conectado.
* Processar comandos do protocolo.
* Validar escolhas e ataques.
* Controlar turnos.
* Calcular dano.
* Enviar atualizações de estado para os clientes.
* Informar o resultado final da partida.

Arquivos principais:

| Arquivo               | Responsabilidade                                         |
| --------------------- | -------------------------------------------------------- |
| `Server.java`         | Inicializa o servidor, abre a porta e aceita conexões.   |
| `ClientHandler.java`  | Gerencia a comunicação com um cliente específico.        |
| `GameSession.java`    | Controla o estado da batalha, turnos, validações e dano. |
| `PokemonFactory.java` | Cria o catálogo de Pokémon disponíveis.                  |
| `Pokemon.java`        | Representa um Pokémon da batalha.                        |
| `Attack.java`         | Representa um ataque disponível para um Pokémon.         |

### 3.2 BattleClient

O módulo `BattleClient` contém o cliente utilizado pelos jogadores.

Responsabilidades principais:

* Conectar-se ao servidor usando host e porta.
* Ler comandos digitados pelo usuário.
* Enviar comandos ao servidor.
* Receber mensagens do servidor.
* Exibir respostas, estados da batalha, erros e resultado final.

Arquivo principal:

| Arquivo       | Responsabilidade                                                       |
| ------------- | ---------------------------------------------------------------------- |
| `Client.java` | Executa o cliente da aplicação e interage com o jogador pelo terminal. |

## 4. Requisitos

Para compilar e executar a aplicação, é necessário ter o JDK instalado.

Requisitos mínimos:

* Java JDK 8 ou superior.
* Terminal ou prompt de comando.
* `make`, caso deseje usar a execução rápida via Makefile.
* Sistema operacional Linux, Windows ou macOS.

A aplicação não depende de bibliotecas externas, banco de dados ou conexão com a internet durante a execução.

## 5. Como compilar

### 5.1 Compilação rápida com Makefile

A partir da raiz do projeto, execute:

```bash
make
```

Esse comando compila o servidor e o cliente, gerando os arquivos `.class` dentro da pasta `build/`.

Estrutura gerada:

```txt
build/
├── server/
└── client/
```

### 5.2 Compilar apenas o servidor

```bash
make server
```

### 5.3 Compilar apenas o cliente

```bash
make client
```

### 5.4 Compilação manual, sem Makefile

Servidor:

```bash
cd BattleServer
javac *.java
```

Cliente:

```bash
cd BattleClient
javac Client.java
```

## 6. Como executar

Para testar a aplicação localmente, utilize três terminais: um para o servidor e dois para os clientes.

### 6.1 Terminal 1 — executar o servidor com Makefile

Na raiz do projeto:

```bash
make run-server
```

Por padrão, o servidor usa a porta `5000`.

Para executar em outra porta:

```bash
make run-server PORT=6000
```

### 6.2 Terminal 2 — executar o Cliente 1 com Makefile

Na raiz do projeto:

```bash
make run-client
```

Por padrão, o cliente se conecta em `localhost:5000`.

Para informar host e porta:

```bash
make run-client HOST=localhost PORT=5000
```

### 6.3 Terminal 3 — executar o Cliente 2 com Makefile

Na raiz do projeto:

```bash
make run-client
```

Caso o servidor esteja em outro computador da mesma rede, substitua `localhost` pelo IP da máquina servidora.

Exemplo:

```bash
make run-client HOST=192.168.1.20 PORT=5000
```

### 6.4 Execução manual, sem Makefile

Servidor:

```bash
cd BattleServer
java Server 5000
```

Cliente 1:

```bash
cd BattleClient
java Client localhost 5000
```

Cliente 2:

```bash
cd BattleClient
java Client localhost 5000
```

## 7. Fluxo básico de uso

Após iniciar o servidor e os dois clientes, execute os comandos abaixo.

### 7.1 Login dos jogadores

No Cliente 1:

```txt
LOGIN flavio
```

No Cliente 2:

```txt
LOGIN mario
```

Após os dois jogadores realizarem login, o servidor enviará a lista de Pokémon disponíveis.

### 7.2 Escolha dos Pokémon

No Cliente 1:

```txt
CHOOSE Charizard
```

No Cliente 2:

```txt
CHOOSE Lucario
```

Quando os dois jogadores escolherem seus Pokémon, o servidor iniciará a batalha e informará o estado inicial.

### 7.3 Ataques

O jogador do turno deve enviar um comando de ataque. Exemplo:

```txt
ATTACK Fire-Punch
```

ou:

```txt
ATTACK Ice-Punch
```

O nome do ataque deve corresponder a um dos ataques enviados pelo servidor na mensagem `ATTACKS`.

### 7.4 Encerramento

A batalha termina quando o HP de um dos Pokémon chega a zero. O servidor envia uma mensagem `RESULT` informando o vencedor.

Também é possível sair manualmente com:

```txt
QUIT
```

## 8. Protocolo da aplicação

A comunicação entre cliente e servidor é feita por meio de um protocolo textual próprio executado sobre TCP.

Cada mensagem é enviada em uma linha. A sintaxe geral é:

```txt
COMANDO argumento
```

Exemplos:

```txt
LOGIN flavio
CHOOSE Pikachu
ATTACK Thunder-Punch
```

### 8.1 Mensagens enviadas pelo cliente

| Mensagem         | Significado                                  |
| ---------------- | -------------------------------------------- |
| `LOGIN nome`     | Identifica o jogador no servidor.            |
| `CHOOSE pokemon` | Escolhe o Pokémon que será usado na batalha. |
| `ATTACK ataque`  | Solicita a execução de um ataque.            |
| `QUIT`           | Encerra a participação do cliente na sessão. |

### 8.2 Mensagens enviadas pelo servidor

| Mensagem                    | Significado                                            |
| --------------------------- | ------------------------------------------------------ |
| `WELCOME PokéArena_LAN`     | Mensagem inicial enviada ao cliente conectado.         |
| `OK logged`                 | Confirma que o login foi aceito.                       |
| `WAIT opponent`             | Informa que o servidor está aguardando outro jogador.  |
| `MATCH_FOUND opponent=nome` | Informa que a partida foi formada.                     |
| `CREATURES lista`           | Envia a lista de Pokémon disponíveis.                  |
| `OK chosen pokemon`         | Confirma a escolha do Pokémon.                         |
| `BATTLE_START ...`          | Informa o início da batalha.                           |
| `ATTACKS ataque:dano ...`   | Envia os ataques disponíveis para o jogador.           |
| `HIT ...`                   | Informa que um ataque foi executado e o dano causado.  |
| `STATE ...`                 | Informa o estado atual da batalha.                     |
| `RESULT winner=nome`        | Informa o vencedor da partida.                         |
| `ERROR motivo`              | Informa erro de comando, regra ou estado da aplicação. |

### 8.3 Exemplos de erros tratados

| Erro                        | Situação                                             |
| --------------------------- | ---------------------------------------------------- |
| `ERROR invalid_command`     | Comando desconhecido.                                |
| `ERROR missing_player_name` | Comando `LOGIN` sem nome.                            |
| `ERROR login_required`      | Tentativa de escolher Pokémon antes dos dois logins. |
| `ERROR invalid_creature`    | Pokémon escolhido não existe.                        |
| `ERROR battle_not_started`  | Tentativa de atacar antes do início da batalha.      |
| `ERROR not_your_turn`       | Jogador tentou atacar fora do seu turno.             |
| `ERROR invalid_attack`      | Ataque informado não pertence ao Pokémon.            |
| `ERROR battle_finished`     | Tentativa de ação após o fim da batalha.             |

## 9. Exemplo de sessão

```txt
Cliente 1 -> Servidor: LOGIN flavio
Servidor -> Cliente 1: OK logged
Servidor -> Cliente 1: WAIT opponent

Cliente 2 -> Servidor: LOGIN mario
Servidor -> Cliente 2: OK logged

Servidor -> Cliente 1: MATCH_FOUND opponent=mario
Servidor -> Cliente 2: MATCH_FOUND opponent=flavio

Servidor -> ambos: CREATURES Charizard Pikachu Lucario

Cliente 1 -> Servidor: CHOOSE Charizard
Cliente 2 -> Servidor: CHOOSE Lucario

Servidor -> ambos: BATTLE_START ... turn=flavio

Cliente 1 -> Servidor: ATTACK Thunder-Punch
Servidor -> ambos: HIT attacker=flavio attack=Thunder-Punch damage=...
Servidor -> ambos: STATE ... turn=mario
```

## 10. Testes recomendados

Antes da entrega, recomenda-se executar os seguintes testes:

| Teste                | Entrada                                              | Resultado esperado                               |
| -------------------- | ---------------------------------------------------- | ------------------------------------------------ |
| Conexão correta      | `make run-client`                                    | Cliente conecta ao servidor.                     |
| Porta incorreta      | `make run-client PORT=6000` sem servidor nessa porta | Cliente não conecta.                             |
| Login válido         | `LOGIN flavio`                                       | Servidor responde `OK logged`.                   |
| Escolha válida       | `CHOOSE Charizard`                                   | Servidor responde `OK chosen Charizard`.         |
| Escolha inválida     | `CHOOSE Inexistente`                                 | Servidor responde `ERROR invalid_creature`.      |
| Ataque válido        | `ATTACK Thunder-Punch`                                | Servidor envia `HIT` e `STATE`.                  |
| Ataque inválido      | `ATTACK ataque_invalido`                             | Servidor responde `ERROR invalid_attack`.        |
| Ataque fora do turno | Ataque enviado pelo jogador errado                   | Servidor responde `ERROR not_your_turn`.         |
| Encerramento         | `QUIT`                                               | Servidor encerra a sessão e informa o resultado. |

## 11. Reprodutibilidade

A aplicação foi desenvolvida para ser reproduzida em qualquer ambiente com JDK instalado.

Pontos importantes:

* Não há dependência de banco de dados.
* Não há dependência de bibliotecas externas.
* Não há dependência de internet durante a execução.
* Os Pokémon e ataques estão definidos estaticamente no código.
* A porta pode ser configurada por argumento de linha de comando.
* A execução pode ser feita localmente com `localhost`.
* O `Makefile` permite compilar e executar o projeto.

## 12. Limpeza dos arquivos compilados

Para remover a pasta `build/` e arquivos `.class`, execute:

```bash
make clean
```

## 13. Limitações conhecidas

A versão atual possui algumas limitações:

* Suporta apenas dois jogadores por execução do servidor.
* Suporta uma única batalha por execução.
* O cliente utiliza comandos textuais manuais, sem interface gráfica.
* Não possui autenticação real de usuários.
* Não possui persistência em banco de dados.
* Não possui reconexão automática em caso de queda.
* Não possui criptografia na comunicação.

## 14. Autoria

Aluno: Flávio Oliveira Silva Júnior
Curso: Ciência da Computação
Instituição: Universidade Federal do Rio Grande do Norte
Ano: 2026
