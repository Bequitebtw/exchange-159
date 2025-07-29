package ru.orders.exchange.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "users")
@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Setter
public class User {
    @Id
    @Column(name = "chat_id")
    private Long chatId;
    @Column
    private String name;
    @Column
    private String username;
    @Column
    private Integer years;
    @Column
    private Boolean enabled = true;
    @Column
    private String city;
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Item> items = new ArrayList<>();
    @Column(name = "created_at")
    private final LocalDateTime createdAt = LocalDateTime.now();
}
