package cybertel.fieldproject.backend.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "admins")
public class Admin extends User {
    
    public Admin(String contractNumber, String password, String name, String surname) {
        super(contractNumber, password, name, surname);
    }


    protected Admin() {}

}
