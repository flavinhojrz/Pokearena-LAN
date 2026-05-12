import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PokemonFactory {

    private PokemonFactory() { }

    public static Map<String, Pokemon> createPokemons() {
        Map<String, Pokemon> pokemons = new LinkedHashMap<>();

        // Pikachu
        pokemons.put("pikachu", new Pokemon(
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
        pokemons.put("charizard", new Pokemon(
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
        pokemons.put("blastoise", new Pokemon(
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
        pokemons.put("venusaur", new Pokemon(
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
        pokemons.put("gengar", new Pokemon(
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
        pokemons.put("dragonite", new Pokemon(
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
        pokemons.put("lucario", new Pokemon(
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
        pokemons.put("greninja", new Pokemon(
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
        pokemons.put("snorlax", new Pokemon(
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
        pokemons.put("mewtwo", new Pokemon(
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

        return pokemons;
    }

    public static Pokemon createPokemonByName(String pokemonName) {
        if (pokemonName == null) {
            return null;
        }

        Map<String, Pokemon> pokemons = createPokemons();
        Pokemon prototype = pokemons.get(pokemonName.trim().toLowerCase());

        if (prototype == null) {
            return null;
        }

        return prototype.copy();
    }

    public static List<String> getAvailablePokemonNames() {
        List<String> names = new ArrayList<>();

        for (Pokemon Pokemon : createPokemons().values()) {
            names.add(Pokemon.getName());
        }

        return names;
    }

    public static String getAvailablePokemonsProtocolMessage() {
        return "CREATURES " + String.join(" ", getAvailablePokemonNames());
    }

    public static boolean exists(String pokemonName) {
        if (pokemonName == null) {
            return false;
        }

        return createPokemons().containsKey(pokemonName.trim().toLowerCase());
    }
}
