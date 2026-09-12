package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.factory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.builder.DonanteBuilder;
import ar.edu.utn.frba.ddsi.donaciones.utils.EstructuraArchivoDonantesEnum;

public class DonanteFactory {
    public Donante importarPersonaCSV(String[] datos) {
        DonanteBuilder builder = new DonanteBuilder();
        String tipoPersonaACrear = datos[EstructuraArchivoDonantesEnum.TIPO_DOC.ordinal()];

        switch(tipoPersonaACrear) {
            case "CUIT": return importarJuridico(builder, datos);
            case "DNI" : return importarHumano(builder, datos);
            default: throw new RuntimeException("No se pudo identificar el tipo de persona. Esperaba DNI o CUIT y obtuve: " + tipoPersonaACrear);
        }
    }
    public Donante importarJuridico(DonanteBuilder builder, String[] datos) {

        builder.conNombreORazonSocial(datos[EstructuraArchivoDonantesEnum.NOMBRE_RAZON_SOCIAL.ordinal()]);
        builder.conCuil(datos[EstructuraArchivoDonantesEnum.DOCUMENTO.ordinal()]);
        builder.conContacto(TipoContactoEnum.TELEFONO, datos[EstructuraArchivoDonantesEnum.TELEFONO.ordinal()]);
        builder.conContacto(TipoContactoEnum.MAIL, datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()]);

        return builder.build();
    }
    public Donante importarHumano(DonanteBuilder builder, String[] datos) {

        builder.conNombreORazonSocial(datos[EstructuraArchivoDonantesEnum.NOMBRE_RAZON_SOCIAL.ordinal()]);
        builder.conDocumento(datos[EstructuraArchivoDonantesEnum.DOCUMENTO.ordinal()]);
        builder.conContacto(TipoContactoEnum.TELEFONO, datos[EstructuraArchivoDonantesEnum.TELEFONO.ordinal()]);
        builder.conContacto(TipoContactoEnum.MAIL, datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()]);

        return builder.build();
    }
}
