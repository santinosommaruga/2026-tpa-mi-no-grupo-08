package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

public class NecesidadForm {
  private Long idSubcategoria;
  private String descripcion;
  private int cantidad = 1;
  private String unidad = "UNIDADES";
  private String tipoSolicitud = "RECURRENTE";
  private String plazo = "MENSUAL";

  public Long getIdSubcategoria() { return idSubcategoria; }
  public void setIdSubcategoria(Long idSubcategoria) { this.idSubcategoria = idSubcategoria; }
  public String getDescripcion() { return descripcion; }
  public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
  public int getCantidad() { return cantidad; }
  public void setCantidad(int cantidad) { this.cantidad = cantidad; }
  public String getUnidad() { return unidad; }
  public void setUnidad(String unidad) { this.unidad = unidad; }
  public String getTipoSolicitud() { return tipoSolicitud; }
  public void setTipoSolicitud(String tipoSolicitud) { this.tipoSolicitud = tipoSolicitud; }
  public String getPlazo() { return plazo; }
  public void setPlazo(String plazo) { this.plazo = plazo; }
}
