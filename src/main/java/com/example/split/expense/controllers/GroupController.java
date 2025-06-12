package com.example.split.expense.controllers;

import com.example.split.expense.dtos.GroupRequestDto;
import com.example.split.expense.dtos.ResponseDTO;
import com.example.split.expense.entities.Group;
import com.example.split.expense.enums.OperationStatus;
import com.example.split.expense.services.GroupService;
import com.example.split.expense.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/group")
public class GroupController {

    private GroupService groupService;

    @PostMapping("/add")
    public ResponseDTO addGroup(@Valid @RequestBody GroupRequestDto groupRequestDto){

        groupService.createGroup(groupRequestDto);
        return ResponseDTO.success("Grouop created successfully");
    }

    @GetMapping()
    public ResponseEntity<?> getAllGroup(){

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @JsonView(Views.WithUserIds.class)
    public ResponseDTO<?> getGroup(@PathVariable Long id){

        Group group = groupService.getGroup(id);
        return ResponseDTO.success("Group is fetched successfully !","Group",group);
    }

    @PutMapping("/{id}")
    public ResponseDTO<?> updateGroup(@PathVariable Long id, @Valid @RequestBody GroupRequestDto groupRequestDto){

        groupService.updateGroup(id,groupRequestDto);
        return ResponseDTO.success("Group is updated successfully !");
    }

    @PatchMapping("/{id}")
    public ResponseDTO<?> changeSettledStatus(@PathVariable Long id, boolean isSettled){
        groupService.changeSettledStatus(id,isSettled);
    }

    @DeleteMapping("/{id}")
    public ResponseDTO<?> deleteGroup(@PathVariable Long id){

        groupService.deleteGroup(id);
        return ResponseDTO.success("Group is deleted successfully !");
    }

}
