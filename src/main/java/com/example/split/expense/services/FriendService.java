package com.example.split.expense.services;

import com.example.split.expense.dtos.UpdateProfileDto;
import com.example.split.expense.entities.Group;
import com.example.split.expense.entities.User;
import com.example.split.expense.enums.Role;
import com.example.split.expense.helper.Utils;
import com.example.split.expense.repositories.GroupRepository;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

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

    public Long getCurrentUserId() {
        return jwtService.getCurrentUserId(); // Helper method
    }

    public User getCurrentUser() {
        return userRepository.findById(getCurrentUserId()).orElseThrow(() -> new EntityNotFoundException("User not found ! at getCurrentUser method."));
    }

    @Transactional
    public void addFriend(Long friendId) {
        User user = getCurrentUser();
        User friend = userRepository.findById(friendId).orElseThrow(() -> new EntityNotFoundException("Friend not found ! at addFriend method."));

        if (!user.equals(friend)) {
            // adding both the side
            user.getFriends().add(friend);
            friend.getFriends().add(user);
        }
        userRepository.saveAll(Set.of(user, friend));
    }

    @Transactional
    public void removeFriend(Long friendId) {
        User user = getCurrentUser();

        User friend = user.getFriends().stream()
                .filter(f -> f.getId().equals(friendId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Friend not found ! at addFriend method."));

        user.getFriends().remove(friend);
        friend.getFriends().remove(user);
        userRepository.saveAll(Set.of(user, friend));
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
    public void updateProfile(UpdateProfileDto updateProfileDto) {

        User currentUser = getCurrentUser();
        Set<String> fields = new HashSet<>();

        if (!(currentUser.getFirstName().equals(updateProfileDto.getFirstName()))) {
            currentUser.setFirstName(updateProfileDto.getFirstName());
        } else {
            fields.add("first-name");
        }
        ;

        if (!(currentUser.getLastName().equals(updateProfileDto.getLastName()))) {
            currentUser.setLastName(updateProfileDto.getLastName());
        } else {
            fields.add("last-name");
        }

        if (!(currentUser.getEmail().equals(updateProfileDto.getEmail()))) {
            currentUser.setEmail(updateProfileDto.getEmail());
        } else {
            fields.add("email");
        }

        if (!fields.isEmpty()) {
            throw new RuntimeException("Old and new " + fields.toString() + " can not be same");
        }
        userRepository.save(currentUser);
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
        int deleted = userRepository.deleteUserById(id);

        if (deleted == 0) {
            throw new EntityNotFoundException("User not found with ID: " + id);
        }
    }
}
