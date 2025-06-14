package com.example.split.expense.services;

import com.example.split.expense.entities.User;
import com.example.split.expense.enums.Role;
import com.example.split.expense.helper.Utils;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import java.util.Collection;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FriendService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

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
        User friend = userRepository.findById(friendId).orElseThrow(() -> new EntityNotFoundException("Friend not found ! at addFriend method."));
        user.getFriends().remove(friend);
        friend.getFriends().remove(user);
        userRepository.saveAll(Set.of(user, friend));
    }

    public Slice<User> getFriends(Pageable pageable) {

        User user = userRepository.findUserWithFriends(getCurrentUserId());
        Collection<User> friends;

        if (user.getRole() == Role.ROLE_ADMIN) {
            friends = userRepository.findAll();
        }
        else{
            friends = user.getFriends(); // Already loaded
        }

        return Utils.toSlice(friends,pageable);
    }

    @Transactional
    public void deleteUser(Long id) {
        int deleted = userRepository.deleteUserById(id);
        if (deleted == 0) {
            throw new EntityNotFoundException("User not found with ID: " + id);
        }
    }
}
