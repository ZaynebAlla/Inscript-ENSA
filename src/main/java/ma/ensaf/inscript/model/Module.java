package ma.ensaf.inscript.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="module")
public class Module {
    @Id @Column(length=4) private String code;
    @Column(nullable=false) private String intitule;
    @Column(nullable=false) private String filiere;
    @Column(nullable=false) private int semestre;
    @Column(nullable=false) private int places;
    @Version @Column(nullable=false) private int version;
    @OneToMany(mappedBy="module") private List<Inscription> inscriptions = new ArrayList<>();

    public Module() {}
    public Module(String code,String intitule,String filiere,int semestre,int places) {
        this.code=code; this.intitule=intitule; this.filiere=filiere;
        this.semestre=semestre; this.places=places;
    }
    public boolean isComplet() { return places<=0; }
    public String getCode(){return code;} public void setCode(String v){code=v;}
    public String getIntitule(){return intitule;} public void setIntitule(String v){intitule=v;}
    public String getFiliere(){return filiere;} public void setFiliere(String v){filiere=v;}
    public int getSemestre(){return semestre;} public void setSemestre(int v){semestre=v;}
    public int getPlaces(){return places;} public void setPlaces(int v){places=v;}
    public int getVersion(){return version;} public void setVersion(int v){version=v;}
    public List<Inscription> getInscriptions(){return inscriptions;}
}
