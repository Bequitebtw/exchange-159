package ru.orders.exchange.exchange.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "images")
@Getter
@Setter
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "photo_path")
    private String photoPath;

    @Column
    private String fileId;

    @Lob
    @Column(name = "image_data")
    private byte[] imageData;

    private LocalDateTime uploadedAt = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;
}
