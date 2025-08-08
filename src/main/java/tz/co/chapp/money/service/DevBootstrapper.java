package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.entity.Role;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.KycStatus;
import tz.co.chapp.money.enums.WalletStatus;
import tz.co.chapp.money.enums.WalletType;
import tz.co.chapp.money.repository.RoleRepository;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
@Profile("dev") // only runs when spring.profiles.active=dev
@RequiredArgsConstructor
public class DevBootstrapper implements CommandLineRunner {

    private static final String SYSTEM_PHONE = "+255700000000";
    private static final String SYSTEM_NAME = "ChappMoney System";

    private final UserRepository userRepo;
    private final WalletRepository walletRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final SystemConfigService configService;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepo.count() > 0) {
            System.out.println("✅ Skipping dev bootstrap: users already exist.");
            ensureSystemWalletAttached(); // ensure fix still runs if data was partial
            return;
        }

        System.out.println("🚀 Bootstrapping development environment...");

        // Ensure base roles
        Role userRole  = ensureRole("USER");
        Role agentRole = ensureRole("AGENT");
        Role adminRole = ensureRole("ADMIN");

        // Seed users
        User user   = ensureUser("+255752936798", "John User",  "0000", Set.of(userRole), false);
        User agent  = ensureUser("+255743139824", "Jane Agent", "0000", Set.of(agentRole), true);
        User admin  = ensureUser("+255659803936", "Alan Admin", "0000", Set.of(adminRole), false);
        User system = ensureSystemUser(adminRole); // system-owned assets

        // Wallets
        ensureWallet(user,   WalletType.USER,  BigDecimal.valueOf(10_000));
        ensureWallet(agent,  WalletType.USER,  BigDecimal.valueOf(10_000));
        ensureWallet(admin,  WalletType.USER,  BigDecimal.valueOf(10_000));
        ensureWallet(agent,  WalletType.FLOAT, BigDecimal.valueOf(50_000));

        // SYSTEM wallet must be attached to SYSTEM user (avoids null user_id)
        ensureWallet(system, WalletType.SYSTEM, BigDecimal.valueOf(1_000_000));

        // Configs (idempotent save)
        configService.set("WALLET_TOPUP_DAILY_LIMIT", "1000000");
        configService.set("WALLET_WITHDRAW_DAILY_LIMIT", "300000");
        configService.set("REFERRAL_REWARD_REFEREE", "50");
        configService.set("REFERRAL_REWARD_REFERRER", "100");
        configService.set("FRAUD_RAPID_TXN_THRESHOLD", "5");
        configService.set("FRAUD_RAPID_TXN_WINDOW", "1");
        configService.set("FRAUD_MAX_SCORE", "50");

        System.out.println("✅ Dev bootstrap complete.");
    }

    private Role ensureRole(String name) {
        return roleRepo.findByName(name).orElseGet(() -> {
            Role r = new Role();
            r.setName(name);
            r.setPermissions(new HashSet<>());
            return roleRepo.save(r);
        });
    }

    private User ensureUser(String phone, String name, String pin, Set<Role> roles, boolean isAgent) {
        return userRepo.findByPhone(phone).orElseGet(() -> {
            User u = User.builder()
                    .phone(phone)
                    .fullName(name)
                    .password(passwordEncoder.encode(pin))
                    .kycStatus(KycStatus.VERIFIED)
                    .roles(roles)
                    .isAgent(isAgent)
                    .build();
            return userRepo.saveAndFlush(u); // ensure ID before wallet linkage
        });
    }

    private User ensureSystemUser(Role anyRole) {
        // Use ADMIN role to keep permissions simple in dev; or create a dedicated "SYSTEM" role if you prefer
        return userRepo.findByPhone(SYSTEM_PHONE).orElseGet(() -> {
            User sys = User.builder()
                    .phone(SYSTEM_PHONE)
                    .fullName(SYSTEM_NAME)
                    .password(passwordEncoder.encode("!system!")) // not used, but required
                    .kycStatus(KycStatus.VERIFIED)
                    .roles(Set.of(anyRole))
                    .isAgent(false)
                    .build();
            return userRepo.saveAndFlush(sys);
        });
    }

    private void ensureWallet(User user, WalletType type, BigDecimal initialBalance) {
        if (walletRepo.findByUserAndType(user, type).isPresent()) return;

        Wallet w = Wallet.builder()
                .user(user) // IMPORTANT: never null
                .type(type)
                .balance(initialBalance)
                .status(WalletStatus.ACTIVE)
                .isFrozen(false)
                .build();

        if (user.getWallets() != null) {
            user.getWallets().add(w); // keep inverse side in sync (optional)
        }

        walletRepo.saveAndFlush(w);
    }

    /**
     * If someone already created a SYSTEM wallet without a user (previous buggy runs),
     * try to attach it to the system user to heal the state.
     */
    private void ensureSystemWalletAttached() {
        Optional<Wallet> orphanSystem = walletRepo.findByType(WalletType.SYSTEM)
                .filter(w -> w.getUser() == null);

        if (orphanSystem.isPresent()) {
            Role adminRole = ensureRole("ADMIN");
            User system = ensureSystemUser(adminRole);
            Wallet sysWallet = orphanSystem.get();
            sysWallet.setUser(system);
            walletRepo.saveAndFlush(sysWallet);
            System.out.println("🩹 Attached existing SYSTEM wallet to SYSTEM user.");
        }
    }
}
