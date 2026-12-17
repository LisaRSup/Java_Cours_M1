package com.supdevinci.rebelalliancemissionplanner.model;

import java.util.List;
import java.util.UUID;

// Class d'une mission
public class Mission {

    private UUID id;
    private String nom;
    private Planete planeteCible;
    private Vaisseau vaisseau;
    private List<Personnage> equipage;
    private StatutEnum statutEnum;

    public Mission(UUID id, String nom, Planete planeteCible, Vaisseau vaisseau, List<Personnage> equipage, StatutEnum statutEnum) {
        this.id = id;
        this.nom = nom;
        this.planeteCible = planeteCible;
        this.vaisseau = vaisseau;
        this.equipage = List.copyOf(equipage);
        this.statutEnum = statutEnum;

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la mission est obligatoire");
        }
        equipage = List.copyOf(equipage);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Mission n°" + id + " - " + nom + " : \n\n-" + planeteCible + "\n-" + vaisseau + "\n\nDétail de l'équipage : \n");
        for (Personnage membre: equipage){
            sb.append("- ").append(membre);
        }
        return sb.toString();
    }

    public UUID getId(){
        return id;
    }

    public void setId(UUID id){
        this.id = id;
    }

    public String getNom(){
        return nom;
    }

    public void setNom(){
        this.nom = nom;
    }

    public Planete getPlaneteCible(){
        return this.planeteCible;
    }

    public void setPlaneteCible(Planete planeteCible) {
        this.planeteCible = planeteCible;
    }

    public Vaisseau getVaisseau(){
        return vaisseau;
    }

    public void setVaisseau(Vaisseau vaisseau) {
        this.vaisseau = vaisseau;
    }

    public List<Personnage> getEquipage() {
        return equipage;
    }

    public void setEquipage(List<Personnage> equipage){
        this.equipage = equipage;
    }

    public StatutEnum getStatutEnum() {
        return statutEnum;
    }

    public void setStatutEnum(StatutEnum statutEnum) {
        this.statutEnum = statutEnum;
    }


}