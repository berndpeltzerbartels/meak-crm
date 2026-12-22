package de.example.crm;

import dev.meak.ddl.Change;
import dev.meak.ddl.ChangeSet;
import dev.meak.ddl.DDL;

@ChangeSet("crm")
class CrmSchema {
    @Change("001-tabellen")
    void tabellen(DDL ddl) {
        var firmen = ddl.createTable("companies");
        firmen.addColumn("id").bigint().generatedIdentity().primaryKey();
        firmen.addColumn("owner_id").varchar(60).notNull();
        firmen.addColumn("name").varchar(200).notNull();
        firmen.addColumn("city").varchar(120);
        firmen.addColumn("industry").varchar(120);
        firmen.addColumn("phone").varchar(60);
        firmen.addColumn("website").varchar(200);

        var kontakte = ddl.createTable("contacts");
        kontakte.addColumn("id").bigint().generatedIdentity().primaryKey();
        kontakte.addColumn("owner_id").varchar(60).notNull();
        kontakte.addColumn("company_id").bigint().notNull();
        kontakte.addColumn("first_name").varchar(120).notNull();
        kontakte.addColumn("last_name").varchar(120).notNull();
        kontakte.addColumn("email").varchar(254);
        kontakte.addColumn("phone").varchar(60);
        kontakte.addColumn("funktion").varchar(120);

        var notizen = ddl.createTable("notes");
        notizen.addColumn("id").bigint().generatedIdentity().primaryKey();
        notizen.addColumn("owner_id").varchar(60).notNull();
        notizen.addColumn("company_id").bigint().notNull();
        notizen.addColumn("inhalt").varchar(4000).notNull();
        notizen.addColumn("created_at").timestamp().notNull();

        var wiedervorlagen = ddl.createTable("reminders");
        wiedervorlagen.addColumn("id").bigint().generatedIdentity().primaryKey();
        wiedervorlagen.addColumn("owner_id").varchar(60).notNull();
        wiedervorlagen.addColumn("company_id").bigint().notNull();
        wiedervorlagen.addColumn("title").varchar(200).notNull();
        wiedervorlagen.addColumn("due_date").date().notNull();
        wiedervorlagen.addColumn("done").bool().notNull();
    }
}
