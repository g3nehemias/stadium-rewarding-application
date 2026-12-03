package com.stadium.stadiumRewarding;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "reward")
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reward_id")
    private Long rewardId;

    @OneToOne(optional = false)
    @JoinColumn(name = "preference_id", nullable = false, unique = true)
    private Preference preference;

    @OneToOne(optional = false)
    @JoinColumn(name = "seat_id", nullable = false, unique = true)
    private ReservedSeat seat;

    public Long getRewardId() {
        return rewardId;
    }

    public void setRewardId(Long rewardId) {
        this.rewardId = rewardId;
    }

    public Preference getPreference() {
        return preference;
    }

    public void setPreference(Preference preference) {
        this.preference = preference;
    }

    public ReservedSeat getSeat() {
        return seat;
    }

    public void setSeat(ReservedSeat seat) {
        this.seat = seat;
    }
}