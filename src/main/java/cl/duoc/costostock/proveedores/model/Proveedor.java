package cl.duoc.costostock.proveedores.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Proveedor registrado. El RUT es la clave primaria y se guarda
 * normalizado (sin puntos ni guion, K en mayuscula), por ejemplo
 * "12345678K", para que "12.345.678-k" y "12345678K" sean el mismo.
 */
@Entity
@Table(name = "proveedores")
public class Proveedor {

    @Id
    @Column(length = 9)
    private String rut;

    /** Hash BCrypt. Nunca la contrasena en texto plano. */
    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 120)
    private String razonSocial;

    @Column(nullable = false, length = 80)
    private String giro;

    @Column(nullable = false, length = 60)
    private String comuna;

    @Column(nullable = false, length = 12)
    private String telefono;

    protected Proveedor() { }

    public Proveedor(String rut, String passwordHash, String razonSocial,
                     String giro, String comuna, String telefono) {
        this.rut = rut;
        this.passwordHash = passwordHash;
        this.razonSocial = razonSocial;
        this.giro = giro;
        this.comuna = comuna;
        this.telefono = telefono;
    }

    public String getRut() { return rut; }
    public String getPasswordHash() { return passwordHash; }
    public String getRazonSocial() { return razonSocial; }
    public String getGiro() { return giro; }
    public String getComuna() { return comuna; }
    public String getTelefono() { return telefono; }

    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }
    public void setGiro(String giro) { this.giro = giro; }
    public void setComuna(String comuna) { this.comuna = comuna; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}
