package FitForge.FitForge.domain.people;

import lombok.Getter;

@Getter
public class IndividualUser {
    private Person person = new Person();
    private float height;
    private float weight;
    private int age;

    public IndividualUser(Person person, float height, float weight, int age) {
        setPerson(person);
        setHeight(height);
        setWeight(weight);
        setAge(age);
    }

    public IndividualUser(String firstName, String lastName, String email, String password, float height, float weight, int age) {
        this(new Person(firstName, lastName, email, password), height, weight, age);
    }

    public void setPerson(Person person) {
        if (person == null) {
            throw new IllegalArgumentException("Person must not be null");
        }
        this.person = person;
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
        if(age <= 18 || age > 100){
            throw new IllegalArgumentException("Age must be between 18 and 100");
        }
        this.age = age;
    }
}
