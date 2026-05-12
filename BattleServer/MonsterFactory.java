import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MonsterFactory {

    private MonsterFactory() { }

    public static Map<String, Monster> createMonsters() {
        Map<String, Monster> monsters = new LinkedHashMap<>();

        // Pikachu
        monsters.put("pikachu", new Monster(
                "Pikachu",
                "electric",
                null,
                85,
                55,
                40,
                50,
                50,
                90,
                Arrays.asList(
                        new Attack("Mega-Punch", 20),
                        new Attack("Pay-Day", 10),
                        new Attack("Thunder-Punch", 19),
                        new Attack("Slam", 20)
                )
        ));

        // Charizard
        monsters.put("charizard", new Monster(
                "Charizard",
                "fire",
                "flying",
                128,
                84,
                78,
                109,
                85,
                100,
                Arrays.asList(
                        new Attack("Mega-Punch", 20),
                        new Attack("Fire-Punch", 19),
                        new Attack("Thunder-Punch", 19),
                        new Attack("Scratch", 10)
                )
        ));

        // Blastoise
        monsters.put("blastoise", new Monster(
                "Blastoise",
                "water",
                null,
                129,
                83,
                100,
                85,
                105,
                78,
                Arrays.asList(
                        new Attack("Mega-Punch", 20),
                        new Attack("Ice-Punch", 19),
                        new Attack("Mega-Kick", 30),
                        new Attack("Headbutt", 18)
                )
        ));

        // Venusaur
        monsters.put("venusaur", new Monster(
                "Venusaur",
                "grass",
                "poison",
                130,
                82,
                83,
                100,
                100,
                80,
                Arrays.asList(
                        new Attack("Cut", 12),
                        new Attack("Bind", 10),
                        new Attack("Vine-Whip", 11),
                        new Attack("Headbutt", 18)
                )
        ));

        // Gengar
        monsters.put("gengar", new Monster(
                "Gengar",
                "ghost",
                "poison",
                110,
                65,
                60,
                130,
                75,
                110,
                Arrays.asList(
                        new Attack("Mega-Punch", 20),
                        new Attack("Fire-Punch", 19),
                        new Attack("Ice-Punch", 19),
                        new Attack("Thunder-Punch", 19)
                )
        ));

        // Dragonite
        monsters.put("dragonite", new Monster(
                "Dragonite",
                "dragon",
                "flying",
                141,
                134,
                95,
                100,
                100,
                80,
                Arrays.asList(
                        new Attack("Mega-Punch", 20),
                        new Attack("Fire-Punch", 19),
                        new Attack("Ice-Punch", 19),
                        new Attack("Thunder-Punch", 19)
                )
        ));

        // Lucario
        monsters.put("lucario", new Monster(
                "Lucario",
                "fighting",
                "steel",
                120,
                110,
                70,
                115,
                70,
                90,
                Arrays.asList(
                        new Attack("Mega-Punch", 20),
                        new Attack("Ice-Punch", 19),
                        new Attack("Thunder-Punch", 19),
                        new Attack("Mega-Kick", 30)
                )
        ));

        // Greninja
        monsters.put("greninja", new Monster(
                "Greninja",
                "water",
                "dark",
                122,
                95,
                67,
                103,
                71,
                122,
                Arrays.asList(
                        new Attack("Pound", 10),
                        new Attack("Ice-Punch", 19),
                        new Attack("Cut", 12),
                        new Attack("Take-Down", 22)
                )
        ));

        // Snorlax
        monsters.put("snorlax", new Monster(
                "Snorlax",
                "normal",
                null,
                210,
                110,
                65,
                65,
                110,
                30,
                Arrays.asList(
                        new Attack("Mega-Punch", 20),
                        new Attack("Pay-Day", 10),
                        new Attack("Fire-Punch", 19),
                        new Attack("Ice-Punch", 19)
                )
        ));

        // Mewtwo
        monsters.put("mewtwo", new Monster(
                "Mewtwo",
                "psychic",
                null,
                156,
                110,
                90,
                154,
                90,
                130,
                Arrays.asList(
                        new Attack("Mega-Punch", 20),
                        new Attack("Pay-Day", 10),
                        new Attack("Fire-Punch", 19),
                        new Attack("Ice-Punch", 19)
                )
        ));

        return monsters;
    }

    public static Monster createMonsterByName(String monsterName) {
        if (monsterName == null) {
            return null;
        }

        Map<String, Monster> monsters = createMonsters();
        Monster prototype = monsters.get(monsterName.trim().toLowerCase());

        if (prototype == null) {
            return null;
        }

        return prototype.copy();
    }

    public static List<String> getAvailableMonsterNames() {
        List<String> names = new ArrayList<>();

        for (Monster monster : createMonsters().values()) {
            names.add(monster.getName());
        }

        return names;
    }

    public static String getAvailableMonstersProtocolMessage() {
        return "CREATURES " + String.join(" ", getAvailableMonsterNames());
    }

    public static boolean exists(String monsterName) {
        if (monsterName == null) {
            return false;
        }

        return createMonsters().containsKey(monsterName.trim().toLowerCase());
    }
}
