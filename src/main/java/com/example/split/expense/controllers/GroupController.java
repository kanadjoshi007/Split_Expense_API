package com.example.split.expense.controllers;

import com.example.split.expense.dtos.GroupRequestDto;
import com.example.split.expense.dtos.ResponseDTO;
import com.example.split.expense.entities.Group;
import com.example.split.expense.services.GroupService;
import com.example.split.expense.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/group")
public class GroupController {

    private final GroupService groupService;

    @PostMapping("/add")
    public ResponseDTO addGroup(@Valid @RequestBody GroupRequestDto groupRequestDto) {

        groupService.createGroup(groupRequestDto);
        return ResponseDTO.success("Group created successfully", HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @JsonView(Views.WithUserIds.class)
    @PreAuthorize("@groupService.isMember(#id) or hasRole('ADMIN')")
    public ResponseDTO<?> getGroup(@PathVariable Long id) {

        Group group = groupService.getGroup(id);
        return ResponseDTO.success("Group is fetched successfully", "Group", group, HttpStatus.OK);
    }

    @PatchMapping("/{id}")
//    @PreAuthorize("@groupService.isGroupOwner(#id) or hasRole('ADMIN')")
    public ResponseDTO<?> updateGroup(@PathVariable Long id, @RequestBody GroupRequestDto groupRequestDto) {
        if (groupRequestDto.getUserIds().isEmpty()) {
            throw new IllegalArgumentException("Please Select at least one user !");
        }
        Set<String> unChangedFields = groupService.updateGroup(id, groupRequestDto);
        String message;

        if (unChangedFields.isEmpty()) {
            message = "Group is updated successfully";
        } else{
            message = "No Change in group !";
        }
        return ResponseDTO.success(message, HttpStatus.OK);
    }

    @PatchMapping("/{id}/change-settled-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseDTO<?> changeSettledStatus(@PathVariable Long id, boolean isSettled) {
        groupService.changeSettledStatus(id, isSettled);
        return ResponseDTO.success("Settle status changed successfully", HttpStatus.OK);
    }

    @GetMapping("/all")
    public ResponseDTO<?> getAllGroup(
            @RequestParam(defaultValue = "0", name = "page") int page,
            @RequestParam(defaultValue = "10", name = "size") int size
    ) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        return ResponseDTO.success("Groups are fetched successfully", "Groups", groupService.getAllGroups(pageable), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@groupService.isGroupOwner(#id) or hasRole('ADMIN')")
    public ResponseDTO<?> deleteGroup(@PathVariable Long id) {

        groupService.deleteGroup(id);
        return ResponseDTO.success("Group is deleted successfully", HttpStatus.NO_CONTENT);
    }
}