package com.capgemini.test.code.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(nullable = false, length = 6)
  private String name;
  @Column(nullable = false, unique = true, length = 150)
  private String email;
  @Column(nullable = false, length = 15)
  private String dni;
  @Column(nullable = false, length = 20)
  private String phone;
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private UserRole role;
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "room_id", nullable = false)
  private Room room;

  protected User() {}

  public User(String name, String email, String dni, String phone, UserRole role, Room room) {
    this.name = name;
    this.email = email;
    this.dni = dni;
    this.phone = phone;
    this.role = role;
    this.room = room;
  }

  public Long getId() { return id; }
  public String getName() { return name; }
  public String getEmail() { return email; }
  public String getDni() { return dni; }
  public String getPhone() { return phone; }
  public UserRole getRole() { return role; }
  public Long getRoomId() { return room.getId(); }
}
