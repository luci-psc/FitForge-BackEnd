package FitForge.FitForge.domain.people;

import lombok.Getter;

@Getter
public class Person {
    private Long id;
    private String firstName;
    private String lastName;

    private String email;
    private String password;

    public Person() {
    }

    public Person(String firstName, String lastName, String email, String password) {
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPassword(password);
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
        if(password == null || password.length() < 7 || !password.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Password must be at least 7 characters and contain a digit");
        }
        this.password = password;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
