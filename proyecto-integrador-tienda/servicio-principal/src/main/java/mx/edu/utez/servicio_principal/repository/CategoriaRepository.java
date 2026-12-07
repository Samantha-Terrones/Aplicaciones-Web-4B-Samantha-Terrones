package mx.edu.utez.servicio_principal.repository;

import mx.edu.utez.servicio_principal.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
