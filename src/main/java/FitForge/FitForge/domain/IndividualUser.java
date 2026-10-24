package FitForge.FitForge.domain;

import lombok.Getter;

@Getter
public class IndividualUser {
    private Long id;
    private String firstName;
    private String lastName;

    private String email;
    private String password;
    private float height;
    private float weight;
    private int age;

    public IndividualUser(String firstName, String lastName, String email, String password, float height, float weight, int age) {
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPassword(password);
        setHeight(height);
        setWeight(weight);
        setAge(age);
    }

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name must not be blank");
        }
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        if(lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name must not be blank");
        }
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        if(email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Email must be in the format name@domain.tld");
        }
        this.email = email;
    }

    public void setPassword(String password) {
        if(password.length() < 7 || !password.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Password must be at least 7 characters and contain a digit");
        }
        this.password = password;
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
        if(age <= 0 || age > 100){
            throw new IllegalArgumentException("Age must be between 0 and 100");
        }
        this.age = age;
    }
}
