package com.huertohogar.backend.security;

import com.huertohogar.backend.usuarios.Usuario;
import jakarta.persistence.*;
import java.time.Instant;

//Esta es la tabla en la base de datos que guardará la relación entre el usuario, 
// la huella del token y la fecha en que expira.

@Entity
@Table(name = "refresh_token")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Guardamos el HASH (SHA-256), nunca el token en claro.
    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(nullable = false)
    private Instant expiraEn;

    @Column(nullable = false)
    private boolean revocado = false;

    public RefreshToken() {}

    public RefreshToken(Usuario usuario, String tokenHash, Instant expiraEn) {
        this.usuario = usuario;
        this.tokenHash = tokenHash;
        this.expiraEn = expiraEn;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getTokenHash() { return tokenHash; }
    public Instant getExpiraEn() { return expiraEn; }
    public boolean isRevocado() { return revocado; }
    public void revocar() { this.revocado = true; }
}