import requests
import time

POKEMONS = [
    "bulbasaur",
    "ivysaur",
    "venusaur",
    "charmander",
    "charmeleon",
    "charizard",
    "squirtle",
    "wartortle",
    "blastoise",
    "caterpie",
    "metapod",
    "butterfree",
    "weedle",
    "kakuna",
    "beedrill",
    "pidgey",
    "pidgeotto",
    "pidgeot",
    "rattata",
    "raticate",
    "spearow",
    "fearow",
    "ekans",
    "arbok",
    "pikachu",
    "raichu",
    "sandshrew",
    "sandslash",
    "nidoran-f",
    "nidorina",
    "nidoqueen",
    "nidoran-m",
    "nidorino",
    "nidoking",
    "clefairy",
    "clefable",
    "vulpix",
    "ninetales",
    "jigglypuff",
    "wigglytuff",
    "zubat",
    "golbat",
    "oddish",
    "gloom",
    "vileplume",
    "paras",
    "parasect",
    "venonat",
    "venomoth",
    "diglett"
]


BASE_URL = "https://pokeapi.co/api/v2"


def java_string(value):
    return f'"{value}"'


def java_nullable_string(value):
    if value is None:
        return "null"
    return java_string(value)


def format_name(name):
    return "-".join(part.capitalize() for part in name.split("-"))


def get_json(url):
    response = requests.get(url, timeout=20)
    response.raise_for_status()
    return response.json()


def get_pokemon_data(name):
    url = f"{BASE_URL}/pokemon/{name.lower()}"
    return get_json(url)


def get_move_data(move_url):
    return get_json(move_url)


def extract_stats(pokemon_json):
    stats = {}

    for stat_info in pokemon_json["stats"]:
        stat_name = stat_info["stat"]["name"]
        base_stat = stat_info["base_stat"]
        stats[stat_name] = base_stat

    return {
        "hp": stats.get("hp", 50),
        "attack": stats.get("attack", 50),
        "defense": stats.get("defense", 50),
        "special_attack": stats.get("special-attack", 50),
        "special_defense": stats.get("special-defense", 50),
        "speed": stats.get("speed", 50),
    }


def extract_types(pokemon_json):
    ordered_types = sorted(pokemon_json["types"], key=lambda item: item["slot"])
    type_names = [item["type"]["name"] for item in ordered_types]

    primary_type = type_names[0] if len(type_names) > 0 else "normal"
    secondary_type = type_names[1] if len(type_names) > 1 else None

    return primary_type, secondary_type


def calculate_game_hp(base_hp):
    # HP da PokéAPI costuma ser baixo para uma batalha simples.
    # Aqui aumentamos um pouco para a partida durar mais turnos.
    return base_hp + 50


def calculate_game_damage(move_power):
    # O poder original de alguns golpes é alto demais para o nosso jogo.
    # Então reduzimos para um dano mais equilibrado.
    damage = round(move_power / 4)

    if damage < 10:
        damage = 10

    if damage > 35:
        damage = 35

    return damage


def extract_attacks(pokemon_json, max_attacks=4):
    attacks = []
    seen = set()

    for move_info in pokemon_json["moves"]:
        move_name = move_info["move"]["name"]

        if move_name in seen:
            continue

        move_url = move_info["move"]["url"]

        try:
            move_json = get_move_data(move_url)
        except requests.RequestException:
            continue

        power = move_json.get("power")

        if power is None or power <= 0:
            continue

        damage = calculate_game_damage(power)

        attacks.append({
            "name": format_name(move_name),
            "damage": damage,
            "original_power": power
        })

        seen.add(move_name)

        if len(attacks) >= max_attacks:
            break

        time.sleep(0.15)

    return attacks


def generate_java_monster_line(pokemon_name, pokemon_json):
    stats = extract_stats(pokemon_json)
    primary_type, secondary_type = extract_types(pokemon_json)
    attacks = extract_attacks(pokemon_json)

    if len(attacks) == 0:
        attacks = [
            {"name": "Tackle", "damage": 10, "original_power": 40}
        ]

    max_hp = calculate_game_hp(stats["hp"])

    attack_lines = []
    for attack in attacks:
        attack_lines.append(
            f'                new Attack("{attack["name"]}", {attack["damage"]})'
        )

    attacks_java = ",\n".join(attack_lines)

    display_name = format_name(pokemon_name)

    return f'''        monsters.put("{display_name.lower()}", new Monster(
                "{display_name}",
                {java_string(primary_type)},
                {java_nullable_string(secondary_type)},
                {max_hp},
                {stats["attack"]},
                {stats["defense"]},
                {stats["special_attack"]},
                {stats["special_defense"]},
                {stats["speed"]},
                List.of(
{attacks_java}
                )
        ));'''


def main():
    print("import java.util.HashMap;")
    print("import java.util.List;")
    print("import java.util.Map;")
    print()
    print("public class MonsterFactory {")
    print("    public static Map<String, Monster> createMonsters() {")
    print("        Map<String, Monster> monsters = new HashMap<>();")
    print()

    for pokemon_name in POKEMONS:
        print(f"        // {format_name(pokemon_name)}")

        try:
            pokemon_json = get_pokemon_data(pokemon_name)
            java_code = generate_java_monster_line(pokemon_name, pokemon_json)
            print(java_code)
            print()
        except requests.RequestException as error:
            print(f"        // Erro ao buscar {pokemon_name}: {error}")
            print()

        time.sleep(0.3)

    print("        return monsters;")
    print("    }")
    print("}")


if __name__ == "__main__":
    main()