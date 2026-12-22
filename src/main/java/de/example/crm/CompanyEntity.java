package de.example.crm;

import dev.meak.sql.Entity;

@Entity("companies")
class CompanyEntity {
    public Long id;
    public String ownerId;
    public String name;
    public String city;
    public String industry;
    public String phone;
    public String website;
}
