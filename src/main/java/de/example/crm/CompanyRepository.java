package de.example.crm;

import dev.meak.sql.CrudRepository;
import dev.meak.sql.Param;
import dev.meak.sql.Repository;
import dev.meak.sql.Select;
import java.util.List;

@Repository
interface CompanyRepository extends CrudRepository<CompanyEntity, Long> {
    @Select("SELECT id, owner_id, name, city, industry, phone, website FROM companies WHERE owner_id = {owner} ORDER BY name")
    List<CompanyEntity> findByOwner(@Param("owner") String owner);
}
