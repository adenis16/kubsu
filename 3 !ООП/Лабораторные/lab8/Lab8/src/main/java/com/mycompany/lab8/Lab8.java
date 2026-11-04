package com.mycompany.lab8;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Lab8 {

    public static void main(String[] args) throws Exception {
        LocalDate today = LocalDate.now();
        List<Book> books = new ArrayList<>();

        Book book1 = new Book(1, "The Glass Meridian", "Mara Ellison",
                2000, "9791000000008", "Northstar Press", today);
        book1.setInternalId("internal-1");

        Book book2 = new Book(2, "A Map of Quiet Rivers", "Jonah Vale",
                2007, "9791000000015", "Cedar House", today);
        book2.setInternalId("internal-2");

        Book book3 = new Book(3, "The Last Orchard", "Elena Marlowe",
                2014, "9791000000022", "Blue Lantern Books", today);
        book3.setInternalId("internal-3");

        books.add(book1);
        books.add(book2);
        books.add(book3);

        System.out.println("=== Работа с JSON ===");
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        File jsonFile = new File("books.json");
        mapper.writeValue(jsonFile, books);
        System.out.println("Записано книг в JSON: " + books.size());

        List<Book> jsonBooks = mapper.readValue(
                jsonFile,
                new TypeReference<List<Book>>() {
                }
        );
        System.out.println("Прочитано книг из JSON: " + jsonBooks.size());
        System.out.println("Первая книга: " + jsonBooks.get(0).getTitle()
                + ", addedDate: " + jsonBooks.get(0).getAddedDate());

        System.out.println("\n=== Работа с XML ===");
        XmlMapper xmlMapper = new XmlMapper();
        xmlMapper.registerModule(new JavaTimeModule());
        xmlMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        xmlMapper.enable(SerializationFeature.INDENT_OUTPUT);

        File xmlFile = new File("books.xml");
        xmlMapper.writeValue(xmlFile, books);
        System.out.println("Записано книг в XML: " + books.size());

        List<Book> xmlBooks = xmlMapper.readValue(
                xmlFile,
                new TypeReference<List<Book>>() {
                }
        );
        System.out.println("Прочитано книг из XML: " + xmlBooks.size());
        System.out.println("Первая книга: " + xmlBooks.get(0).getTitle()
                + ", addedDate: " + xmlBooks.get(0).getAddedDate());
    }
}
