package ma.ensaf.inscript.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="inscription",uniqueConstraints=@UniqueConstraint(columnNames={"etudiant_id","module_code"}))
public class Inscription {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="etudiant_id") private Etudiant etudiant;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="module_code") private Module module;
    @Column(name="date_inscription",nullable=false) private LocalDate dateInscription;
    public Inscription(){}
    public Inscription(Etudiant e,Module m,LocalDate d){etudiant=e;module=m;dateInscription=d;}
    public Long getId(){return id;}
    public Etudiant getEtudiant(){return etudiant;} public void setEtudiant(Etudiant v){etudiant=v;}
    public Module getModule(){return module;} public void setModule(Module v){module=v;}
    public LocalDate getDateInscription(){return dateInscription;} public void setDateInscription(LocalDate v){dateInscription=v;}
}
