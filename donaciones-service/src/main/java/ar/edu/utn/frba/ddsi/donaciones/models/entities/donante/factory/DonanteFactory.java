package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.factory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.builder.DonanteBuilder;
import ar.edu.utn.frba.ddsi.donaciones.utils.EstructuraArchivoDonantesEnum;

public class DonanteFactory {
    public Donante importarPersonaCSV(String[] datos) {
        DonanteBuilder builder = new DonanteBuilder();
        String tipoPersona = datos.length > EstructuraArchivoDonantesEnum.TIPO_PERSONA.ordinal()
                ? datos[EstructuraArchivoDonantesEnum.TIPO_PERSONA.ordinal()].trim() : "";
        String tipoDoc = datos.length > EstructuraArchivoDonantesEnum.TIPO_DOC.ordinal()
                ? datos[EstructuraArchivoDonantesEnum.TIPO_DOC.ordinal()].trim() : "";

        if ("JURIDICA".equalsIgnoreCase(tipoPersona) || "CUIT".equalsIgnoreCase(tipoDoc)) {
            return importarJuridico(builder, datos);
        } else {
            return importarHumano(builder, datos);
        }
    }

    public Donante importarJuridico(DonanteBuilder builder, String[] datos) {
        builder.conTipoDonante(TipoDonante.JURIDICO);
        builder.conNombreORazonSocial(datos[EstructuraArchivoDonantesEnum.NOMBRE_RAZON_SOCIAL.ordinal()]);
        builder.conCuil(datos[EstructuraArchivoDonantesEnum.DOCUMENTO.ordinal()]);
        builder.conTipoJuridico("");
        builder.conContacto(TipoContactoEnum.TELEFONO, datos[EstructuraArchivoDonantesEnum.TELEFONO.ordinal()]);
        builder.conContacto(TipoContactoEnum.MAIL, datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()]);
        return builder.build();
    }

    public Donante importarHumano(DonanteBuilder builder, String[] datos) {
        builder.conTipoDonante(TipoDonante.HUMANO);
        builder.conNombreORazonSocial(datos[EstructuraArchivoDonantesEnum.NOMBRE_RAZON_SOCIAL.ordinal()]);
        builder.conDocumento(datos[EstructuraArchivoDonantesEnum.DOCUMENTO.ordinal()]);
        builder.conContacto(TipoContactoEnum.TELEFONO, datos[EstructuraArchivoDonantesEnum.TELEFONO.ordinal()]);
        builder.conContacto(TipoContactoEnum.MAIL, datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()]);
        return builder.build();
    }
}
