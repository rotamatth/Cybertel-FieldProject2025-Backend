package cybertel.fieldproject.backend.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class User {
    @Id
    @Column(name="contract-number")
    private String contractNumber;

    @Column(name="password")
    private String password;

    @Column(name="name")
    private String name;

    @Column(name="surname")
    private String surname;

    protected User() {}


    public User (String contractNumber, String password, String name, String surname) {
        this.contractNumber = contractNumber;
        this.password = password;
        this.name = name;
        this.surname = surname;
    }


            // --- getters and setters ---
    public String getContractNumber() { return contractNumber; }

    public String getName() { return name; }

    public String getSurname() { return surname; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
