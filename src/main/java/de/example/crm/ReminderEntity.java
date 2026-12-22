package de.example.crm;

import dev.meak.sql.Entity;
import java.time.LocalDate;

@Entity("reminders")
class ReminderEntity {
    public Long id;
    public String ownerId;
    public Long companyId;
    public String title;
    public LocalDate dueDate;
    public boolean done;
}
