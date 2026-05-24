package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.create.CreateDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@AllArgsConstructor
public class DonanteServiceImpl implements DonanteService {
    private final DonanteRepository donanteRepository;

    @Override
    public Donante createDonante(CreateDonanteRequest request) {
        return null;
    }

    @Override
    public void validateCreateRequest(CreateDonanteRequest request) {
        if(request == null) throw new BusinessException("El body del Donante no debe ser nulo");
        switch(request) {
            case CreateDonanteHumanoRequest humano:
                validateCommonFields(humano.nombre(), humano.telefono(), humano.mail(), humano.whatsapp());
                if(humano.numeroDocumento() == null) throw new BusinessException("El Documento del Donante no debe ser nulo");
                if(humano.genero() == null) throw new BusinessException("El Genero del Donante no debe ser nulo");
                if(humano.direccion() == null) throw new BusinessException("La Direccion del Donante no debe ser nula");
                if(humano.fechaDeNacimiento() == null) throw new BusinessException("La Fecha de Nacimiento del Donante no debe ser nula");
                if(humano.fechaDeNacimiento().getYear() - LocalDate.now().getYear() < 18) throw new BusinessException("El Donante debe ser mayor de edad");
                break;
            case CreateDonanteJuridicoRequest juridico:
                validateCommonFields(juridico.nombre(), juridico.telefono(), juridico.mail(), juridico.whatsapp());
                if(juridico.cuil() == null) throw new BusinessException("El CUIL del Donante no debe ser nulo");
                if(juridico.tipoJuridico() == null) throw new BusinessException("El Tipo Juridico del Donante no debe ser nulo");
                if(juridico.rubro() == null) throw new BusinessException("El Rubro del Donante no debe ser nulo");
                break;
            default:
                throw new ConflictException("La Request del Donante no tiene el formato esperado de Humano o Juridico");
        }
    }
    private void validateCommonFields(String nombre, String telefono, String mail, String whatsapp) {
        if(nombre == null) throw new BusinessException("El nombre del Donante no debe ser nulo");
        if(telefono == null && mail == null && whatsapp == null) throw new BusinessException("El Donante debe proveer al menos un medio de contacto");
    }
}
