package de.example.crm;

import dev.meak.sql.CrudRepository;
import dev.meak.sql.Param;
import dev.meak.sql.Repository;
import dev.meak.sql.Select;
import java.util.List;

@Repository
interface ContactRepository extends CrudRepository<ContactEntity, Long> {
    @Select("SELECT id, owner_id, company_id, first_name, last_name, email, phone, funktion FROM contacts WHERE owner_id = {owner} ORDER BY last_name, first_name")
    List<ContactEntity> findByOwner(@Param("owner") String owner);

    @Select("SELECT id, owner_id, company_id, first_name, last_name, email, phone, funktion FROM contacts WHERE owner_id = {owner} AND company_id = {firma} ORDER BY last_name, first_name")
    List<ContactEntity> findByCompany(@Param("owner") String owner, @Param("firma") long firma);
}
