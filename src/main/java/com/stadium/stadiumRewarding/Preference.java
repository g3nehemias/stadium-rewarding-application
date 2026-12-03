package com.stadium.stadiumRewarding;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "preferences")
public class Preference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "preference_id")
    private Long preferenceId;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "phone", nullable = false, length = 52)
    private String phone;

    @Column(name = "occupation", nullable = false, length = 3)
    private String firstOccupation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "stand_id", nullable = false)
    private Stand stand;

    @Column(name = "reservation_time", nullable = false)
    private LocalDateTime reservationTime;

    public Long getPreferenceId() {
        return preferenceId;
    }

    public void setPreferenceId(Long preferenceId) {
        this.preferenceId = preferenceId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getFirstOccupation() {
        return firstOccupation;
    }

    public void setFirstOccupation(String firstOccupation) {
        this.firstOccupation = firstOccupation;
    }

    public Stand getStand() {
        return stand;
    }

    public void setStand(Stand stand) {
        this.stand = stand;
    }

    public String getPreferredStand() {
        return stand != null ? stand.getStandName() : null;
    }

    public void setPreferredStand(String preferredStand) {
        if (preferredStand == null) {
            this.stand = null;
            return;
        }

        Stand selectedStand = new Stand();
        selectedStand.setStandName(preferredStand);
        this.stand = selectedStand;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }
}