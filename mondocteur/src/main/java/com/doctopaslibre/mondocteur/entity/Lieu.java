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
    @Size(max = 50)
    @Column(name = "codelieu", nullable = false, length = 50)
    private String codelieu;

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

    public String getCodelieu() {
        return codelieu;
    }

    public void setCodelieu(String codelieu) {
        this.codelieu = codelieu;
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