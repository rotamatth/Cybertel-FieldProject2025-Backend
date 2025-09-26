package cybertel.fieldproject.backend.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer extends User {

    public Customer(String contractNumber, String password, String name, String surname) {
        super(contractNumber, password, name, surname);
    }

    protected Customer() {}

}
