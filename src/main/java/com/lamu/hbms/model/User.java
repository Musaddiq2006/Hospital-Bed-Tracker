package com.lamu.hbms.model;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Setter;
import lombok.Getter;

@Entity 
@Table (name="staff_users")
@Getter
@Setter 
public class User implements UserDetails{
@Id 
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;  
@Column(nullable = false,unique = true)
private String loginId;
@Column(nullable = false)
private String password;
@Column(nullable = false)
private String fullName;
@Enumerated(EnumType.STRING)
private Role role;
@Column()
private String specialization;
@Column()
private String consultingHours;
public User(){
}
  public User(String fullName, String loginId, String password) {
        this.fullName = fullName;
        this.loginId = loginId;
        this.password = password;
    }
    @Override
	public Collection<GrantedAuthority> getAuthorities() {
		return List.of();
	}
	@Override
	public boolean isEnabled() {
		return true;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}
    @Override public String getUsername() { 
        return this.loginId;
    }
   

}


