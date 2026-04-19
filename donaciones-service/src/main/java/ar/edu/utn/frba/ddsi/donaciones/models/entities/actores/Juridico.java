package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores;

import java.util.HashSet;
import java.util.Set;

public class Juridico {
  private String razonSocial;
  private long cuil;
  private TipoJuridico tipo;
  private String rubro;
  private Set<Contacto> contacto;
  private Set<Humano> representantes;

  public Juridico(String razonSocial, long cuil, TipoJuridico tipo, String rubro) {
    this.razonSocial = razonSocial;
    this.cuil = cuil;
    this.tipo = tipo;
    this.rubro = rubro;

    Set<Humano> representantes = new HashSet<>();
    Set<Contacto> contactos = new HashSet<>();
  }
}
