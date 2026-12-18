package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.ColeccionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteBusquedaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.*;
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
import ar.edu.utn.frba.ddsi.donaciones.models.entities.notificaciones.TipoNotificacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.TipoRepresentado;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.spring.DonanteRepositorySpringData;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionSegmentadaService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.RepresentanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.ContactoHandler;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import ar.edu.utn.frba.ddsi.donaciones.utils.ImportacionTareaInternal;
import ar.edu.utn.frba.ddsi.donaciones.utils.ImportadorDonantesUtil;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ar.edu.utn.frba.ddsi.donaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.notificaciones.MedioNotificacion;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
@AllArgsConstructor
public class DonanteServiceImpl implements DonanteService {

    private static final int MAX_SEARCH_RESULTS = 20;

    private final ContactoHandler contactoHandler;
    private final ImportadorDonantesUtil importadorDonantesUtil;
    // Mapa thread-safe para seguir el porcentaje de completado de cada importación
    private final Map<String, ImportacionProgresoResponse> progresoMap = new ConcurrentHashMap<>();

    private final RepresentanteService representanteService;
    private final DonacionService donacionService;
    private final DonacionSegmentadaService donacionSegmentadaService;

    private final DonanteRepository donanteRepository;
    private final DonanteRepositorySpringData springDataRepository;

    private final Queue<ImportacionTareaInternal> colaTareas = new ConcurrentLinkedQueue<>();
    private final List<ImportacionTareaInternal> historialTareas = new CopyOnWriteArrayList<>();
    private final AtomicReference<ImportacionTareaInternal> tareaActivaRef = new AtomicReference<>(null);
    private final ExecutorService queueExecutor = Executors.newSingleThreadExecutor();
    // Flujo 1: usuario y mail con credenciales para cada donante nuevo de la carga masiva
    private final CredencialesDonanteService credencialesDonanteService;
    // A quien se le crea usuario también entra al programa de incentivos
    private final AltaIncentivosService altaIncentivosService;

    private final NotificacionPublisher notificacionPublisher;

    private void validateRequest(ImportacionDonantesRequest request) {
        if (request == null || request.path() == null || request.path().isBlank()) {
            throw new IllegalArgumentException("El path del archivo CSV es obligatorio");
        }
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

        // Registro público y alta del admin: a los dos se les crea usuario, así que entran al programa de incentivos
        altaIncentivosService.darDeAlta(donante);

        return toResponse(donante);
    }

    // Importación: solo los donantes a los que se les creó usuario (los que tienen mail) entran a incentivos
    private void crearUsuarioYDarDeAlta(Donante donante) {
        if (credencialesDonanteService.crearUsuarioYEnviarCredenciales(donante)) {
            altaIncentivosService.darDeAlta(donante);
        }
    }

    @Override
    public boolean crearCredencialesDonante(Long idDonante) {
        return credencialesDonanteService.crearUsuarioYEnviarCredenciales(getDonante(idDonante));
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
        // Se reemplaza el contenido de la misma lista: con orphanRemoval, cambiar la lista entera
        // hace que Hibernate falle ("collection ... was no longer referenced")
        donante.getContactos().clear();
        donante.getContactos().addAll(contactoHandler.getContactosOrThrow(request.tipoContactoPreferido(), request.mail(), request.telefono(), request.whatsapp()));

        donante = donanteRepository.save(donante);
        return toResponse(donante);
    }

    @Override
    public ImportacionDonantesResponse importarDonantes(ImportacionDonantesRequest request) {
        String pathValido = resolverPathArchivo(request);
        Long cantidadTotal = importadorDonantesUtil.obtenerCantidadDonantes(pathValido);

        String idTarea = UUID.randomUUID().toString();
        String nombreArchivo = (request.path() != null && !request.path().isBlank())
                ? request.path() : "donantes_import.csv";

        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy"));

        ImportacionTareaInternal tarea = new ImportacionTareaInternal(
                idTarea,
                nombreArchivo,
                pathValido,
                0L,
                cantidadTotal,
                0,
                "EN_COLA",
                fechaHora
        );

        colaTareas.offer(tarea);
        queueExecutor.submit(this::procesarColaSecuencial);

        return new ImportacionDonantesResponse(nombreArchivo, cantidadTotal);
    }

