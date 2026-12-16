import java.util.*;

/** AFTER YOU! - Horror | Apocalypse | Terminal puzzle game
 * Compile: javac AfterYou.java
 * Run: java AfterYou
 */
public class AfterYou {
    static Scanner in = new Scanner(System.in);
    static Random rnd = new Random();

    static final int CURE = 3500, LAB_DAY = 50;
    static final int MAX_PACKS = 6, MAX_FOOD = 15, MAX_MED = 15;

    static final int FLOORS = 6;
    static final int LEN = 8;
    static final int START_FLOOR = 2, START_POS = LEN / 2;
    static final int LAB_FLOOR = FLOORS - 1, LAB_POS = LEN - 1;

    static final int RUN_COST = 4;
    static final int STAIR_COST = 6;
    static final int SIGHT = 2;
    static final int SPOT_CHANCE = 75;
    static final int CATCH_CHANCE = 40;
    static final int LOSE_CHANCE = 15;
    static final int STAIR_FOLLOW = 50;
    static final int DOOR_ATK = 3;
    static final int MAX_PILE = 15;
    static final int RESTOCK = 20;

    static int[][] hallZ = new int[FLOORS][LEN];
    static int[][] pile = new int[FLOORS][LEN];
    static int[][] roomState = new int[FLOORS][LEN];
    static int[][] roomLuck = new int[FLOORS][LEN];
    static int floor = START_FLOOR, pos = START_POS;
    static int chasers = 0;

    static final int ALIVE = 0, DEAD = 1, WON = 2;

    static final int ARMOR_COST = 40;
    static final int ARMOR_REPAIR = 10;
    static final int ARMOR_FREE_SCRAPS = 50;
    static final int ARMOR_MAXDUR = 40;
    static final int ARMOR_BLOCK = 60;
    static boolean hasArmor = false;
    static int armorDur = 0;

    static String[] W = {"Fists", "Axe", "Pipe", "Wired Bat", "Pistol", "Shotgun"};
    static int[] DMG = {10, 22, 15, 20, 35, 55};
    static int[] PRICE = {0, 60, 25, 50, 80, 140};
    static int[] ENERGY = {5, 4, 3, 3, 1, 2};
    static int[] MAXAMMO = {0, 0, 0, 0, 36, 18};
    static int[] PACK = {0, 0, 0, 0, 6, 3};
    static int[] MAXDUR = {0, 60, 40, 50, 80, 50};
    static boolean[] has = {true, false, false, false, false, false};
    static int[] ammo = new int[W.length];
    static int[] dur = new int[W.length];
    static int equipped = 0;

    static int[][] ODDS = {{30, 45, 15, 10}, {35, 10, 30, 25}, {15, 5, 60, 20}, {50, 20, 10, 20}};

    static int hp = 100, energy = 100, scraps = 25, food = 2, med = 2, day = 1, kills = 0;

    public static void main(String[] args) {
        System.out.println(" ");
        System.out.println("=================================");
        System.out.println("       A F T E R   Y O U !       ");
        System.out.println("        The apocalypes!!!        ");
        System.out.println("=================================");
        System.out.println(" ");
        System.out.println("A catastrophic event happen in the Megalab.");
        System.out.println("You're a chemistry student in training...");
        System.out.println("You woke up in a room after the black out, you search for");
        System.out.println("your phone but it's not in your labcoat pocket.");
        System.out.println("It fell off during your run somewhere");
        System.out.println(" ");
        System.out.println("You forget about the phone and looked for a light source.");
        System.out.println("Suddenly the lights went back on...");
        System.out.println(" ");
        System.out.println("A long hallway waits outside your door, with rooms along it");
        System.out.println("and stairs at both ends. Zombies roam the floors...");
        System.out.println("Find your way to the laboratory on the TOP floor... Becareful, they're.. AFTER YOU!");
        System.out.println("Reach the laboratory (day " + LAB_DAY + ") with "
                + CURE + "+ scraps and make the cure.");
        System.out.println("Food = Energy | Medical aid = HP | Scraps = Money");
        System.out.println("You always RUN in the hallways: it burns energy fast and zombies who");
        System.out.println("see you will chase you. Rooms are safe to rest in, but zombies pile up");
        System.out.println("outside the door while you stay!\n");
        System.out.println("Survive the first day.");
        System.out.println(" ");

        Hallway.buildBuilding();
        Armor.craftArmor();
        System.out.println("\nYou open the door and step out into the hallway...");

        int result = Hallway.explore();
        System.out.println("  ");
        System.out.println("==================================================");
        if (result == DEAD) {
            System.out.println("                     YOU DIED.                    ");
            System.out.println("\nThe cure was never made. Days: " + day + " | Kills: " + kills);
        } else {
            System.out.println("\n====== THE CURE IS COMPLETE! ======");
            System.out.println(" ");
            System.out.println("CONGRATULATIONS! You saved humanity in " + day + " days. Thanks for playing AFTER YOU!");
        }
        System.out.println("==================================================");
        System.out.println("  ");
    }

    static boolean pay(int cost) {
        if (scraps >= cost) { scraps -= cost; return true; }
        System.out.println("Not enough scraps.");
        return false;
    }

    static void status() {
        System.out.println("  ");
        System.out.println("Day " + day + " | Floor " + (floor + 1) + "/" + FLOORS + "\n"
                + "HP " + hp + "/100 | Energy " + energy + "/100 | \n"
                + "Scraps " + scraps + "/" + CURE + " \n"
                + "| Food " + food + " | Medical aid " + med + " |\n"
                + " Armor: " + Armor.armorText() + "\n"
                + " Weapon: " + W[Weapons.best()]
                + (MAXAMMO[Weapons.best()] > 0 ? " (" + ammo[Weapons.best()] + " ammo)" : "")
                + (Weapons.best() > 0 ? " [dur " + dur[Weapons.best()] + "/" + MAXDUR[Weapons.best()] + "]" : ""));
    }

    static int ask(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(in.nextLine().trim());
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }
}
