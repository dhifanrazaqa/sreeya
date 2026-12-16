package com.sreeya.assetlending.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.sreeya.assetlending.entity.Asset;
import com.sreeya.assetlending.entity.AssetStatus;
import com.sreeya.assetlending.entity.Role;
import com.sreeya.assetlending.entity.User;
import com.sreeya.assetlending.repository.AssetRepository;
import com.sreeya.assetlending.repository.UserRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AssetRepository assetRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
        UserRepository userRepository,
        AssetRepository assetRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.assetRepository = assetRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedAssets();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return ;
        User admin = createUser("admin", "admin123", "Administrator", Role.ADMIN);
        User user = createUser("user", "user123", "Karyawan Demo", Role.USER);
        User budi = createUser("budi", "user123", "Budi Santoso", Role.USER);

        userRepository.saveAll(List.of(admin, user, budi));
    }

    private User createUser(String username, String rawPassword, String fullname, Role role) {
        User u = new User();
        u.setUsername(username);
        u.setFullName(fullname);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        return u;
    }

    private void seedAssets() {
        if (assetRepository.count() > 0) return;

        Asset a1 = createAsset("MacBook Pro 14\"", "LPT-001", "Laptop", AssetStatus.AVAILABLE);
        Asset a2 = createAsset("ThinkPad X1 Carbon", "LPT-002", "Laptop", AssetStatus.AVAILABLE);
        Asset a3 = createAsset("Epson EB-X51", "PRJ-001", "Proyektor", AssetStatus.AVAILABLE);
        Asset a4 = createAsset("Sony A7 IV", "CAM-001", "Kamera", AssetStatus.AVAILABLE);

        assetRepository.saveAll(List.of(a1, a2, a3, a4));
    }

    private Asset createAsset(String name, String code, String category, AssetStatus status) {
        Asset a = new Asset();
        a.setName(name);
        a.setAssetCode(code);
        a.setCategory(category);
        a.setStatus(status);
        return a;
    }
}
