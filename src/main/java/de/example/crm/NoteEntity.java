package de.example.crm;

import dev.meak.sql.Entity;
import java.time.LocalDateTime;

@Entity("notes")
class NoteEntity {
    public Long id;
    public String ownerId;
    public Long companyId;
    public String inhalt;
    public LocalDateTime createdAt;
}
