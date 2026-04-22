package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.factory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Persona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumanaBuilder;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridicaBuilder;
import ar.edu.utn.frba.ddsi.donaciones.utils.EstructuraArchivoDonantesEnum;

public class PersonaFactory {
    public Persona importarPersonaCSV(String[] datos) {
        String tipoPersonaACrear = datos[EstructuraArchivoDonantesEnum.TIPO_DOC.ordinal()];
        switch(tipoPersonaACrear) {
            case "CUIT": return importarJuridico(datos);
            case "DNI" : return importarHumano(datos);
            default: throw new RuntimeException("No se pudo identificar el tipo de persona. Esperaba DNI o CUIT y obtuve: " + tipoPersonaACrear);
        }
    }
    public Persona importarJuridico(String[] datos) {
        PersonaJuridicaBuilder builder = new PersonaJuridicaBuilder();

        builder.conRazonSocial(datos[EstructuraArchivoDonantesEnum.NOMBRE_RAZON_SOCIAL.ordinal()]);
        builder.conCUIL(datos[EstructuraArchivoDonantesEnum.DOCUMENTO.ordinal()]);
        builder.conTipo(datos[EstructuraArchivoDonantesEnum.NOMBRE_RAZON_SOCIAL.ordinal()]);
        builder.conContactos(TipoContactoEnum.TELEFONO, datos[EstructuraArchivoDonantesEnum.TELEFONO.ordinal()]);
        builder.conContactos(TipoContactoEnum.MAIL, datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()]);

        return builder.build();
    }
    public Persona importarHumano(String[] datos) {
        PersonaHumanaBuilder builder = new PersonaHumanaBuilder();

        builder.conNombre(datos[EstructuraArchivoDonantesEnum.NOMBRE_RAZON_SOCIAL.ordinal()]);
        builder.conDocumento(datos[EstructuraArchivoDonantesEnum.DOCUMENTO.ordinal()]);
        builder.conContactos(TipoContactoEnum.TELEFONO, datos[EstructuraArchivoDonantesEnum.TELEFONO.ordinal()]);
        builder.conContactos(TipoContactoEnum.MAIL, datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()]);

        return builder.build();
    }
}
