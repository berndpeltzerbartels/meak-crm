package de.example.crm;

import dev.meak.context.AppContextInitializedEvent;
import dev.meak.context.Component;
import dev.meak.context.EventListener;
import java.time.LocalDate;

@Component
class DemoStart {
    private final Beispieldaten daten;

    DemoStart(Beispieldaten daten) {
        this.daten = daten;
    }

    @EventListener
    public void beimStart(AppContextInitializedEvent event) {
        daten.anlegen(LocalDate.now());
    }
}
