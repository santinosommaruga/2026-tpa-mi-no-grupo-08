package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

public class DonacionForm {

  private Long idDonante;
  private String descripcion;
  private List<BienForm> bienes = new ArrayList<>(List.of(new BienForm()));

  public Long getIdDonante() { return idDonante; }
  public void setIdDonante(Long idDonante) { this.idDonante = idDonante; }

  public String getDescripcion() { return descripcion; }
  public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

  public List<BienForm> getBienes() { return bienes; }
  public void setBienes(List<BienForm> bienes) { this.bienes = bienes; }

  public static class BienForm {
    private String modoBien = "NUEVO";
    private Long idBien;
    private Long idSubcategoria;
    private String descripcionBien;
    private String tipoBien;
    private Double cantidad = 1.0;
    private Boolean usado = false;
    private String fechaVencimiento;
    private MultipartFile foto;
    private Double peso;
    private Double alto;
    private Double ancho;
    private Double profundidad;

    public String getModoBien() { return modoBien; }
    public void setModoBien(String modoBien) { this.modoBien = modoBien; }

    public Long getIdBien() { return idBien; }
    public void setIdBien(Long idBien) { this.idBien = idBien; }

    public Long getIdSubcategoria() { return idSubcategoria; }
    public void setIdSubcategoria(Long idSubcategoria) { this.idSubcategoria = idSubcategoria; }

    public String getDescripcionBien() { return descripcionBien; }
    public void setDescripcionBien(String descripcionBien) { this.descripcionBien = descripcionBien; }

    public String getTipoBien() { return tipoBien; }
    public void setTipoBien(String tipoBien) { this.tipoBien = tipoBien; }

    public Double getCantidad() { return cantidad; }
    public void setCantidad(Double cantidad) { this.cantidad = cantidad; }

    public Boolean getUsado() { return usado; }
    public void setUsado(Boolean usado) { this.usado = usado; }

    public String getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public MultipartFile getFoto() { return foto; }
    public void setFoto(MultipartFile foto) { this.foto = foto; }

    public Double getPeso() { return peso; }
    public void setPeso(Double peso) { this.peso = peso; }

    public Double getAlto() { return alto; }
    public void setAlto(Double alto) { this.alto = alto; }

    public Double getAncho() { return ancho; }
    public void setAncho(Double ancho) { this.ancho = ancho; }

    public Double getProfundidad() { return profundidad; }
    public void setProfundidad(Double profundidad) { this.profundidad = profundidad; }
  }
}
