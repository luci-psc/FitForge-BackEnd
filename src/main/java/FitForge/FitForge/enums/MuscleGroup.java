package FitForge.FitForge.enums;

import lombok.Getter;

@Getter
public enum MuscleGroup {
    BACK("Back", Body.UPPER_BODY),
    BICEPS("Biceps", Body.UPPER_BODY),
    CHEST("Chest", Body.UPPER_BODY),
    TRICEPS("Triceps", Body.UPPER_BODY),
    SHOULDERS("Shoulders", Body.UPPER_BODY),
    FOREARMS("Forearms", Body.UPPER_BODY),
    LEGS("Legs", Body.LOWER_BODY),
    GLUTES("Glutes", Body.LOWER_BODY),
    CORE("Core", Body.CORE);

    private final String displayName;
    private final Body region;

    MuscleGroup(String displayName, Body region) {
        this.displayName = displayName;
        this.region = region;
    }
}
