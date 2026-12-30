package com.app.template;

import com.app.template.dto.AuthDtos.LoginRequest;
import com.app.template.dto.AuthDtos.SignupRequest;
import com.app.template.dto.ItemDtos.ItemRequest;
import com.app.template.service.AuthService;
import com.app.template.service.ItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test_db;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "jwt.secret=test-signing-key-must-be-at-least-32-bytes-long!",
        "jwt.expiration-ms=3600000"
})
@Transactional
class TemplateApplicationTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private ItemService itemService;

    @Test
    void signupLoginAndItemCrudWorkEndToEnd() {
        var signup = authService.signup(new SignupRequest("Test User", "test@example.com", "secret123"));
        assertTrue(signup.success());
        assertNotNull(signup.token());
        assertEquals("test@example.com", signup.user().email());

        var login = authService.login(new LoginRequest("test@example.com", "secret123"));
        assertTrue(login.success());
        assertNotNull(login.token());

        var created = itemService.create(new ItemRequest("First item", "Connected to DB", false), "test@example.com");
        assertNotNull(created.id());
        assertFalse(created.completed());

        var list = itemService.listMine("test@example.com");
        assertEquals(1, list.size());

        var toggled = itemService.toggle(created.id(), "test@example.com");
        assertTrue(toggled.completed());

        var updated = itemService.update(
                created.id(),
                new ItemRequest("Updated item", "Edited", true),
                "test@example.com"
        );
        assertEquals("Updated item", updated.title());

        itemService.delete(created.id(), "test@example.com");
        assertTrue(itemService.listMine("test@example.com").isEmpty());
    }
}
