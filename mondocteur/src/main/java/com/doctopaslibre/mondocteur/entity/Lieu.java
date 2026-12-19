package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "lieu")
public class Lieu {
    @Id
    @Column(name = "codelieu", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Column(name = "rue", length = 50)
    private String rue;

    @Size(max = 50)
    @Column(name = "ville", length = 50)
    private String ville;

    @Size(max = 50)
    @Column(name = "pays", length = 50)
    private String pays;

    @Size(max = 50)
    @Column(name = "latitude", length = 50)
    private String latitude;

    @Size(max = 50)
    @Column(name = "longitude", length = 50)
    private String longitude;

    @Size(max = 50)
    @Column(name = "distancedepacement_", length = 50)
    private String distancedepacement;

    /** Distance en km (Haversine) entre ce lieu et un point GPS (diagramme UML). */
    public double distanceVers(double latitude, double longitude) {
        if (this.latitude == null || this.longitude == null) {
            throw new IllegalStateException("Lieu sans coordonnées GPS");
        }
        return new com.doctopaslibre.mondocteur.model.planification.Coordonnees(
                Double.parseDouble(this.latitude), Double.parseDouble(this.longitude))
                .distanceKm(new com.doctopaslibre.mondocteur.model.planification.Coordonnees(latitude, longitude));
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRue() {
        return rue;
    }

    public void setRue(String rue) {
        this.rue = rue;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getDistancedepacement() {
        return distancedepacement;
    }

    public void setDistancedepacement(String distancedepacement) {
        this.distancedepacement = distancedepacement;
    }

}