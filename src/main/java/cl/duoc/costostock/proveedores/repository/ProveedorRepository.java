package cl.duoc.costostock.proveedores.repository;

import cl.duoc.costostock.proveedores.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProveedorRepository extends JpaRepository<Proveedor, String> {
}
