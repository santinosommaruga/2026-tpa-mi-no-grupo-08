package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

public class NecesidadForm {
  private Long idSubcategoria;
  private String descripcion;
  private int cantidad;
  private String unidad;

  public Long getIdSubcategoria() { return idSubcategoria; }
  public void setIdSubcategoria(Long idSubcategoria) { this.idSubcategoria = idSubcategoria; }
  public String getDescripcion() { return descripcion; }
  public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
  public int getCantidad() { return cantidad; }
  public void setCantidad(int cantidad) { this.cantidad = cantidad; }
  public String getUnidad() { return unidad; }
  public void setUnidad(String unidad) { this.unidad = unidad; }
}
