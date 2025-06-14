package com.example.split.expense.controllers;

import com.example.split.expense.dtos.ResponseDTO;
import com.example.split.expense.services.FriendService;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {
    private final FriendService friendService;

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    public ResponseDTO<?> deleteUser(@PathVariable("id") @Min(1) Long id) {
        friendService.deleteUser(id);
        return ResponseDTO.success("User deleted Successfully", HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{friendId}")
    public ResponseDTO<?> addFriend(@PathVariable Long friendId){

        friendService.addFriend(friendId);
        return ResponseDTO.success("User deleted successfully",HttpStatus.OK);
    }

    @PatchMapping("/{friendId}")
    public ResponseDTO<?> removeFriend(@PathVariable Long friendId){

        friendService.removeFriend(friendId);
        return ResponseDTO.success("User deleted successfully",HttpStatus.OK);
    }

    @GetMapping("/all")
    public ResponseDTO<?> getFriends(
            @RequestParam(defaultValue = "0",name = "page") int page,
            @RequestParam(defaultValue = "10",name = "size") int size
    ){

        Pageable pageable = PageRequest.of(page, size,Sort.by("firstName").ascending());
        return ResponseDTO.success("Friends fetched successfully !","Friends",friendService.getFriends(pageable),HttpStatus.OK);
        // friendService.getFriends(pageable) will return Slice<User>
    }
}
