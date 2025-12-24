package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    // Veritabanı yerine geçici liste
    private List<Contact> contacts = new ArrayList<>();

    public ContactController() {
        // Başlangıçta boş kalmasın diye örnek bir veri
        contacts.add(new Contact("Oguz", "555-0001"));
    }

    // GET: Tüm listeyi getir
    @GetMapping
    public List<Contact> getAllContacts() {
        return contacts;
    }

    // POST: Yeni kişi ekle
    @PostMapping
    public Contact addContact(@RequestBody Contact contact) {
        contacts.add(contact);
        return contact;
    }

    // DELETE: İsime göre sil
    @DeleteMapping("/{name}")
    public String deleteContact(@PathVariable String name) {
        contacts = contacts.stream()
                .filter(c -> !c.getName().equalsIgnoreCase(name))
                .collect(Collectors.toList());
        return name + " silindi.";
    }
}
