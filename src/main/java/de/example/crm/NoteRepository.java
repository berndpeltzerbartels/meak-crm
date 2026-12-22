package de.example.crm;

import dev.meak.sql.CrudRepository;
import dev.meak.sql.Param;
import dev.meak.sql.Repository;
import dev.meak.sql.Select;
import java.util.List;

@Repository
interface NoteRepository extends CrudRepository<NoteEntity, Long> {
    @Select("SELECT id, owner_id, company_id, inhalt, created_at FROM notes WHERE owner_id = {owner} AND company_id = {firma} ORDER BY created_at DESC, id DESC")
    List<NoteEntity> findByCompany(@Param("owner") String owner, @Param("firma") long firma);
}
