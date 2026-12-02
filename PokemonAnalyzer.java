package Project3;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class PokemonAnalyzer {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("================================");
        System.out.println("   POKEMON BATTLE SIMULATOR");
        System.out.println("================================");

        System.out.print("Enter the first Pokemon: ");
        String pokemon1 = input.nextLine().trim().toLowerCase().replace(" ", "-");

        System.out.print("Enter the second Pokemon: ");
        String pokemon2 = input.nextLine().trim().toLowerCase().replace(" ", "-");

        int[] stats1 = getPokemonData(pokemon1);
        int[] stats2 = getPokemonData(pokemon2);

        if (stats1 != null && stats2 != null) {
            battle(pokemon1, stats1, pokemon2, stats2);
        } else {
            System.out.println("Battle could not start. Check the Pokemon names.");
        }

        input.close();
    }

    // gets stats from pokeapi for the pokemon typed in
    // HP, attack, defense, and speed.
    public static int[] getPokemonData(String pokemon) {

        try {
            HttpClient client = HttpClient.newHttpClient();

            String url = "https://pokeapi.co/api/v2/pokemon/" + pokemon;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {

                String data = response.body();

                int hp = getStat(data, "hp");
                int attack = getStat(data, "attack");
                int defense = getStat(data, "defense");
                int speed = getStat(data, "speed");

                System.out.println("\nSuccessfully loaded " + pokemon + "!");

                return new int[] {hp, attack, defense, speed};

            } else {
                System.out.println("Could not find Pokemon: " + pokemon);
                return null;
            }

        } catch (Exception e) {
            System.out.println("Something went wrong: " + e.getMessage());
            return null;
        }
    }

    // finds stats in the api data
    public static int getStat(String data, String statName) {

        int statPosition = data.indexOf("\"name\": \"" + statName + "\"");

        int baseStatPosition = data.lastIndexOf("\"base_stat\":", statPosition);

        int start = data.indexOf(":", baseStatPosition) + 1;
        int end = data.indexOf(",", start);

        return Integer.parseInt(data.substring(start, end).trim());
    }

    // pokemon battle simulator
    public static void battle(String name1, int[] stats1,
                              String name2, int[] stats2) {

        System.out.println("\n========== BATTLE START ==========");

        System.out.println(name1 + " HP: " + stats1[0]);
        System.out.println(name2 + " HP: " + stats2[0]);

        // faster pokemon goes first
        boolean firstPokemonGoesFirst = stats1[3] >= stats2[3];

        int round = 1;

        while (stats1[0] > 0 && stats2[0] > 0) {

            System.out.println("\n--- Round " + round + " ---");

            if (firstPokemonGoesFirst) {

                attack(name1, stats1, name2, stats2);

                if (stats2[0] > 0) {
                    attack(name2, stats2, name1, stats1);
                }

            } else {

                attack(name2, stats2, name1, stats1);

                if (stats1[0] > 0) {
                    attack(name1, stats1, name2, stats2);
                }
            }

            round++;
        }

        System.out.println("\n========== BATTLE OVER ==========");

        if (stats1[0] > 0) {
            System.out.println(name1 + " WINS!");
        } else {
            System.out.println(name2 + " WINS!");
        }
    }

    // calculates damage and prints results
    public static void attack(String attackerName, int[] attackerStats,
                              String defenderName, int[] defenderStats) {

        int damage = attackerStats[1] - (defenderStats[2] / 2);

        if (damage < 1) {
            damage = 1;
        }

        // makes sure hp doesn't go below 0
        damage = Math.min(damage, defenderStats[0]);

        defenderStats[0] -= damage;

        System.out.println(attackerName + " attacks " + defenderName
                + " for " + damage + " damage!");

        System.out.println(defenderName + " has "
                + defenderStats[0] + " HP remaining.");
    }
}