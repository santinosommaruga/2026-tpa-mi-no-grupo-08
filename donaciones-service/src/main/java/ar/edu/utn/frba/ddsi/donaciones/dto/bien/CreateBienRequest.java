package ar.edu.utn.frba.ddsi.donaciones.dto.bien;

import java.time.LocalDate;
// Esto lo modele asi porque actualmente hay tres tipos de categorias de bien
// Idealmente lo pense como que esto seria una tabla Tipo Bien con una columna para el nombre,
// una columna para el estado de uso y otra para la fecha de vencimiento.
// No se si esta bien, pero la idea seria joinear solo con esa tabla
// O tener en su defecto una unica tabla Bien y bue, q las categorias esten ahi.
// Son 3 columnas (nombre del tipo bien, estado de uso y fecha de vencimiento)
// si no tiene ninguna -> es normal
public record CreateBienRequest (
    Long id,
    String descripcion,
    String path_foto,
    String subcategoria,
    String tipoBien,
    LocalDate fechaVencimiento,
    Boolean usado
) {}
