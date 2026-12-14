package com.ignishers.pojo;


import com.ignishers.enums.AccountStatus;
import com.ignishers.enums.Role;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;            // form: name="firstName"

    @Column(nullable = false)
    private String lastName;             // form: name="lastName"

    @Column(nullable = false, unique = true)
    private String email;                // form: name="email"

    @Column(nullable = false)
    private String password;             // form: name="password"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
    
    private String imgPath="defaultImage.png";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus accountStatus;

    @PrePersist
    protected void onCreate() {
        if (this.accountStatus == null) {
            this.accountStatus = AccountStatus.PENDING;
        }
        if (this.imgPath == null || this.imgPath.isBlank()) {
            this.imgPath = "defaultImage.png";
        }
    }

    // constructors
    public User() { super(); }

    

    public User(Long id, String firstName, String lastName, String email, String password, Role role, String imgPath,
			AccountStatus accountStatus) {
		super();
		this.id = id;
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.password = password;
		this.role = role;
		this.imgPath = imgPath;
		this.accountStatus = accountStatus;
	}

	// getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }

	public String getImgPath() {
		return imgPath;
	}

	public void setImgPath(String imgPath) {
		this.imgPath = imgPath;
	}
    
}