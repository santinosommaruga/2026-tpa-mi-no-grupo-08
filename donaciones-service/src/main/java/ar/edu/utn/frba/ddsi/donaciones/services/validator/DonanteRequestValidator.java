package ar.edu.utn.frba.ddsi.donaciones.services.validator;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.UpdateRepresentantesToDonanteEntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class DonanteRequestValidator {
    public void validateCreateRequest(CreateDonanteHumanoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateHumanoFields(request.nombre(), request.numeroDocumento(), request.telefono(), request.mail(), request.whatsapp());
    }
    public void validateCreateRequest(CreateDonanteJuridicoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateJuridicoFields(request.nombre(), request.cuil(), request.telefono(), request.mail(), request.whatsapp());
    }
    public void validateUpdateRequest(UpdateDonanteHumanoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateHumanoFields(request.nombre(), request.numeroDocumento(), request.telefono(), request.mail(), request.whatsapp());
    }
    public void validateUpdateRequest(UpdateDonanteJuridicoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateJuridicoFields(request.nombre(), request.cuil(), request.telefono(), request.mail(), request.whatsapp());
    }
    private void validateHumanoFields(String nombre, String numeroDocumento, String telefono, String mail, String whatsapp) {
        validateCommonFields(nombre, telefono, mail, whatsapp);
        if(numeroDocumento == null) throw new BusinessException("El Documento del Donante no debe ser nulo");
    }
    private void validateJuridicoFields(String nombre, String cuil, String telefono, String mail, String whatsapp) {
        validateCommonFields(nombre, telefono, mail, whatsapp);
        if(cuil == null) throw new BusinessException("El CUIL del Donante no debe ser nulo");
    }
    private void validateCommonFields(String nombre, String telefono, String mail, String whatsapp) {
        if(nombre == null) throw new BusinessException("El nombre del Donante no debe ser nulo");
        if(telefono == null && mail == null && whatsapp == null) throw new BusinessException("El Donante debe proveer al menos un medio de contacto");
    }
    public void validateImportRequest(ImportacionDonantesRequest request) {
        if(request == null) throw new BusinessException("El body de la Importacion de Donantes no debe ser nulo");
        if(request.path() == null || request.path().isEmpty()) throw new BusinessException("El path del archivo a importar no debe ser nulo");
        Path pathArchivo = Paths.get(request.path());
        if(!Files.exists(pathArchivo)) throw new ConflictException("El archivo del path " + request.path() + " no existe.");
    }

    public void validateUpdateRepresentanteToRequest(UpdateRepresentantesToDonanteEntidadRequest request) {
        if(request == null) throw new BusinessException("El body de Representantes para agregar no debe ser nulo");
    }
}
