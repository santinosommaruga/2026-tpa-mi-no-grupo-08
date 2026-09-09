package ar.edu.utn.frba.ddsi.donaciones.services.validator;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.humano.DonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico.DonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class DonanteRequestValidator {
    public void validateCreateRequest(DonanteHumanoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateHumanoFields(request.nombre(), request.numeroDocumento(), request.telefono(), request.mail(), request.whatsapp());
    }
    public void validateCreateRequest(DonanteJuridicoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateJuridicoFields(request.nombre(), request.cuil(), request.telefono(), request.mail(), request.whatsapp());
    }
    public void validateUpdateRequest(DonanteHumanoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateHumanoFields(request.nombre(), request.numeroDocumento(), request.telefono(), request.mail(), request.whatsapp());
    }
    public void validateUpdateRequest(DonanteJuridicoRequest request) {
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
}
