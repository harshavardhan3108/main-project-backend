package com.app.template.config;

import com.app.template.entity.MenuCategoryEntity;
import com.app.template.entity.MenuItemEntity;
import com.app.template.entity.RestaurantSettingsEntity;
import com.app.template.entity.RestaurantTableEntity;
import com.app.template.entity.Role;
import com.app.template.entity.TableStatus;
import com.app.template.entity.UserEntity;
import com.app.template.repository.MenuCategoryRepository;
import com.app.template.repository.MenuItemRepository;
import com.app.template.repository.RestaurantSettingsRepository;
import com.app.template.repository.RestaurantTableRepository;
import com.app.template.repository.UserRepository;
import com.app.template.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeds demo accounts, restaurant settings, tables (T1-T6), and sample menu items
 * strictly when each table is empty so restarts never duplicate data.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RestaurantSettingsRepository settingsRepository;
    private final RestaurantTableRepository tableRepository;
    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedUsers();
        seedSettings();
        seedTables();
        seedMenu();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmailIgnoreCase("admin@scandine.com")) {
            userRepository.save(UserEntity.builder()
                    .name("ScanDine Owner")
                    .email("admin@scandine.com")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN.name())
                    .build());
            log.info("Seeded default ADMIN user: admin@scandine.com");
        }
        if (!userRepository.existsByEmailIgnoreCase("kitchen@scandine.com")) {
            userRepository.save(UserEntity.builder()
                    .name("Kitchen Staff")
                    .email("kitchen@scandine.com")
                    .passwordHash(passwordEncoder.encode("staff123"))
                    .role(Role.STAFF.name())
                    .build());
            log.info("Seeded default STAFF user: kitchen@scandine.com");
        }
    }

    private void seedSettings() {
        if (settingsRepository.count() == 0) {
            settingsRepository.save(RestaurantSettingsEntity.builder()
                    .restaurantName("ScanDine")
                    .tagline("Freshly Crafted, Right To Your Table")
                    .address("12 MG Road, Indiranagar, Bengaluru")
                    .phone("+91 98765 43210")
                    .taxPercent(new BigDecimal("5.00"))
                    .currencySymbol("₹")
                    .build());
            log.info("Seeded default restaurant settings.");
        }
    }

    private void seedTables() {
        if (tableRepository.count() > 0) return;
        List<RestaurantTableEntity> tables = List.of(
                buildTable("T1", "Window 2-Seater"),
                buildTable("T2", "Cozy Corner"),
                buildTable("T3", "Main Hall"),
                buildTable("T4", "Center Dining"),
                buildTable("T5", "Family Booth"),
                buildTable("T6", "Rooftop View")
        );
        tableRepository.saveAll(tables);
        log.info("Seeded {} restaurant tables (T1-T6).", tables.size());
    }

    private void seedMenu() {
        if (categoryRepository.count() > 0) return;

        MenuCategoryEntity starters = saveCategory("Starters", 1);
        MenuCategoryEntity mains = saveCategory("Mains", 2);
        MenuCategoryEntity grills = saveCategory("Grills", 3);
        MenuCategoryEntity drinks = saveCategory("Drinks", 4);
        MenuCategoryEntity desserts = saveCategory("Desserts", 5);

        List<MenuItemEntity> items = List.of(
                buildItem(starters, "Charred Paneer Tikka",
                        "Clay-oven roasted spiced cottage cheese with crisp peppers & mint chutney.",
                        "299.00", true, true, 15,
                        "https://images.unsplash.com/photo-1567188040759-fb8a883dc6d8?auto=format&fit=crop&w=900&q=80"),
                buildItem(starters, "Crispy Chilli Corn",
                        "Golden sweet corn tossed with garlic, spring onions & smoky chilli glaze.",
                        "219.00", true, false, 12,
                        "https://images.unsplash.com/photo-1541592106381-b31e9677c0e5?auto=format&fit=crop&w=900&q=80"),
                buildItem(starters, "Pepper Chicken Wings",
                        "Double-crisp wings glazed in toasted black pepper & honey butter.",
                        "329.00", false, false, 16,
                        "https://images.unsplash.com/photo-1527477396000-e27163b481c2?auto=format&fit=crop&w=900&q=80"),

                buildItem(mains, "Smoky Butter Chicken",
                        "Tender tandoori chicken simmered in rich smoky tomato-butter gravy.",
                        "349.00", false, true, 18,
                        "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?auto=format&fit=crop&w=900&q=80"),
                buildItem(mains, "Hyderabadi Dum Biryani",
                        "Fragrant saffron basmati rice slow-cooked in clay pot with spices & raita.",
                        "369.00", false, true, 22,
                        "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?auto=format&fit=crop&w=900&q=80"),
                buildItem(mains, "Wood-Fired Margherita",
                        "Artisan sourdough crust, San Marzano tomatoes, fresh mozzarella & basil.",
                        "279.00", true, true, 12,
                        "https://images.unsplash.com/photo-1574071318508-1cdbab80d002?auto=format&fit=crop&w=900&q=80"),

                buildItem(grills, "Classic Smash Burger",
                        "Flame-seared patty, melted cheddar, caramelised onions & toasted brioche.",
                        "289.00", false, false, 14,
                        "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=900&q=80"),
                buildItem(grills, "Smoked Tandoori Mushroom",
                        "Stuffed button mushrooms marinated overnight in saffron yogurt & herbs.",
                        "269.00", true, false, 15,
                        "https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=900&q=80"),

                buildItem(drinks, "Mango Passion Cooler",
                        "Chilled Alphonso mango puree, passionfruit, sparkling soda & mint.",
                        "149.00", true, false, 5,
                        "https://images.unsplash.com/photo-1546173159-315724a31696?auto=format&fit=crop&w=900&q=80"),
                buildItem(drinks, "Cold Brew Tonic",
                        "Slow-steeped house espresso layered over tonic water & fresh orange zest.",
                        "169.00", true, false, 5,
                        "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?auto=format&fit=crop&w=900&q=80"),

                buildItem(desserts, "Sizzling Choco Brownie",
                        "Warm dark-chocolate fudge brownie topped with Madagascar vanilla gelato.",
                        "229.00", true, true, 10,
                        "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=900&q=80"),
                buildItem(desserts, "Pistachio Gulab Jamun",
                        "Caramelised saffron dumplings stuffed with roasted pistachios & cream.",
                        "179.00", true, false, 8,
                        "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=900&q=80")
        );

        menuItemRepository.saveAll(items);
        log.info("Seeded {} menu categories and {} menu items.", 5, items.size());
    }

    private RestaurantTableEntity buildTable(String number, String label) {
        return RestaurantTableEntity.builder()
                .tableNumber(number)
                .label(label)
                .qrToken(CodeGenerator.qrToken(number))
                .status(TableStatus.AVAILABLE)
                .active(true)
                .build();
    }

    private MenuCategoryEntity saveCategory(String name, int sortOrder) {
        return categoryRepository.save(MenuCategoryEntity.builder()
                .name(name)
                .sortOrder(sortOrder)
                .active(true)
                .build());
    }

    private MenuItemEntity buildItem(
            MenuCategoryEntity category,
            String name,
            String description,
            String price,
            boolean veg,
            boolean bestSeller,
            int prepTimeMinutes,
            String imageUrl) {
        return MenuItemEntity.builder()
                .category(category)
                .name(name)
                .description(description)
                .price(new BigDecimal(price))
                .veg(veg)
                .bestSeller(bestSeller)
                .available(true)
                .prepTimeMinutes(prepTimeMinutes)
                .imageUrl(imageUrl)
                .build();
    }
}
