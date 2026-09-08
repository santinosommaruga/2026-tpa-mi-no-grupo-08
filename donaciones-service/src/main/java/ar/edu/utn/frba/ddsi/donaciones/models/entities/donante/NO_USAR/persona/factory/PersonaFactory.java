package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.NO_USAR.persona.factory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.NO_USAR.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.NO_USAR.persona.humana.PersonaHumanaBuilder;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.NO_USAR.persona.juridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.NO_USAR.persona.juridica.PersonaJuridicaBuilder;
import ar.edu.utn.frba.ddsi.donaciones.utils.EstructuraArchivoDonantesEnum;

public class PersonaFactory {
    public Donante importarPersonaCSV(String[] datos) {
        return null;
        // TODO: IMPLEMENTAR CON UN SOLO DONANTE
        /*String tipoPersonaACrear = datos[EstructuraArchivoDonantesEnum.TIPO_DOC.ordinal()];
        switch(tipoPersonaACrear) {
            case "CUIT": return importarJuridico(datos);
            case "DNI" : return importarHumano(datos);
            default: throw new RuntimeException("No se pudo identificar el tipo de persona. Esperaba DNI o CUIT y obtuve: " + tipoPersonaACrear);
        }*/
    }
    public PersonaJuridica importarJuridico(String[] datos) {
        PersonaJuridicaBuilder builder = new PersonaJuridicaBuilder();

        builder.conRazonSocial(datos[EstructuraArchivoDonantesEnum.NOMBRE_RAZON_SOCIAL.ordinal()]);
        builder.conCUIL(datos[EstructuraArchivoDonantesEnum.DOCUMENTO.ordinal()]);
        builder.conTipoJuridico();
        builder.conContacto(TipoContactoEnum.TELEFONO, datos[EstructuraArchivoDonantesEnum.TELEFONO.ordinal()]);
        builder.conContacto(TipoContactoEnum.MAIL, datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()]);

        return builder.build();
    }
    public PersonaHumana importarHumano(String[] datos) {
        PersonaHumanaBuilder builder = new PersonaHumanaBuilder();

        builder.conNombre(datos[EstructuraArchivoDonantesEnum.NOMBRE_RAZON_SOCIAL.ordinal()]);
        builder.conDocumento(datos[EstructuraArchivoDonantesEnum.DOCUMENTO.ordinal()]);
        builder.conContacto(TipoContactoEnum.TELEFONO, datos[EstructuraArchivoDonantesEnum.TELEFONO.ordinal()]);
        builder.conContacto(TipoContactoEnum.MAIL, datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()]);

        return builder.build();
    }
}
