package com.example.split.expense.services;

import com.example.split.expense.dtos.UpdateProfileDto;
import com.example.split.expense.entities.Group;
import com.example.split.expense.entities.User;
import com.example.split.expense.enums.Role;
import com.example.split.expense.helper.Utils;
import com.example.split.expense.repositories.GroupRepository;
import com.example.split.expense.repositories.RefreshTokenRepository;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FriendService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final GroupRepository groupRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private static final Logger log = LoggerFactory.getLogger(FriendService.class);

    public Long getCurrentUserId() {
        return jwtService.getCurrentUserId(); // Helper method
    }

    public User getCurrentUser() {
        return userRepository.findById(getCurrentUserId()).orElseThrow(() -> new EntityNotFoundException("User not found ! at getCurrentUser method."));
    }

    @Transactional
    public void addFriend(Long friendId) {
        User user = getCurrentUser();
        User friend = userRepository.findById(friendId)
                .orElseThrow(() -> new EntityNotFoundException("Friend not found"));

        if (user.equals(friend)) {
            throw new IllegalArgumentException("Cannot add self as friend");
        }

        // More efficient relationship management
        if (user.getFriends().contains(friend)) {
            throw new IllegalArgumentException("User is already in friend-list");
        }
        user.getFriends().add(friend);
        userRepository.save(user);
    }

    @Transactional
    public void updateBalance(BigDecimal balance, Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found ! at update balance"));
        user.setCurrentBalance(user.getCurrentBalance().add(balance));
        userRepository.save(user);
    }

    @Transactional
    public void removeFriend(Long friendId) {
        User user = getCurrentUser();

        User friend = user.getFriends().stream()
                .filter(f -> f.getId().equals(friendId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Friend not found ! at addFriend method."));

        user.getFriends().remove(friend);
        userRepository.save(user);
    }

    public Slice<User> getFriends(Pageable pageable) {

        User user = userRepository.findUserWithFriends(getCurrentUserId());
        Collection<User> friends;

        if (user.getRole().equals(Role.ROLE_ADMIN)) {
            friends = userRepository.findAll();
            friends.remove(user);
        } else {
            friends = user.getFriends(); // Already loaded
        }

        return Utils.toSlice(friends, pageable);
    }

    @Transactional
    public Set<String> updateProfile(UpdateProfileDto dto) {

        User user = getCurrentUser();
        Set<String> fields = new HashSet<>(Arrays.asList("email", "first-name", "last-name"));

        if (dto.getEmail() != null && !(user.getEmail().equals(dto.getEmail()))) {
            SecurityContextHolder.clearContext();
            user.setEmail(dto.getEmail());
            fields.remove("email");
        }

        if (dto.getFirstName() != null && !(user.getFirstName().equals(dto.getFirstName()))) {
            user.setFirstName(dto.getFirstName());
            fields.remove("first-name");
        }

        if (dto.getLastName() != null && !(user.getLastName().equals(dto.getLastName()))) {
            user.setLastName(dto.getLastName());
            fields.remove("last-name");
        }
        if (fields.isEmpty()) {
            userRepository.save(user);
        }

        return fields;
    }

    @Transactional
    public void deleteUser(Long id) {

        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found ! at deleteUser"));

        Set<Group> groups = user.getGroups();
        Set<Group> groupSet = groups.stream().filter(group -> group.getUsers().contains(user)).collect(Collectors.toSet());
        Set<Group> updateGroup = new HashSet<>();

        for (Group group : groupSet) {
            group.getUsers().remove(user);
            updateGroup.add(group);
        }
        groupRepository.saveAll(updateGroup);

        // Remove the rows that point to this user, otherwise the database refuses the delete
        user.getFriends().clear();
        user.getFriendOf().forEach(other -> other.getFriends().remove(user));
        userRepository.flush();
        refreshTokenRepository.deleteByUserId(id);

        int deleted = userRepository.deleteUserById(id);

        if (deleted == 0) {
            throw new EntityNotFoundException("User not found with ID: " + id);
        }
    }
}
