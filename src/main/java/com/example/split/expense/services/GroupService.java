package com.example.split.expense.services;

import com.example.split.expense.dtos.GroupRequestDto;
import com.example.split.expense.entities.Group;
import com.example.split.expense.entities.User;
import com.example.split.expense.repositories.GroupRepository;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    @Transactional
    public void createGroup(GroupRequestDto groupRequestDto) {

        Group group = new Group();
        group.setTitle(groupRequestDto.getTitle());
        group.setSetteled(groupRequestDto.isSetteled());
        group.setUsers(Set.copyOf(userRepository.findAllById(groupRequestDto.getUserIds())));

        groupRepository.save(group);
    }

    @Transactional
    public Group getGroup(Long groupId) {

        return groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at getGroup method"));
    }

    @Transactional
    public void updateGroup(Long groupId, GroupRequestDto groupRequestDto) {

        Group group = groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at updateGroup method"));
        Set<Long> oldMemberIds = group.getUsers().stream().map(User::getId).collect(Collectors.toSet());
        group.setTitle(groupRequestDto.getTitle());
        group.setSetteled(groupRequestDto.isSetteled());

        Set<Long> newMemberIds = groupRequestDto.getUserIds();
        Set<User> removeElement = new HashSet<>();
        Set<Long> addElement = new HashSet<>();

        oldMemberIds.forEach(oldMemberId -> {
            if (!newMemberIds.contains(oldMemberId)) {
                newMemberIds.remove(oldMemberId);
                removeElement.add(group.getUsers().stream().filter(oldMember-> oldMember.getId().equals(oldMemberId)).findFirst());
            }
        });

        /*
            old : 1 , 2 , 3
            new : 2 , 3 , 4

            filter(oldmember-> !newmember.contains(oldmember))

         */

        group.setUsers(Set.copyOf(userRepository.findAllById(newMembers)));

        groupRepository.save(group);
    }

    @Transactional
    public void changeSettledStatus(Long groupId, boolean isSettled) {
        Group group = groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at changeSettledStatus method"));
        group.setSetteled(isSettled);
        groupRepository.save(group);
    }

    @Transactional
    public void deleteGroup(Long groupId) {
        groupRepository.deleteById(groupId);
    }
}
