package com.ecommerce.auth.service;

import com.ecommerce.auth.dto.AuthDtos.*;
import com.ecommerce.auth.repository.AddressRepository;
import com.ecommerce.auth.repository.RoleRepository;
import com.ecommerce.auth.repository.UserRepository;
import com.ecommerce.common.entity.Address;
import com.ecommerce.common.entity.Role;
import com.ecommerce.common.entity.User;
import com.ecommerce.common.enums.RoleName;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.common.exception.UnauthorizedException;
import com.ecommerce.common.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       AddressRepository addressRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.addressRepository = addressRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }

        Role customerRole = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseThrow(() -> new ResourceNotFoundException("Customer role not initialized."));

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(request.phone().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(customerRole);
        user.setEnabled(true);

        User saved = userRepository.save(user);
        log.info("Registered new customer id={} email={}", saved.getId(), saved.getEmail());

        String token = jwtTokenProvider.generateToken(
                saved.getId(), saved.getEmail(), saved.getFullName(), saved.getRole().getName().name());
        return new AuthResponse(token, "Bearer", toUserDto(saved));
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        if (!user.isEnabled()) {
            throw new UnauthorizedException("Your account has been disabled. Contact support.");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        log.info("User logged in: id={} email={} role={}",
                user.getId(), user.getEmail(), user.getRole().getName());

        String token = jwtTokenProvider.generateToken(
                user.getId(), user.getEmail(), user.getFullName(), user.getRole().getName().name());
        return new AuthResponse(token, "Bearer", toUserDto(user));
    }

    public UserDto getProfile(Long userId) {
        return toUserDto(findUserOrThrow(userId));
    }

    @Transactional
    public UserDto updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUserOrThrow(userId);
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone().trim());
        return toUserDto(userRepository.save(user));
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream().map(this::toUserDto).toList();
    }

    public long countCustomers() {
        return userRepository.countByRoleName(RoleName.ROLE_CUSTOMER);
    }

    public List<AddressDto> getUserAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByDefaultAddressDescUpdatedAtDesc(userId)
                .stream().map(this::toAddressDto).toList();
    }

    @Transactional
    public AddressDto addAddress(Long userId, AddressRequest req) {
        User user = findUserOrThrow(userId);
        if (req.defaultAddress()) {
            clearDefaultAddresses(userId);
        }
        Address addr = new Address();
        addr.setUser(user);
        addr.setRecipientName(req.recipientName().trim());
        addr.setPhone(req.phone().trim());
        addr.setStreetAddress(req.streetAddress().trim());
        addr.setCity(req.city().trim());
        addr.setState(req.state().trim());
        addr.setPostalCode(req.postalCode().trim());
        addr.setCountry(req.country() == null || req.country().isBlank() ? "India" : req.country().trim());
        addr.setDefaultAddress(req.defaultAddress());
        return toAddressDto(addressRepository.save(addr));
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address addr = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found."));
        addressRepository.delete(addr);
    }

    public User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    private void clearDefaultAddresses(Long userId) {
        List<Address> existing = addressRepository.findByUserIdOrderByDefaultAddressDescUpdatedAtDesc(userId);
        for (Address a : existing) {
            if (a.isDefaultAddress()) {
                a.setDefaultAddress(false);
                addressRepository.save(a);
            }
        }
    }

    private UserDto toUserDto(User u) {
        return new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(),
                u.getRole().getName().name(), u.isEnabled(), u.getCreatedAt());
    }

    private AddressDto toAddressDto(Address a) {
        return new AddressDto(a.getId(), a.getRecipientName(), a.getPhone(),
                a.getStreetAddress(), a.getCity(), a.getState(), a.getPostalCode(),
                a.getCountry(), a.isDefaultAddress());
    }
}
