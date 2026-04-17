package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import java.util.Set;

public class Juridico {
  private String razonSocial;
  private long cuil;
  private TipoJuridico tipo;
  private String rubro;
  private Set<Humano> representantes;

}
