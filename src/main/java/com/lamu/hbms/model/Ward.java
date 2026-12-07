package com.lamu.hbms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table(name="wards")
@Getter 
@Setter 
@NoArgsConstructor
public class Ward {    
@Id 
@GeneratedValue(strategy=GenerationType.IDENTITY)
private Long id;
@Column(nullable = false,unique = true)
private String name;
@Column(nullable = false)
private int totalBeds;
@Column(nullable = false)
private int vacantBeds;
@Version 
private Long version;
public Ward(String name, int totalBeds) {
    this.name = name;
    this.totalBeds = totalBeds;
    this.vacantBeds = totalBeds;
}
}