    private synchronized void procesarColaSecuencial() {
        if (tareaActivaRef.get() != null) {
            return;
        }

        ImportacionTareaInternal siguiente = colaTareas.poll();
        if (siguiente == null) {
            return;
        }

        tareaActivaRef.set(siguiente);
        siguiente.setEstado("EN_PROCESO");

        try {
            Long cantidadMaximaRegistros = 1000L;
            long totalRegistros = (siguiente.getTotalFilas() != null) ? siguiente.getTotalFilas() : 0L;
            long procesados = 0L;
            long cargados = 0L;

            // Bucle iterativo dinámico para procesar lotes hasta agotar las filas del archivo
            while (true) {
                List<Donante> donantes = importadorDonantesUtil.importarDonantes(
                        cargados,
                        cantidadMaximaRegistros,
                        siguiente.getDiskPath()
                );

                if (donantes == null || donantes.isEmpty()) {
                    break; // Fin del archivo CSV
                }

                for (Donante nuevo : donantes) {
                    if (nuevo.getDocumentoOCuil() != null) {
                        Optional<Donante> optExistente = springDataRepository.findByDocumentoOCuilWithContactos(nuevo.getDocumentoOCuil());
                        if (optExistente.isPresent()) {
                            Donante existente = optExistente.get();
                            existente.setNombreORazonSocial(nuevo.getNombreORazonSocial());
                            existente.setTipoDonante(nuevo.getTipoDonante());
                            existente.setTipoJuridico(nuevo.getTipoJuridico());
                            existente.setRubro(nuevo.getRubro());

                            if (nuevo.getContactos() != null && !nuevo.getContactos().isEmpty()) {
                                if (existente.getContactos() == null) {
                                    existente.setContactos(new ArrayList<>());
                                } else {
                                    existente.getContactos().clear();
                                }
                                existente.getContactos().addAll(nuevo.getContactos());
                            }
                            donanteRepository.save(existente);
                        } else {
                            crearUsuarioYDarDeAlta(donanteRepository.save(nuevo));
                        }
                    } else {
                        crearUsuarioYDarDeAlta(donanteRepository.save(nuevo));
                    }
                }

                procesados += donantes.size();
                cargados += cantidadMaximaRegistros;

                if (totalRegistros < procesados) {
                    totalRegistros = procesados;
                    siguiente.setTotalFilas(totalRegistros);
                }

                siguiente.setFilasProcesadas(procesados);
                int porcentaje = (totalRegistros > 0) ? (int) ((procesados * 100) / totalRegistros) : 100;
                if (porcentaje > 100) porcentaje = 100;
                siguiente.setPorcentaje(porcentaje);

                Thread.sleep(100);
            }

            siguiente.setEstado("COMPLETADO");
            siguiente.setPorcentaje(100);
            siguiente.setFilasProcesadas(procesados);
            siguiente.setTotalFilas(Math.max(totalRegistros, procesados));

        } catch (Exception e) {
            System.err.println("Error procesando importación de " + siguiente.getNombreArchivo() + ": " + e.getMessage());
            e.printStackTrace();
            siguiente.setEstado("ERROR");
        } finally {
            historialTareas.add(0, siguiente);
            tareaActivaRef.set(null);

            if (!colaTareas.isEmpty()) {
                queueExecutor.submit(this::procesarColaSecuencial);
            }
        }
    }

    @Override
    public EstadoColaImportacionResponse obtenerEstadoColaImportacion() {
        ImportacionTareaDTO activaDTO = null;
        ImportacionTareaInternal activa = tareaActivaRef.get();
        if (activa != null) {
            activaDTO = activa.toDTO();
        }

        List<ImportacionTareaDTO> encoladasDTO = colaTareas.stream()
                .map(ImportacionTareaInternal::toDTO)
                .toList();

        List<ImportacionTareaDTO> historialDTO = historialTareas.stream()
                .map(ImportacionTareaInternal::toDTO)
                .toList();

        return new EstadoColaImportacionResponse(activaDTO, encoladasDTO, historialDTO);
    }

    private String resolverPathArchivo(ImportacionDonantesRequest request) {
        if (request.path() != null && Files.exists(Path.of(request.path()))) {
            return request.path();
        }

        if (request.contenido() != null && !request.contenido().isBlank()) {
            try {
                File tempFile = File.createTempFile("donantes_import_", ".csv");
                try (FileWriter writer = new FileWriter(tempFile)) {
                    writer.write(request.contenido());
                }
                return tempFile.getAbsolutePath();
            } catch (Exception e) {
                System.err.println("Error creando archivo temporal para CSV: " + e.getMessage());
            }
        }

        return request.path();
    }
    @Override
    public ImportacionProgresoResponse obtenerProgresoImportacion(String path) {
        ImportacionTareaInternal activa = tareaActivaRef.get();
        if (activa != null && (path == null || path.equals(activa.getNombreArchivo()))) {
            return new ImportacionProgresoResponse(
                    activa.getNombreArchivo(), activa.getFilasProcesadas(),
                    activa.getTotalFilas(), activa.getPorcentaje(), activa.getEstado()
            );
        }
        return new ImportacionProgresoResponse(path, 0L, 0L, 0, "NO_INICIADO");
    }

