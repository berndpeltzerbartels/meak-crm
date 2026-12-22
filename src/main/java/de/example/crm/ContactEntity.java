package de.example.crm;

import dev.meak.sql.Entity;

@Entity("contacts")
class ContactEntity {
    public Long id;
    public String ownerId;
    public Long companyId;
    public String firstName;
    public String lastName;
    public String email;
    public String phone;
    public String funktion;
}
