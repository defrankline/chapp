package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.dto.*;
import tz.co.chapp.money.entity.Permission;
import tz.co.chapp.money.entity.Role;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.KycStatus;
import tz.co.chapp.money.enums.WalletStatus;
import tz.co.chapp.money.enums.WalletType;
import tz.co.chapp.money.repository.RoleRepository;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;
import tz.co.chapp.money.security.JwtService;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final WalletRepository walletRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RoleRepository roleRepo;
    private final OtpService otpService;
    private final RewardService rewardService;
    private final SystemConfigService configService;
    private final PromoRewardService promoRewardService;
    private final NotificationService notificationService;

    public void requestOtp(OtpRequest request) {
        if (userRepo.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Phone number already registered");
        }
        otpService.sendOtp(request.getPhone());
    }

    public boolean verifyOtp(OtpVerifyRequest request, String ip) {
        return otpService.verifyOtp(request.getPhone(), request.getCode(), ip);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepo.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Phone already exists");
        }

        Role userRole = roleRepo.findByName("USER")
                .orElseThrow(() -> new RuntimeException("Default USER role not configured"));

        User user = User.builder()
                .phone(request.getPhone())
                .fullName(request.getFullName())
                .password(passwordEncoder.encode(request.getPin()))
                .nationalId(request.getNationalId())
                .kycStatus(KycStatus.PENDING)
                .roles(Set.of(userRole))
                .isAgent(request.isAgent()) // ✅ you likely want this mapped from request
                .build();

        // ✅ Handle referral if exists
        if (request.getReferralCode() != null && !request.getReferralCode().isBlank()) {
            userRepo.findByReferralCode(request.getReferralCode())
                    .ifPresent(user::setReferredBy);
        }

        user = userRepo.save(user);

        // ✅ Generate & assign referral code
        String generatedCode = "CHAPP" + user.getId();
        user.setReferralCode(generatedCode);
        userRepo.save(user);

        // ✅ Create main USER wallet
        Wallet wallet = Wallet.builder()
                .user(user)
                .balance(BigDecimal.ZERO)
                .status(WalletStatus.ACTIVE)
                .type(WalletType.USER)
                .isFrozen(false)
                .build();
        walletRepo.save(wallet);

        // ✅ If agent, create FLOAT wallet
        if (user.isAgent()) {
            Wallet floatWallet = Wallet.builder()
                    .user(user)
                    .type(WalletType.FLOAT)
                    .balance(BigDecimal.ZERO)
                    .status(WalletStatus.ACTIVE)
                    .isFrozen(false)
                    .build();
            walletRepo.save(floatWallet);
        }

        // ✅ Generate JWT token
        String token = jwtService.generateToken(user);

        // ✅ Referral rewards
        BigDecimal refereeBonus = promoRewardService.getActivePromoBonus("REFERRAL_REFEREE")
                .orElse(configService.getDecimal("REFERRAL_REWARD_REFEREE", BigDecimal.valueOf(50)));

        BigDecimal referrerBonus = promoRewardService.getActivePromoBonus("REFERRAL_REFERRER")
                .orElse(configService.getDecimal("REFERRAL_REWARD_REFERRER", BigDecimal.valueOf(100)));

        if (user.getReferredBy() != null) {
            rewardService.earn(refereeBonus, "Referral bonus (referee)");
            rewardService.earnForUser(user.getReferredBy(), referrerBonus, "Referral bonus (referrer)");

            notificationService.sendSms(user.getPhone(),
                    "🎁 Welcome! You earned " + refereeBonus + " points for using a referral code.");

            notificationService.sendSms(user.getReferredBy().getPhone(),
                    "🎉 Your referral just signed up. You earned " + referrerBonus + " reward points!");
        }

        return new AuthResponse(
                token,
                user.getFullName(),
                Set.of("USER"),
                null
        );
    }


    public AuthResponse login(AuthRequest request) {
        User user = userRepo.findByPhone(request.getPhone())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPin(), user.getPassword())) {
            throw new BadCredentialsException("Invalid PIN");
        }

        String token = jwtService.generateToken(user);

        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        Set<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .collect(Collectors.toSet());

        return new AuthResponse(token, user.getFullName(), roles, permissions);
    }

}

