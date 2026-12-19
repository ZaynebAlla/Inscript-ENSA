package ma.ensaf.inscript.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="etudiant",uniqueConstraints=@UniqueConstraint(columnNames="cne"))
public class Etudiant {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true) private String cne;
    @Column(nullable=false) private String nom;
    @Column(nullable=false) private String prenom;
    @Column(nullable=false) private String filiere;
    @Column(name="mot_de_passe",nullable=false) private String motDePasse;
    @OneToMany(mappedBy="etudiant") private List<Inscription> inscriptions=new ArrayList<>();
    public Etudiant(){}
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getCne(){return cne;} public void setCne(String v){cne=v;}
    public String getNom(){return nom;} public void setNom(String v){nom=v;}
    public String getPrenom(){return prenom;} public void setPrenom(String v){prenom=v;}
    public String getFiliere(){return filiere;} public void setFiliere(String v){filiere=v;}
    public String getMotDePasse(){return motDePasse;} public void setMotDePasse(String v){motDePasse=v;}
    public List<Inscription> getInscriptions(){return inscriptions;}
}
