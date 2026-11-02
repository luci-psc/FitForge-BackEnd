package FitForge.FitForge.enums;

import lombok.Getter;

@Getter
public enum Body {
    UPPER_BODY("Upper Body"),
    LOWER_BODY("Lower Body"),
    CORE("Core"),
    FULL_BODY("Full Body");

    private final String displayName;

    Body(String displayName) {
        this.displayName = displayName;
    }
}
