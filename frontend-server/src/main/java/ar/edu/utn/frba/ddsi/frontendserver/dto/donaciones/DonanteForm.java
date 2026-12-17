package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

public class DonanteForm {

  private String tipoDonante = "HUMANO";
  private String nombre;
  private String apellido;
  private String documento;
  private String genero;
  private String razonSocial;
  private String tipoJuridico;
  private String rubro;
  private String direccion;
  private String mail;
  private String telefono;
  private String tipoContactoPreferido = "EMAIL";
  private String password;

  public String getPassword() {return password;}
  public void setPassword(String password) { this.password = password; }

  public String getTipoDonante() { return tipoDonante; }
  public void setTipoDonante(String tipoDonante) { this.tipoDonante = tipoDonante; }

  public String getNombre() { return nombre; }
  public void setNombre(String nombre) { this.nombre = nombre; }

  public String getApellido() { return apellido; }
  public void setApellido(String apellido) { this.apellido = apellido; }

  public String getDocumento() { return documento; }
  public void setDocumento(String documento) { this.documento = documento; }

  public String getGenero() { return genero; }
  public void setGenero(String genero) { this.genero = genero; }

  public String getRazonSocial() { return razonSocial; }
  public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

  public String getTipoJuridico() { return tipoJuridico; }
  public void setTipoJuridico(String tipoJuridico) { this.tipoJuridico = tipoJuridico; }

  public String getRubro() { return rubro; }
  public void setRubro(String rubro) { this.rubro = rubro; }

  public String getDireccion() { return direccion; }
  public void setDireccion(String direccion) { this.direccion = direccion; }

  public String getMail() { return mail; }
  public void setMail(String mail) { this.mail = mail; }

  public String getTelefono() { return telefono; }
  public void setTelefono(String telefono) { this.telefono = telefono; }

  public String getTipoContactoPreferido() { return tipoContactoPreferido; }
  public void setTipoContactoPreferido(String tipoContactoPreferido) { this.tipoContactoPreferido = tipoContactoPreferido; }
}