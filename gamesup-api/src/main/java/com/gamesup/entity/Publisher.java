package com.gamesup.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un éditeur de jeux de société.
 * Exemples : Days of Wonder, Asmodee, Gigamic, etc.
 */
@Entity
@Table(name = "publishers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Publisher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 100)
    private String country;

    @Column
    private Integer foundedYear;

    @OneToMany(mappedBy = "publisher")
    @Builder.Default
    private List<Game> games = new ArrayList<>();
}
