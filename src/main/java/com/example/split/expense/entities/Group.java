package com.example.split.expense.entities;

import com.example.split.expense.views.ExpenseGroupView;
import com.example.split.expense.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "`group`", indexes = {
        @Index(name = "idx_group_id", columnList = "id", unique = true)
})
@Data
@NoArgsConstructor
public class Group {

    @JsonView({Views.Summary.class, ExpenseGroupView.WithGruopDetails.class})
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonView({Views.Summary.class, ExpenseGroupView.WithGruopDetails.class})
    @NotBlank(message = "Title cannot be empty")
    @Size(max = 100, message = "Title must be ≤ 100 characters")
    private String title;

    @Column(name = "is_settled")
    private boolean setteled;

    @JsonView(Views.WithUserIds.class)
    @ManyToMany
    @JoinTable(
            name = "user_group",
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> users = new HashSet();

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private User groupOwner;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
