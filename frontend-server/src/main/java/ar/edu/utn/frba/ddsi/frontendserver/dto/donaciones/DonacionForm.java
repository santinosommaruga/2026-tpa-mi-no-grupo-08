package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

public class DonacionForm {

  private Long idDonante;
  private String descripcion;
  private Long idSubcategoria;
  private String descripcionBien;
  private Double cantidad = 1.0;
  private String unidad = "Unidades";
  private Boolean usado = false;
  private String fechaVencimiento;

  public Long getIdDonante() { return idDonante; }
  public void setIdDonante(Long idDonante) { this.idDonante = idDonante; }

  public String getDescripcion() { return descripcion; }
  public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

  public Long getIdSubcategoria() { return idSubcategoria; }
  public void setIdSubcategoria(Long idSubcategoria) { this.idSubcategoria = idSubcategoria; }

  public String getDescripcionBien() { return descripcionBien; }
  public void setDescripcionBien(String descripcionBien) { this.descripcionBien = descripcionBien; }

  public Double getCantidad() { return cantidad; }
  public void setCantidad(Double cantidad) { this.cantidad = cantidad; }

  public String getUnidad() { return unidad; }
  public void setUnidad(String unidad) { this.unidad = unidad; }

  public Boolean getUsado() { return usado; }
  public void setUsado(Boolean usado) { this.usado = usado; }

  public String getFechaVencimiento() { return fechaVencimiento; }
  public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
}