    @Async
    public void procesarImportacionAsincronica(String keyPath, String diskPath, Long totalRegistros) {
        Long cantidadMaximaRegistros = 1000L;
        long procesados = 0L;

        try {
            for (long cargados = 0L; cargados < totalRegistros; cargados += cantidadMaximaRegistros) {
                List<Donante> donantesImportados = importadorDonantesUtil.importarDonantes(
                        cargados,
                        cantidadMaximaRegistros,
                        diskPath
                );

                if (!donantesImportados.isEmpty()) {
                    List<Donante> donantesAGuardar = new ArrayList<>();

                    for (Donante donanteNuevo : donantesImportados) {
                        if (donanteNuevo.getDocumentoOCuil() != null) {
                            Donante existente = donanteRepository.findByDocumentoOCuil(donanteNuevo.getDocumentoOCuil());
                            if (existente != null) {
                                // ACTUALIZACIÓN DE DONANTE EXISTENTE
                                existente.setNombreORazonSocial(donanteNuevo.getNombreORazonSocial());
                                if (donanteNuevo.getTipoDonante() != null) {
                                    existente.setTipoDonante(donanteNuevo.getTipoDonante());
                                }
                                if (donanteNuevo.getTipoJuridico() != null) {
                                    existente.setTipoJuridico(donanteNuevo.getTipoJuridico());
                                }
                                if (donanteNuevo.getRubro() != null) {
                                    existente.setRubro(donanteNuevo.getRubro());
                                }
                                // Actualizar lista de contactos
                                if (donanteNuevo.getContactos() != null && !donanteNuevo.getContactos().isEmpty()) {
                                    if (existente.getContactos() == null) {
                                        existente.setContactos(new ArrayList<>());
                                    }
                                    existente.getContactos().clear();
                                    existente.getContactos().addAll(donanteNuevo.getContactos());
                                }
                                donantesAGuardar.add(existente);
                            } else {
                                // DONANTE NUEVO
                                donantesAGuardar.add(donanteNuevo);
                                enviarEmailBienvenida(donanteNuevo);
                            }
                        } else {
                            donantesAGuardar.add(donanteNuevo);
                        }
                    }

                    donanteRepository.saveAll(donantesAGuardar);
                    procesados += donantesImportados.size();
                } else {
                    procesados += Math.min(cantidadMaximaRegistros, totalRegistros - cargados);
                }

                int porcentaje = (totalRegistros > 0) ? (int) ((procesados * 100) / totalRegistros) : 100;
                if (porcentaje > 100) porcentaje = 100;

                progresoMap.put(keyPath, new ImportacionProgresoResponse(
                        keyPath, procesados, totalRegistros, porcentaje, "EN_PROCESO"
                ));

                Thread.sleep(100); // Pequeña pausa para no saturar CPU
            }

            // Marcar como completado
            progresoMap.put(keyPath, new ImportacionProgresoResponse(
                    keyPath, totalRegistros, totalRegistros, 100, "COMPLETADO"
            ));

        } catch (Exception e) {
            System.err.println("Error procesando importacion asincronica de " + keyPath + ": " + e.getMessage());
            progresoMap.put(keyPath, new ImportacionProgresoResponse(
                    keyPath, procesados, totalRegistros, 100, "ERROR"
            ));
        }
    }

    private void enviarEmailBienvenida(Donante donante) {
        try {
            String email = contactoHandler.getContacto(donante.getContactos(), TipoContactoEnum.MAIL);
            if (email != null && !email.isBlank()) {
                String nombre = donante.getNombreORazonSocial() != null ? donante.getNombreORazonSocial() : "Donante";
                String mensaje = "¡Bienvenido/a a DonaTrack, " + nombre + "! "
                    + "Gracias por registrarte como donante. "
                    + "Tu generosidad marca la diferencia.";
                notificacionPublisher.publicar(new NotificacionRequest(email, mensaje, MedioNotificacion.EMAIL, TipoNotificacion.BIENVENIDA));
            }
        } catch (Exception e) {
            System.err.println("No se pudo enviar email de bienvenida a donante "
                + donante.getDocumentoOCuil() + ": " + e.getMessage());
        }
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
    public List<DonanteBusquedaResponse> searchByName(String termino) {
        if (termino == null || termino.isBlank() || termino.trim().length() < 2) {
            return List.of();
        }
        return donanteRepository.searchByName(termino, MAX_SEARCH_RESULTS)
                .stream()
                .map(donante -> new DonanteBusquedaResponse(
                        donante.getId(),
                        donante.getNombreORazonSocial(),
                        donante.getDocumentoOCuil()))
                .toList();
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

    // Cuántos donantes devuelve como máximo la búsqueda del selector del admin
    private static final int LIMITE_BUSQUEDA = 10;

    @Override
    public List<DonanteResponse> buscar(String texto) {
        if (texto == null || texto.isBlank()) return List.of();
        return donanteRepository.buscar(texto.trim(), LIMITE_BUSQUEDA)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Solo los donantes pedidos (por ejemplo, los que tienen donaciones en el depósito), en una sola consulta
    @Override
    public List<DonanteResponse> findByIds(List<Long> ids) {
        return donanteRepository.findByID(ids)
                .stream()
                .map(this::toResponse)
                .toList();
    }
}
