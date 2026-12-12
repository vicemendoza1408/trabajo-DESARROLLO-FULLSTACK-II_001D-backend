package cl.fuma.tienda.repository;

import cl.fuma.tienda.model.MensajeContacto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// Acceso a la tabla MENSAJE_CONTACTO.
public interface MensajeContactoRepository extends JpaRepository<MensajeContacto, Long> {

    // Del más nuevo al más antiguo (desempate por id, igual que las boletas).
    List<MensajeContacto> findAllByOrderByFechaDescIdDesc();

    long countByLeidoFalse();
}
