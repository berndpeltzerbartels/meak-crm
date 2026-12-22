package de.example.crm;

import dev.meak.sql.Transactional;
import java.time.LocalDate;

interface Beispieldaten {
    @Transactional
    void anlegen(LocalDate heute);
}
