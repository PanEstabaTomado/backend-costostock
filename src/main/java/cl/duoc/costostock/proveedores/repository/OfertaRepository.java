package cl.duoc.costostock.proveedores.repository;

import cl.duoc.costostock.proveedores.model.Oferta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {

    List<Oferta> findByProveedorRutOrderByIdDesc(String proveedorRut);

    Optional<Oferta> findByIdAndProveedorRut(Long id, String proveedorRut);

    /** Ofertas con tiempo y stock: lo que ve el comprador. */
    List<Oferta> findByFinVigenciaGreaterThanAndStockActualGreaterThan(long ahora, int stockMinimo);

    /** Detecta el mismo producto publicado dos veces por el mismo comercio. */
    boolean existsByProveedorRutAndTituloIgnoreCaseAndComercioIgnoreCaseAndFinVigenciaGreaterThanAndIdNot(
            String proveedorRut, String titulo, String comercio, long ahora, Long excluirId);
}
