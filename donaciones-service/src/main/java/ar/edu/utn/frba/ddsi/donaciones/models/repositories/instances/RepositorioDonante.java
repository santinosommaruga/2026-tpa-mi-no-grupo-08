package ar.edu.utn.frba.ddsi.donaciones.models.repositories.instances;

// import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.types.IRepositorio;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

//@NoArgsConstructor
//@Component
//@Setter
//public class RepositorioDonante {
//    private IRepositorio<Donante> repositorio;
//    public RepositorioDonante(IRepositorio<Donante> repositorio) {
//        this.repositorio = repositorio;
//    }
//    public void almacenar(Donante ... donantes) {
//        for(int index = 0; index < donantes.length; index ++) {
//            Donante donanteActual = donantes[index];
//            Donante donanteAlmacenado = this.repositorio.buscar(donante ->
//                donante.getIdentificador() == donanteActual.getIdentificador()
//            );
//            if(donanteAlmacenado != null) {
//                this.actualizarDatos(donanteAlmacenado, donanteActual);
//            } else {
//                this.repositorio.almacenar(donanteActual);
//            }
//        }
//    }
//    public Donante buscar(Predicate<Donante> condicion) {
//        return this.repositorio.buscar(condicion);
//    }
//    public Donante buscar(Long id) {
//        return this.repositorio.buscar(id);
//    }
//    public void remover(Long id) {
//        this.repositorio.remover(id);
//    }
//    public void remover(Predicate<Donante> condicion) {
//        this.repositorio.remover(condicion);
//    }
//    public Map<Long, Donante> obtenerElementos() {
//        return this.repositorio.obtenerElementos();
//    }
//    private void actualizarDatos(Donante donanteAlmacenado, Donante donanteActual) {
//        this.actualizarNombre(donanteAlmacenado, donanteActual);
//        this.actualizarContactos(donanteAlmacenado, donanteActual);
//    }
//    private void actualizarNombre(Donante donanteAlmacenado, Donante donanteActual) {
//        if(donanteActual.getNombre() != null) donanteAlmacenado.setNombre(donanteActual.getNombre());
//    }
//    private void actualizarContactos(Donante donanteAlmacenado, Donante donanteActual) {
//        if(donanteActual.getContactos().size() != 0) {
//            donanteActual.getContactos().stream().filter(contactoActual ->
//                    donanteAlmacenado.getContactos().stream().noneMatch(contactoAlmacenado -> Objects.equals(contactoAlmacenado.getContacto(), contactoActual.getContacto()))
//            ).forEach(contactoNuevo -> donanteAlmacenado.getContactos().add(contactoNuevo));
//        }
//    }
//}
