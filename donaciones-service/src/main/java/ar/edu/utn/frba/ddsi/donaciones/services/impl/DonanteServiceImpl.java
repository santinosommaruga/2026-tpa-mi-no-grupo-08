package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.ColeccionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.tipo.DonantesSegunTipoJuridicoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.tipo.DonantesSegunTipoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentantesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.TipoRepresentado;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionSegmentadaService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.RepresentanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.ContactoHandler;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import ar.edu.utn.frba.ddsi.donaciones.utils.ImportadorDonantesUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class DonanteServiceImpl implements DonanteService {

    private final ContactoHandler contactoHandler;
    private final ImportadorDonantesUtil importadorDonantesUtil;

    private final RepresentanteService representanteService;
    private final DonacionService donacionService;
    private final DonacionSegmentadaService donacionSegmentadaService;

    private final DonanteRepository donanteRepository;

    private void validateRequest(ImportacionDonantesRequest request) {
        if (request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if (request.path() == null || request.path().isEmpty()) throw new BusinessException("El path del archivo no debe ser nulo");
    }

    private void validateRequest(DonanteRequest request) {
        if (request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if (request.tipoDonante() == null || request.tipoDonante().isEmpty()) throw new BusinessException("El tipo de donante no debe ser nulo");
        if (request.nombreORazonSocial() == null || request.nombreORazonSocial().isEmpty()) throw new BusinessException("El donante debe tener un nombre o razon social");
        if (request.numeroDocumentoOCuil() == null) throw new BusinessException("El donante debe tener un DNI o CUIL");
        if (request.direccion() == null || request.direccion().isEmpty()) throw new BusinessException("El donante debe tener una dirección");
        if ((request.telefono() == null || request.telefono().isEmpty()) &&
                (request.mail() == null || request.mail().isEmpty()) &&
                (request.whatsapp() == null || request.whatsapp().isEmpty()) &&
                (request.representantes() == null || request.representantes().isEmpty())) throw new BusinessException("El Donante debe proveer al menos un medio de contacto");
    }

    private TipoDonante getTipoDonante(String tipoDonante) {
        return EnumHandler.getEnumValueOrThrow(TipoDonante.class, tipoDonante);
    }

    private TipoJuridico getTipoJuridico(String tipoJuridico) {
        if (tipoJuridico == null || tipoJuridico.isBlank()) return null;
        return EnumHandler.getEnumValueOrThrow(TipoJuridico.class, tipoJuridico);
    }

    @Override
    @Transactional
    public DonanteResponse create(DonanteRequest request) {
        this.validateRequest(request);

        TipoDonante tipoDonante = this.getTipoDonante(request.tipoDonante());
        LocalDate fechaRegistro = LocalDate.now();

        // Corrección de orden de parámetros en contactoHandler.getContactosOrThrow
        Donante donante = new Donante(
                null,
                request.nombreORazonSocial(),
                request.numeroDocumentoOCuil(),
                tipoDonante,
                fechaRegistro,
                request.fechaDeNacimiento(),
                request.genero(),
                request.direccion(),
                tipoDonante == TipoDonante.JURIDICO ? this.getTipoJuridico(request.tipoJuridico()) : null,
                request.rubro(),
                contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp()),
                new ArrayList<>()
        );

        donante = donanteRepository.save(donante);
        List<Representante> representantes = new ArrayList<>();

        if (tipoDonante == TipoDonante.JURIDICO && request.representantes() != null && !request.representantes().isEmpty()) {
            List<RepresentanteResponse> representantesResponse = representanteService.createOrUpdate(
                    donante.getId(),
                    TipoRepresentado.DONANTE_JURIDICO.name(),
                    request.representantes()
            );
            representantes = representantesResponse
                    .stream()
                    .map(representanteResponse -> representanteService.getRepresentante(representanteResponse.idRepresentante()))
                    .toList();
        }

        donante.setRepresentantes(representantes);
        donante = donanteRepository.save(donante);

        return toResponse(donante);
    }

    @Override
    @Transactional
    public DonanteResponse update(Long idDonante, DonanteRequest request) {
        this.validateRequest(request);
        Donante donante = this.getDonante(idDonante);
        TipoDonante tipoDonante = this.getTipoDonante(request.tipoDonante());

        donante.setNombreORazonSocial(request.nombreORazonSocial());
        donante.setDocumentoOCuil(request.numeroDocumentoOCuil());

        if (tipoDonante == TipoDonante.JURIDICO) {
            donante.setTipoJuridico(this.getTipoJuridico(request.tipoJuridico()));
            donante.setRubro(request.rubro());
            if (request.representantes() != null) {
                representanteService.deleteByRepresentado(donante.getId(), TipoRepresentado.DONANTE_JURIDICO.name(), request.representantes());
                List<RepresentanteResponse> representantesResponse = representanteService.createOrUpdate(donante.getId(), TipoRepresentado.DONANTE_JURIDICO.name(), request.representantes());
                List<Representante> representantes = representantesResponse
                        .stream()
                        .map(representanteResponse -> representanteService.getRepresentante(representanteResponse.idRepresentante()))
                        .toList();
                donante.setRepresentantes(representantes);
            } else {
                representanteService.deleteByRepresentado(donante.getId(), TipoRepresentado.DONANTE_JURIDICO.name());
            }
        } else {
            donante.setGenero(request.genero());
            donante.setTipoJuridico(null);
            donante.setRubro(null);
        }

        donante.setDireccion(request.direccion());
        donante.setContactos(contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp()));

        donante = donanteRepository.save(donante);
        return toResponse(donante);
    }

    @Override
    public ImportacionDonantesResponse importarDonantes(ImportacionDonantesRequest request) {
        this.validateRequest(request);
        Long cantidadMaximaRegistros = 1000L;
        Long cantidadTotalRegistros = importadorDonantesUtil.obtenerCantidadDonantes(request.path());
        List<Donante> donantes = new ArrayList<>();
        for (long cantidadDonantesCargados = 0L; cantidadDonantesCargados < cantidadTotalRegistros; cantidadDonantesCargados += cantidadMaximaRegistros) {
            donantes = importadorDonantesUtil.importarDonantes(
                    cantidadDonantesCargados,
                    cantidadMaximaRegistros,
                    request.path()
            );
            donanteRepository.saveAll(donantes);
        }
        return toResponse(request.path(), cantidadTotalRegistros);
    }

    @Override
    public ImportacionDonantesResponse toResponse(String pathArchivo, Long cantidadImportada) {
        return new ImportacionDonantesResponse(pathArchivo, cantidadImportada);
    }

    @Override
    public ColeccionDonantesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        List<DonanteResponse> donantes = donanteRepository.findAll(fechaInicio, fechaFin)
                .stream()
                .map(this::toResponse)
                .toList();
        return new ColeccionDonantesResponse(fechaInicio, fechaFin, donantes);
    }

    @Override
    public DonanteResponse findByID(Long idDonante) {
        Donante donante = this.getDonante(idDonante);
        return toResponse(donante);
    }

    @Override
    public DonanteResponse findOrCreate(DonanteRequest donanteRequest) {
        if (donanteRequest == null) return null;
        if (donanteRequest.idDonante() == null) {
            return create(donanteRequest);
        }
        Donante donante = donanteRepository.findByID(donanteRequest.idDonante());
        return donante != null ? toResponse(donante) : create(donanteRequest);
    }

    @Override
    public DonantesSegunTipoResponse findByTipo(String tipo) {
        TipoDonante tipoDonante = this.getTipoDonante(tipo);
        List<DonanteResponse> donantes = donanteRepository.findByTipo(tipoDonante)
                .stream()
                .map(this::toResponse)
                .toList();
        return new DonantesSegunTipoResponse(tipoDonante.name(), donantes);
    }

    @Override
    public DonantesSegunTipoJuridicoResponse findByTipoJuridico(String tipo) {
        TipoJuridico tipoJuridico = this.getTipoJuridico(tipo);
        List<DonanteResponse> donantes = donanteRepository.findByTipoJuridico(tipoJuridico)
                .stream()
                .map(this::toResponse)
                .toList();
        return new DonantesSegunTipoJuridicoResponse(tipoJuridico.name(), donantes);
    }

    @Override
    public DonacionesSegunDonanteResponse findDonaciones(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        return donacionService.findByDonante(idDonante, fechaInicio, fechaFin);
    }

    @Override
    public DonacionesSegmentadasSegunDonanteResponse findDonacionesSegmentadas(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        return donacionSegmentadaService.findByDonante(idDonante, fechaInicio, fechaFin);
    }

    @Override
    public RepresentantesSegunDonanteResponse findRepresentantes(Long idDonante) {
        return representanteService.findByDonante(idDonante);
    }

    @Override
    public Donante getDonante(Long idDonante) {
        Donante donante = donanteRepository.findByID(idDonante);
        if (donante == null) throw new ResourceNotFoundException("El Donante con id " + idDonante + " no se encuentra en el repositorio");
        return donante;
    }

    @Override
    public Donante getDonante(DonanteRequest donanteRequest) {
        DonanteResponse donanteResponse = this.findOrCreate(donanteRequest);
        return donanteRepository.findByID(donanteResponse.idDonante());
    }

    @Override
    public DonanteResponse toResponse(Donante donante) {
        if (donante == null) return null;

        String tipoDonanteStr = donante.getTipoDonante() != null ? donante.getTipoDonante().name() : null;
        String tipoJuridicoStr = (donante.getTipoDonante() == TipoDonante.JURIDICO && donante.getTipoJuridico() != null)
                ? donante.getTipoJuridico().name()
                : null;

        List<RepresentanteResponse> representantesResp = (donante.getRepresentantes() != null && !donante.getRepresentantes().isEmpty())
                ? representanteService.toResponse(donante.getRepresentantes())
                : new ArrayList<>();

        return new DonanteResponse(
                donante.getId(),
                tipoDonanteStr,
                donante.getNombreORazonSocial(),
                donante.getDocumentoOCuil(),
                tipoJuridicoStr,
                donante.getRubro(),
                donante.getFechaRegistro(),
                donante.getFechaNacimiento(),
                donante.getGenero(),
                donante.getDireccion(),
                contactoHandler.getContactoPreferido(donante.getContactos()),
                contactoHandler.getContacto(donante.getContactos(), TipoContactoEnum.TELEFONO),
                contactoHandler.getContacto(donante.getContactos(), TipoContactoEnum.MAIL),
                contactoHandler.getContacto(donante.getContactos(), TipoContactoEnum.WHATSAPP),
                representantesResp
        );
    }

    @Override
    public void delete(Long idDonante) {
        Donante donante = this.getDonante(idDonante);
        if (donante.getTipoDonante() == TipoDonante.JURIDICO) {
            representanteService.deleteByRepresentado(idDonante, TipoRepresentado.DONANTE_JURIDICO.name());
        }
        donacionService.deleteByDonante(idDonante);
        donanteRepository.delete(idDonante);
    }
}
