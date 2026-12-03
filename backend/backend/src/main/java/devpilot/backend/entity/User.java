package devpilot.backend.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "github_id",unique = true,nullable = false)
    private Long githubId;
    @Column(name = "github_username",unique = false,length = 100)

    private String githubUsername;
    @Column(name = "display_name",unique = false,length = 200)
    private String displayName;
    @Column(name = "avtar_uri",length = 500)
    private String avtarUrl;
    @Column(name = "access_token",unique = false,columnDefinition = "TEXT")

    private String accessToken;
    @Column(name = "token_scope",length = 500)
    private String tokenScopes;
    @Column(name = "created_at",unique = false,nullable = false)
    private Instant createdAt;
    @PrePersist
    void onCreate(){
        if(createdAt == null){
            createdAt = Instant.now();
        }
    }

}
