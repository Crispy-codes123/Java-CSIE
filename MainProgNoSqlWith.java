package eu.deic.db;

import org.bson.Document;

import java.time.LocalDate;
import java.util.concurrent.Flow;


class persoana implements Flow.Subscriber<Document>{
    private final int id;
    private final String name;
    private final String email;
    private final int age;


    private persoana(int  id, String name, String email, int age) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
    }


}

public class MainProgNoSqlWith {




}
