package com.example.split.expense.controllers;

import com.example.split.expense.dtos.ResponseDTO;
import com.example.split.expense.dtos.UpdateProfileDto;
import com.example.split.expense.entities.User;
import com.example.split.expense.services.FriendService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {
    private final FriendService friendService;

    @GetMapping("/profile/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == @friendService.getCurrentUserId()")
    public ResponseDTO<?> getProfile(@PathVariable Long id) {
        User currentUser = friendService.getCurrentUser();

        Map<String, String> userProfile = new HashMap<>();
        userProfile.put("First Name", currentUser.getFirstName());
        userProfile.put("Last Name", currentUser.getLastName());
        userProfile.put("Email", currentUser.getEmail());
        userProfile.put("Balance", String.valueOf(currentUser.getCurrentBalance()));

        return ResponseDTO.success("User profile fetched Successfully", "Profile", userProfile, HttpStatus.OK);
    }

    @PatchMapping("/profile/update-balance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseDTO<?> updateBalance(HttpServletRequest request) {

        BigDecimal amount = new BigDecimal(request.getParameter("balance"));
        if(amount.compareTo(BigDecimal.ZERO) < 0)
        {
            throw new IllegalArgumentException("Amount should be positive number !");
        }
        friendService.updateBalance(amount, Long.valueOf(request.getParameter("id")));
        return ResponseDTO.success("Balance updated Successfully", HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/profile/update")
    public ResponseDTO<?> updateProfile(@Valid @RequestBody UpdateProfileDto updateProfileDto) {

        Set<String> unChangedfields = friendService.updateProfile(updateProfileDto);
        String message;
        if(!(unChangedfields.contains("email")))
        {
            message = "User updated Successfully please login again !";
        } else if (unChangedfields.isEmpty()) {
            message = "No change in user profile !";
        }else{
            message = "User updated Successfully !";
        }
        return ResponseDTO.success(message, HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #id == @friendService.getCurrentUserId()")
    public ResponseDTO<?> deleteUser(@PathVariable("userId") @Min(1) Long id) {
        friendService.deleteUser(id);
        return ResponseDTO.success("User deleted Successfully", HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{friendId}/addFriend")
    public ResponseDTO<?> addFriend(@PathVariable Long friendId) {

        friendService.addFriend(friendId);
        return ResponseDTO.success("Friend added successfully", HttpStatus.OK);
    }

    @DeleteMapping("/friends/{friendId}")
    public ResponseDTO<?> removeFriend(@PathVariable Long friendId) {

        friendService.removeFriend(friendId);
        return ResponseDTO.success("User removed successfully", HttpStatus.OK);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('friend:read')")
    public ResponseDTO<?> getFriends(
            @RequestParam(defaultValue = "0", name = "page") int page,
            @RequestParam(defaultValue = "10", name = "size") int size
    ) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("firstName").ascending());
        return ResponseDTO.success("Friends fetched successfully !", "Friends", friendService.getFriends(pageable), HttpStatus.OK);
        // friendService.getFriends(pageable) will return Slice<User>
    }
}
