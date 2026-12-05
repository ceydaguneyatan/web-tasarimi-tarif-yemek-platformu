package com.tarifplatformu.backend.config;

import com.tarifplatformu.backend.entity.Category;
import com.tarifplatformu.backend.entity.Role;
import com.tarifplatformu.backend.entity.User;
import com.tarifplatformu.backend.repository.CategoryRepository;
import com.tarifplatformu.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        List<Category> defaultCategories = List.of(
                Category.builder().name("Kahvaltı").description("Güne zinde başlatan kahvaltılık tarifler").build(),
                Category.builder().name("Çorba").description("Sıcak ve besleyici çorbalar").build(),
                Category.builder().name("Ana Yemek").description("Doyurucu öğle ve akşam yemekleri").build(),
                Category.builder().name("Yardımcı Yemek").description("Ana yemeklere eşlik eden pilav, makarna ve garnitür tarifleri").build(),
                Category.builder().name("Salata").description("Taze ve hafif salata tarifleri").build(),
                Category.builder().name("Tatlı").description("Sütlü ve şerbetli tatlılar").build(),
                Category.builder().name("Atıştırmalık").description("Ara öğün ve pratik atıştırmalıklar").build()
        );

        for (Category cat : defaultCategories) {
            if (categoryRepository.findByName(cat.getName()).isEmpty()) {
                categoryRepository.save(cat);
            }
        }

        if (userRepository.findByUsername("admin").isEmpty()) {
            userRepository.save(User.builder()
                    .username("admin")
                    .email("admin@tarif.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build());
        }

        if (userRepository.findByUsername("ceyda").isEmpty()) {
            userRepository.save(User.builder()
                    .username("ceyda")
                    .email("ceyda@tarif.com")
                    .password(passwordEncoder.encode("ceyda123"))
                    .role(Role.USER)
                    .build());
        }
    }
}
