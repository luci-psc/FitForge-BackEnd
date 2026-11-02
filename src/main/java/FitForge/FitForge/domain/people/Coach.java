package FitForge.FitForge.domain.people;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class Coach {
    private Person person = new Person();
    private final List<IndividualUser> clients = new ArrayList<>();

    public Coach(Person person) {
        setPerson(person);
    }

    public Coach(String firstName, String lastName, String email, String password) {
        this(new Person(firstName, lastName, email, password));
    }

    public void setPerson(Person person) {
        if (person == null) {
            throw new IllegalArgumentException("Person must not be null");
        }
        this.person = person;
    }

    public List<IndividualUser> getClients() {
        return Collections.unmodifiableList(clients);
    }

    public void addClient(IndividualUser client) {
        if (client == null) {
            throw new IllegalArgumentException("Client must not be null");
        }
        if (clients.contains(client)) {
            throw new IllegalArgumentException("Client is already assigned to this coach");
        }
        clients.add(client);
    }

    public void removeClient(IndividualUser client) {
        if (client == null) {
            throw new IllegalArgumentException("Client must not be null");
        }
        clients.remove(client);
    }
}
