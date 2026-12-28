package com.formation.bibliotheque.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Emprunt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "date_emprunt", nullable = false)
    private LocalDate dateEmprunt;
    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDate dateRetourPrevue;
    @Column(name = "date_retour_effective")
    private LocalDate dateRetourEffective;
    @Enumerated(EnumType.STRING)
    private StatutEmprunt statut;
    @Column(name = "nom_emprunteur", nullable = false)
    private String nomEmprunteur;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livre_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Livre livre;
}
