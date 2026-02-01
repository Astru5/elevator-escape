/**
 * Elevator Escape - Character class
 *
 * @file GameCharacter.java
 * @author Justin
 * @version 1.0
 */
package group06.elevatorescape.character;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import group06.elevatorescape.World;
import group06.elevatorescape.object.GameObject;
import group06.elevatorescape.player.Player;

/**
 * Represents a non-player character in the game world. Characters can speak,
 * request items, and interact with the player
 */
public class GameCharacter {

    private int id;
    private int location;
    private String name;
    private String description;
    private String needPhrase;
    private List<String> thankPhrases;
    private List<Integer> wanted;
    private Integer gives;
    private Integer x;
    private Integer y;
    private String imagePath;
    private Integer size;

    /**
     * Empty constructor for GameCharacter for JSON parsing.
     */
    public GameCharacter() {
    }

    /**
     * Constructor for GameCharacter
     *
     * @param id unique identifier
     * @param location floor the character is located
     * @param name the character's name
     * @param description description of the character
     * @param needPhrase phrase spoken when the character needs something
     * @param thankPhrases phrases spoken when the character needs nothing
     * @param wanted list of item IDs the character wants
     * @param gives item ID the character gives after receiving all wanted items
     * @param x the x-coordinate of the character
     * @param y the y-coordinate of the character
     * @param imagePath path to the character's image
     * @param size the size of the character
     */
    public GameCharacter(
            int id,
            int location,
            String name,
            String description,
            String needPhrase,
            List<String> thankPhrases,
            List<Integer> wanted,
            Integer gives,
            Integer x,
            Integer y,
            String imagePath,
            Integer size
    ) {
        this.id = id;
        this.location = location;

        this.name = Objects.requireNonNull(name, "name cannot be null");
        this.description = Objects.requireNonNull(description, "description cannot be null");

        // Defensive copies to preserve encapsulation
        this.needPhrase = needPhrase;
        this.thankPhrases = new ArrayList<>(Objects.requireNonNull(thankPhrases, "phrases cannot be null"));
        this.wanted = new ArrayList<>(Objects.requireNonNull(wanted, "wanted items cannot be null"));
        this.gives = gives;

        this.x = x;
        this.y = y;
        this.imagePath = imagePath;
        this.size = size;
    }

    /**
     * Handles player interaction. The character may accept a wanted item, speak
     * a phrase, or hint at items they are looking for
     *
     * @param player the player interacting with the character
     * @param world current game world
     * @return response message from the character
     */
    public String interact(Player player, World world) {
        Objects.requireNonNull(player, "player cannot be null");

        GameObject held = player.getCurrentObject();
        if (held != null) {
            for (int i : wanted) {
                GameObject desired = world.getObject(i);

                // Use equals() for logical comparison
                if (held.getId() == desired.getId()) {
                    player.use(desired);
                    wanted.remove(Integer.valueOf(i));
                    // give items to player if nothing is wanted
                    if (wanted.isEmpty() && gives != null) {
                        GameObject given = world.getObject(gives);
                        needPhrase = null;
                        player.pickUp(given);
                        gives = null;
                        return "He gives you " + given.getName() + ".";
                    }
                    return "You gave " + desired.getName() + " to " + name + ".";
                }
            }
        }

        // Otherwise: speak + hint about wanted items
        StringBuilder response = new StringBuilder();
        response.append(speak());

        if (!wanted.isEmpty()) {
            String wantedNames = "";
            for (int i : wanted) {
                GameObject desired = world.getObject(i);
                wantedNames += desired.getName() + " ";
            }

            response.append("\n")
                    .append(name)
                    .append(" seems to be looking for: ")
                    .append(wantedNames)
                    .append(".");
        }

        return response.toString();
    }

    /**
     * Returns a random phrase spoken by the character. say nothing if nothing
     * is needed and no phrases are available say what is needed if something is
     * needed say a random phrase if nothing is needed
     *
     * @return spoken phrase by character
     */
    public String speak() {
        if (needPhrase != null && thankPhrases.isEmpty()) {
            return name + " has nothing to say.";
        } else if (needPhrase != null) {
            return name + " says: " + needPhrase;
        } else {
            int index = ThreadLocalRandom.current().nextInt(thankPhrases.size());
            return name + " says: " + thankPhrases.get(index);
        }
    }

    /**
     * Checks whether a specific item is desired by this character
     *
     * @param item the item to check
     * @return true if the item is wanted, false otherwise
     */
    public boolean isWanted(GameObject item) {
        return wanted.contains(item.getId());
    }

    // ===== Setters =====
    public void setId(int id) {
        this.id = id;
    }

    public void setLocation(int location) {
        this.location = location;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setNeedPhrase(String needPhrase) {
        this.needPhrase = needPhrase;
    }

    public void setThankPhrases(List<String> thankPhrases) {
        this.thankPhrases = new ArrayList<>(thankPhrases);
    }

    public void setWanted(List<Integer> wanted) {
        this.wanted = new ArrayList<>(wanted);
    }

    public void setGives(Integer gives) {
        this.gives = gives;
    }

    public void setX(Integer x) {
        this.x = x;
    }

    public void setY(Integer y) {
        this.y = y;
    }

    public void setImage(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    // ===== Getters =====
    public int getId() {
        return id;
    }

    public int getLocation() {
        return location;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<Integer> getWantedItems() {
        return new ArrayList<>(wanted);
    }

    public Integer getX() {
        return x;
    }

    public Integer getY() {
        return y;
    }

    public String getImagePath() {
        return imagePath;
    }

    public Integer getSize() {
        return size;
    }
}
