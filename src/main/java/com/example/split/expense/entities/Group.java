package com.example.split.expense.entities;

import com.example.split.expense.views.ExpenseGroupView;
import com.example.split.expense.views.Views;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "`group`", indexes = {
        @Index(name = "idx_group_id", columnList = "id", unique = true)
})
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class Group {

    @EqualsAndHashCode.Include
    @ToString.Include
    @JsonView({Views.Summary.class, ExpenseGroupView.WithGruopDetails.class})
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ToString.Include
    @JsonView({Views.Summary.class, ExpenseGroupView.WithGruopDetails.class})
    @NotBlank(message = "Title cannot be empty")
    @Size(max = 100, message = "Title must be ≤ 100 characters")
    private String title;

    @ToString.Include
    @Column(name = "is_settled")
    @Builder.Default
    private boolean setteled = true;

    @JsonView(Views.WithUserIds.class)
    @ManyToMany
    @JoinTable(
            name = "user_group",
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @JsonIgnore
    private Set<User> users = new HashSet();

    @ToString.Include
    @NotNull
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private User groupOwner;

    @OneToMany(mappedBy = "group",cascade = CascadeType.ALL,orphanRemoval = true)
    private Set<Settlement> settlements;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
