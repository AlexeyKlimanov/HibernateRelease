package AlexeyKlimanov.com.github.HibernateRelease.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    private String email;
    private Integer age;
    private LocalDateTime createdAt;

    public User(){}

    public static class Builder{
        private Long id;
        private String name;
        private String email;
        private Integer age;
        private LocalDateTime createdAt;

        public Builder name(String name){
            this.name = name;
            return this;
        }

        public Builder email(String email){
            this.email = email;
            return this;
        }

        public Builder age(Integer age){
            this.age = age;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt){
            this.createdAt = createdAt;
            return this;
        }
        
        public User build(){
            User user = new User();
            user.id = this.id;
            user.name = this.name;
            user.email = this.email;
            user.age = this.age;
            user.createdAt = (this.createdAt != null) ? this.createdAt : LocalDateTime.now();
            return user;
        }
    }

    public static Builder builder(){
        return new Builder();
    }

    public Long getId(){ return id; }

    public String getName(){ return name; }

    public void setName(String name){ this.name = name; }

    public String getEmail(){ return email; }

    public void setEmail(String email){ this.email = email; }

    public Integer getAge(){ return age; }

    public void setAge(Integer age){ this.age = age; }

    public LocalDateTime getCreatedAt(){ return createdAt; }

    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }

}
