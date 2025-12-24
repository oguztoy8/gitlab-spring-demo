package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext; // Yeni import
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
// BU SATIR ÇOK ÖNEMLİ: Her testten sonra hafızayı (Context) sıfırlar.
// Böylece silme testi, getirme testini etkilemez.
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnDefaultContact() throws Exception {
        // GET isteği at, listede "Oguz" var mı kontrol et
        mockMvc.perform(get("/api/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Oguz"));
    }

    @Test
    void shouldAddContact() throws Exception {
        // POST isteği ile yeni kişi ekle
        String newContact = "{\"name\": \"TestUser\", \"phoneNumber\": \"12345\"}";

        mockMvc.perform(post("/api/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(newContact))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("TestUser"));
    }

    @Test
    void shouldDeleteContact() throws Exception {
        // DELETE isteği ile kişiyi sil
        mockMvc.perform(delete("/api/contacts/Oguz"))
                .andExpect(status().isOk())
                .andExpect(content().string("Oguz silindi."));
    }
}