package com.fitforge.domain.people;

import com.fitforge.enums.RoleType;
import lombok.Getter;

@Getter
public final class IndividualUser implements PersonRole {

    private final Long personId;
    private float height;
    private float weight;
    private int age;

    private Long coachId;

    public IndividualUser(Long personId, float height, float weight, int age) {
        if (personId == null) {
            throw new IllegalArgumentException("An individual user must belong to a stored person");
        }
        this.personId = personId;
        setHeight(height);
        setWeight(weight);
        setAge(age);
    }

    // Rebuilds a stored individual user, including whichever coach they had
    public IndividualUser(Long personId, float height, float weight, int age, Long coachId) {
        this(personId, height, weight, age);
        this.coachId = coachId;
    }

    @Override
    public RoleType type() {
        return RoleType.INDIVIDUAL_USER;
    }

    public void setHeight(float height) {
        if(height <= 0 || height > 2.80){
            throw new IllegalArgumentException("Height must be between 0 and 2.80");
        }
        this.height = height;
    }

    public void setWeight(float weight) {
        if(weight <= 0 || weight > 635){
            throw new IllegalArgumentException("Weight must be between 0 and 635");
        }
        this.weight = weight;
    }

    public void setAge(int age) {
        if(age < 18 || age > 100){
            throw new IllegalArgumentException("Age must be between 18 and 100");
        }
        this.age = age;
    }

    public boolean isClient() {
        return coachId != null;
    }


    void assignCoach(Long coachId) {
        if (coachId == null) {
            throw new IllegalArgumentException("Coach must not be null");
        }
        this.coachId = coachId;
    }

    public void clearCoach() {
        this.coachId = null;
    }
}
