package jojoaky.substance.data.generator.recipe;

/**
 * Mirrors Create's heat requirement so recipe definitions do not need Create on the datagen classpath.
 */
public enum HeatCondition {
    NONE("none"),
    HEATED("heated"),
    SUPERHEATED("superheated");

    private final String serializedName;

    HeatCondition(String serializedName) {
        this.serializedName = serializedName;
    }

    public String getSerializedName() {
        return serializedName;
    }
}
