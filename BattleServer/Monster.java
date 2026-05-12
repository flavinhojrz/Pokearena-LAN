
import java.util.ArrayList;
import java.util.List;

public class Monster {

    private final String name;
    private final String primaryType;
    private final String secondaryType;

    private final int maxHp;
    private int currentHp;

    private final int attack;
    private final int defense;
    private final int specialAttack;
    private final int specialDefense;
    private final int speed;

    private final List<Attack> attacks;

    public Monster(
            String name,
            String primaryType,
            String secondaryType,
            int maxHp,
            int attack,
            int defense,
            int specialAttack,
            int specialDefense,
            int speed,
            List<Attack> attacks
    ) {
        this.name = name;
        this.primaryType = primaryType;
        this.secondaryType = secondaryType;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.attack = attack;
        this.defense = defense;
        this.specialAttack = specialAttack;
        this.specialDefense = specialDefense;
        this.speed = speed;
        this.attacks = new ArrayList<>(attacks);
    }

    public Monster copy() {
        return new Monster(
                name,
                primaryType,
                secondaryType,
                maxHp,
                attack,
                defense,
                specialAttack,
                specialDefense,
                speed,
                attacks
        );
    }

    public String getName() {
        return name;
    }

    public String getPrimaryType() {
        return primaryType;
    }

    public String getSecondaryType() {
        return secondaryType;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public int getSpecialAttack() {
        return specialAttack;
    }

    public int getSpecialDefense() {
        return specialDefense;
    }

    public int getSpeed() {
        return speed;
    }

    public List<Attack> getAttacks() {
        return new ArrayList<>(attacks);
    }

    public Attack findAttackByName(String attackName) {
        for (Attack move : attacks) {
            if (move.getName().equalsIgnoreCase(attackName)) {
                return move;
            }
        }

        return null;
    }

    public void receiveDamage(int damage) {
        if (damage < 0) {
            damage = 0;
        }

        currentHp -= damage;

        if (currentHp < 0) {
            currentHp = 0;
        }
    }

    public boolean isDefeated() {
        return currentHp <= 0;
    }

    public void restoreHp() {
        currentHp = maxHp;
    }

    public String getTypeDescription() {
        if (secondaryType == null || secondaryType.isBlank()) {
            return primaryType;
        }

        return primaryType + "/" + secondaryType;
    }

    @Override
    public String toString() {
        return name
                + " [" + getTypeDescription() + "] "
                + "HP=" + currentHp + "/" + maxHp
                + " ATK=" + attack
                + " DEF=" + defense
                + " SP_ATK=" + specialAttack
                + " SP_DEF=" + specialDefense
                + " SPD=" + speed;
    }
}
