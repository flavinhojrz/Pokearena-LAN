public class GameSession {

    private ClientHandler player1;
    private ClientHandler player2;

    private String player1Name;
    private String player2Name;

    private Monster player1Monster;
    private Monster player2Monster;

    private int currentTurn;

    private boolean battleStarted;
    private boolean battleFinished;

    public synchronized void setPlayers(ClientHandler player1, ClientHandler player2) {
        this.player1 = player1;
        this.player2 = player2;

        this.currentTurn = 1;
        this.battleStarted = false;
        this.battleFinished = false;
    }

    public synchronized void handleCommand(ClientHandler sender, String rawCommand) {
        if (rawCommand == null || rawCommand.isBlank()) {
            sender.sendMessage("ERROR empty_command");
            return;
        }

        String[] parts = rawCommand.trim().split("\\s+", 2);
        String command = parts[0].toUpperCase();
        String argument = parts.length > 1 ? parts[1].trim() : "";

        switch (command) {
            case "LOGIN" ->
                handleLogin(sender, argument);

            case "CHOOSE" ->
                handleChoose(sender, argument);

            case "ATTACK" ->
                handleAttack(sender, argument);

            case "QUIT" ->
                handleQuit(sender);

            default ->
                sender.sendMessage("ERROR invalid_command");
        }
    }

    private void handleLogin(ClientHandler sender, String playerName) {
        if (playerName.isBlank()) {
            sender.sendMessage("ERROR missing_player_name");
            return;
        }

        int playerNumber = getPlayerNumber(sender);

        switch (playerNumber) {
            case 1 -> {
                player1Name = sanitizeName(playerName);
                sender.sendMessage("OK logged");
            }
            case 2 -> {
                player2Name = sanitizeName(playerName);
                sender.sendMessage("OK logged");
            }
            default -> {
                sender.sendMessage("ERROR player_not_in_session");
                return;
            }
        }

        if (player1Name == null || player2Name == null) {
            sender.sendMessage("WAIT opponent");
            return;
        }

        notifyMatchFound();
        sendAvailableCreatures();
    }

    private void handleChoose(ClientHandler sender, String monsterName) {
        if (!bothPlayersLogged()) {
            sender.sendMessage("ERROR login_required");
            return;
        }

        if (monsterName.isBlank()) {
            sender.sendMessage("ERROR missing_creature_name");
            return;
        }

        if (battleStarted) {
            sender.sendMessage("ERROR battle_already_started");
            return;
        }

        Monster selectedMonster = MonsterFactory.createMonsterByName(monsterName);

        if (selectedMonster == null) {
            sender.sendMessage("ERROR invalid_creature");
            return;
        }

        int playerNumber = getPlayerNumber(sender);

        switch (playerNumber) {
            case 1 -> {
                player1Monster = selectedMonster;
                sender.sendMessage("OK chosen " + selectedMonster.getName());
            }
            case 2 -> {
                player2Monster = selectedMonster;
                sender.sendMessage("OK chosen " + selectedMonster.getName());
            }
            default -> {
                sender.sendMessage("ERROR player_not_in_session");
                return;
            }
        }

        if (player1Monster != null && player2Monster != null) {
            startBattle();
        }
    }

    private void handleAttack(ClientHandler sender, String attackName) {
        if (!battleStarted) {
            sender.sendMessage("ERROR battle_not_started");
            return;
        }

        if (battleFinished) {
            sender.sendMessage("ERROR battle_finished");
            return;
        }

        if (attackName.isBlank()) {
            sender.sendMessage("ERROR missing_attack_name");
            return;
        }

        int playerNumber = getPlayerNumber(sender);

        if (playerNumber != currentTurn) {
            sender.sendMessage("ERROR not_your_turn");
            return;
        }

        Monster attacker = getMonsterByPlayerNumber(playerNumber);
        Monster defender = getOpponentMonsterByPlayerNumber(playerNumber);

        String attackerName = getNameByPlayerNumber(playerNumber);

        Attack selectedAttack = attacker.findAttackByName(attackName);

        if (selectedAttack == null) {
            sender.sendMessage("ERROR invalid_attack");
            return;
        }

        int damage = calculateDamage(attacker, defender, selectedAttack);
        defender.receiveDamage(damage);

        broadcast("HIT attacker=" + attackerName
                + " creature=" + attacker.getName()
                + " attack=" + selectedAttack.getName()
                + " damage=" + damage);

        if (defender.isDefeated()) {
            battleFinished = true;
            broadcast(buildStateMessage());
            broadcast("RESULT winner=" + attackerName);
            return;
        }

        changeTurn();
        broadcast(buildStateMessage());
    }

    private void handleQuit(ClientHandler sender) {
        int playerNumber = getPlayerNumber(sender);

        switch (playerNumber) {
            case 1 -> {
                battleFinished = true;
                broadcast("RESULT winner=" + safeName(player2Name) + " reason=opponent_quit");
            }
            case 2 -> {
                battleFinished = true;
                broadcast("RESULT winner=" + safeName(player1Name) + " reason=opponent_quit");
            }
            default ->
                sender.sendMessage("ERROR player_not_in_session");
        }
    }

    private void notifyMatchFound() {
        player1.sendMessage("MATCH_FOUND opponent=" + player2Name);
        player2.sendMessage("MATCH_FOUND opponent=" + player1Name);
    }

    private void sendAvailableCreatures() {
        String message = MonsterFactory.getAvailableMonstersProtocolMessage();

        player1.sendMessage(message);
        player2.sendMessage(message);
    }

    private void startBattle() {
        battleStarted = true;

        if (player1Monster.getSpeed() >= player2Monster.getSpeed()) {
            currentTurn = 1;
        } else {
            currentTurn = 2;
        }

        broadcast("BATTLE_START "
                + "p1=" + player1Name
                + " creature1=" + player1Monster.getName()
                + " hp1=" + player1Monster.getCurrentHp()
                + " p2=" + player2Name
                + " creature2=" + player2Monster.getName()
                + " hp2=" + player2Monster.getCurrentHp()
                + " turn=" + getNameByPlayerNumber(currentTurn));

        broadcast(buildStateMessage());

        sendAttacksToPlayer(player1, player1Monster);
        sendAttacksToPlayer(player2, player2Monster);
    }

    private void sendAttacksToPlayer(ClientHandler player, Monster monster) {
        StringBuilder builder = new StringBuilder();
        builder.append("ATTACKS");

        for (Attack move : monster.getAttacks()) {
            builder.append(" ")
                    .append(move.getName())
                    .append(":")
                    .append(move.getDamage());
        }

        player.sendMessage(builder.toString());
    }

    private int calculateDamage(Monster attacker, Monster defender, Attack selectedAttack) {
        int baseDamage = selectedAttack.getDamage();

        int attackBonus = attacker.getAttack() / 10;
        int defenseReduction = defender.getDefense() / 15;

        int finalDamage = baseDamage + attackBonus - defenseReduction;

        if (finalDamage < 5) {
            finalDamage = 5;
        }

        return finalDamage;
    }

    private String buildStateMessage() {
        return "STATE "
                + "p1=" + safeName(player1Name)
                + " creature1=" + player1Monster.getName()
                + " hp1=" + player1Monster.getCurrentHp()
                + "/" + player1Monster.getMaxHp()
                + " p2=" + safeName(player2Name)
                + " creature2=" + player2Monster.getName()
                + " hp2=" + player2Monster.getCurrentHp()
                + "/" + player2Monster.getMaxHp()
                + " turn=" + getNameByPlayerNumber(currentTurn);
    }

    private void changeTurn() {
        if (currentTurn == 1) {
            currentTurn = 2;
        } else {
            currentTurn = 1;
        }
    }

    private int getPlayerNumber(ClientHandler handler) {
        if (handler == player1) {
            return 1;
        }

        if (handler == player2) {
            return 2;
        }

        return -1;
    }

    private Monster getMonsterByPlayerNumber(int playerNumber) {
        if (playerNumber == 1) {
            return player1Monster;
        }

        return player2Monster;
    }

    private Monster getOpponentMonsterByPlayerNumber(int playerNumber) {
        if (playerNumber == 1) {
            return player2Monster;
        }

        return player1Monster;
    }

    private String getNameByPlayerNumber(int playerNumber) {
        if (playerNumber == 1) {
            return safeName(player1Name);
        }

        if (playerNumber == 2) {
            return safeName(player2Name);
        }

        return "unknown";
    }

    private boolean bothPlayersLogged() {
        return player1Name != null && player2Name != null;
    }

    private String sanitizeName(String name) {
        return name.trim().replaceAll("\\s+", "_");
    }

    private String safeName(String name) {
        if (name == null || name.isBlank()) {
            return "unknown";
        }

        return name;
    }

    private void broadcast(String message) {
        player1.sendMessage(message);
        player2.sendMessage(message);
    }
}
