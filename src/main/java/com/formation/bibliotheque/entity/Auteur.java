package com.formation.bibliotheque.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Auteur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private String nationalite;
    @OneToMany(mappedBy = "auteur")
    @ToString.Exclude
    private List<Livre> livres = new ArrayList<>();
}
