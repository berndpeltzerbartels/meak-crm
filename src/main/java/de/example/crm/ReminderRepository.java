package de.example.crm;

import dev.meak.sql.CrudRepository;
import dev.meak.sql.Param;
import dev.meak.sql.Repository;
import dev.meak.sql.Select;
import dev.meak.sql.Update;
import java.time.LocalDate;
import java.util.List;

@Repository
interface ReminderRepository extends CrudRepository<ReminderEntity, Long> {
    @Select("SELECT id, owner_id, company_id, title, due_date, done FROM reminders WHERE owner_id = {owner} AND company_id = {firma} AND done = FALSE ORDER BY due_date, id")
    List<ReminderEntity> findOpenByCompany(@Param("owner") String owner, @Param("firma") long firma);

    @Select("SELECT id, owner_id, company_id, title, due_date, done FROM reminders WHERE owner_id = {owner} AND done = FALSE AND due_date <= {heute} ORDER BY due_date, id")
    List<ReminderEntity> findOpenDueUntil(@Param("owner") String owner, @Param("heute") LocalDate heute);

    @Update("UPDATE reminders SET done = TRUE WHERE id = {id} AND owner_id = {owner} AND done = FALSE")
    int markDone(@Param("id") long id, @Param("owner") String owner);
}
