package ar.edu.utn.frba.ddsi.donaciones.services.validator;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
@Component
public class DonanteRequestValidator {
    public void validateCreateRequest(CreateDonanteHumanoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateHumanoFields(request.nombre(), request.numeroDocumento(), request.telefono(), request.mail(), request.whatsapp());
    }
    public void validateCreateRequest(CreateDonanteJuridicoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateJuridicoFields(request.nombre(), request.cuil(), request.tipoJuridico(), request.rubro(), request.telefono(), request.mail(), request.whatsapp(), request.idsRepresentantes());
    }
    public void validateUpdateRequest(UpdateDonanteHumanoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateHumanoFields(request.nombre(), request.numeroDocumento(), request.telefono(), request.mail(), request.whatsapp());
    }
    public void validateUpdateRequest(UpdateDonanteJuridicoRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        validateJuridicoFields(request.nombre(), request.cuil(), request.tipoJuridico(), request.rubro(), request.telefono(), request.mail(), request.whatsapp(), request.idsRepresentantes());
    }
    private void validateHumanoFields(String nombre, Long numeroDocumento, String telefono, String mail, String whatsapp) {
        validateCommonFields(nombre, telefono, mail, whatsapp);
        if(numeroDocumento == null) throw new BusinessException("El Documento del Donante no debe ser nulo");
    }
    private void validateJuridicoFields(String nombre, Long cuil, String tipoJuridico, String rubro, String telefono, String mail, String whatsapp, List<Long> idsRepresentantes) {
        validateCommonFields(nombre, telefono, mail, whatsapp);
        if(cuil == null) throw new BusinessException("El CUIL del Donante no debe ser nulo");
        if(tipoJuridico == null) throw new BusinessException("El Tipo Juridico del Donante no debe ser nulo");
        if(rubro == null) throw new BusinessException("El Rubro del Donante no debe ser nulo");
        if(idsRepresentantes == null) throw new BusinessException("Los Representantes del Donante Juridico no deben ser nulos");
    }
    private void validateCommonFields(String nombre, String telefono, String mail, String whatsapp) {
        if(nombre == null) throw new BusinessException("El nombre del Donante no debe ser nulo");
        if(telefono == null && mail == null && whatsapp == null) throw new BusinessException("El Donante debe proveer al menos un medio de contacto");
    }
}
