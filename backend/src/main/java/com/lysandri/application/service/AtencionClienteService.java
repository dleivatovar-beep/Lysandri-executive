package com.lysandri.application.service;

import com.lysandri.domain.model.*;
import com.lysandri.domain.ports.in.ChatRagUseCase.*;
import com.lysandri.domain.ports.out.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;

@Service @RequiredArgsConstructor
public class AtencionClienteService {
    public static final String TITULO="Atención al cliente de Lysandri Executive";
    private final OrderRepositoryPort ordenes;
    private final DocumentoRepositoryPort documentos;
    private final SoporteService soporte;
    private final Map<String,String> guia=leerGuia();
    public record Compra(String referencia,String pago,String aula,List<String> programas) {}

    @Transactional(readOnly=true)
    public ChatRagResponse responder(ChatRagCommand c) {
        String q=RespuestaBreve.normalizar(c.pregunta());
        if(q.isBlank()) return null;
        if(q.matches(".*\\b(solicitud|solicitudes|caso|casos)\\b.*") && q.matches(".*\\b(estado|seguimiento|respondieron|mis|mi)\\b.*")) return misSolicitudes(c);
        if(q.matches(".*(correo de contacto|correo de atencion|telefono de contacto|numero de whatsapp|como los contacto).*")) return general("Contacto","GENERAL");
        boolean humana=q.matches(".*\\b(humano|humana|persona|alguien|asesor|agente|soporte)\\b.*")
                && q.matches(".*\\b(hablar|contactar|necesito|quiero|atencion|ayuda)\\b.*");
        if(humana) return general("Atención humana","GENERAL");
        boolean personal=q.matches(".*(mis compras|mis pagos|mis ordenes|mi pago|mi compra|mi acceso|mi matricula|aprobaron|pago aprobado|estado de la compra|ya tengo acceso|ya puedo entrar|ya puedo ingresar|habilitaron).*");
        boolean orientacion=q.matches(".*\\b(donde|como|enviar|envio|subir|entregar|comprobante|recuperar|restablecer)\\b.*");
        if(personal && !orientacion) return misCompras(c);
        if(q.matches(".*\\b(aprend[a-z]*|ensen[a-z]*|temas?|temario|modulos|silabo|contenidos?|conocimientos)\\b.*")) return null;
        if(q.matches(".*\\b(reclamo|reclamar|queja)\\b.*")) return general("Reclamos","RECLAMO");
        if(q.matches(".*\\b(contrasena|olvide|recuperar|restablecer)\\b.*") || q.matches(".*(no puedo entrar|no puedo ingresar|no puedo iniciar sesion|cuenta bloqueada|no me llega el enlace).*")) return general("Acceso","ACCESO");
        if(q.matches(".*\\b(certificado|certificados|diploma|constancia)\\b.*")) return general("Certificados","CERTIFICADO");
        if(q.matches(".*\\b(moodle|campus|aula|clases|materiales)\\b.*") && q.matches(".*\\b(acceso|entrar|ingresar|donde|como|encontrar|ver|habilitar|clases)\\b.*")) {
            if(c.idUsuario()!=null && q.matches(".*(mi acceso|mis clases|mi aula|mis cursos).*")) return misCompras(c);
            return general("Aula virtual","AULA_VIRTUAL");
        }
        if(q.matches(".*\\b(comprobante|pague|pagado|pagar|pagos|voucher|transferencia|yape|plin)\\b.*") || q.matches(".*(metodos de pago|formas de pago|estado del pago).*")) return general("Pagos","PAGO");
        if(q.matches(".*\\b(inscri[bv][a-z]*|inscripcion|inscripciones|matricul[a-z]*|registrarme)\\b.*")
                && !q.matches(".*\\b(requisitos|precio|duracion|horas)\\b.*")) return general("Inscripciones","INSCRIPCION");
        if(q.matches(".*(atencion al cliente|ayuda con mi cuenta|que ayuda ofrecen).*")) return general("Atención humana","GENERAL");
        return null;
    }
    @Transactional(readOnly=true)
    public List<Compra> compras(Long idUsuario) {
        if(idUsuario==null) throw new org.springframework.security.access.AccessDeniedException("Inicia sesión para consultar tus compras.");
        return ordenes.buscarPorUsuario(idUsuario).stream().filter(o->idUsuario.equals(o.getIdUser())).map(o->{
            String pago=o.getEstadoOrden()==null?"Sin estado confirmado":switch(o.getEstadoOrden()) {
                case PAGADO -> "Pago confirmado"; case PENDIENTE -> "Pendiente de confirmación";
                case FALLIDO -> "Pago fallido"; case REEMBOLSADO -> "Reembolsado"; case CANCELADO -> "Cancelado";};
            boolean pagada=o.getEstadoOrden()==EstadoOrden.PAGADO;
            boolean acceso=pagada && (o.isMoodleMatriculaSincronizada() || o.getEstadoAprovisionamiento()==EstadoAprovisionamiento.COMPLETADO);
            String aula=acceso?"Acceso al aula confirmado":!pagada?"Esta compra no tiene un acceso confirmado":
                    o.getEstadoAprovisionamiento()==EstadoAprovisionamiento.FALLIDO?"Acceso pendiente de revisión":"Acceso aún no confirmado";
            var cursos=o.getItems()==null?List.<String>of():o.getItems().stream().filter(i->i.getPrograma()!=null)
                    .map(i->i.getPrograma().getTitulo()).filter(Objects::nonNull).distinct().toList();
            return new Compra(o.getCodigoOrden(),pago,aula,cursos);
        }).toList();
    }
    private ChatRagResponse misCompras(ChatRagCommand c) {
        if(c.idUsuario()==null) return respuesta("Inicia sesión para que pueda consultar el estado de tus compras y de tu acceso al aula. Solo consultaré los registros de tu cuenta.","Consulta de compras",List.of(login(),solicitud("PAGO")));
        var compras=compras(c.idUsuario());
        var codigo=Pattern.compile("(?i)\\b[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\b").matcher(c.pregunta());
        if(codigo.find()) compras=compras.stream().filter(o->o.referencia()!=null && o.referencia().equalsIgnoreCase(codigo.group())).toList();
        if(compras.isEmpty()) return respuesta("No encuentro esa compra entre los registros de tu cuenta. Si compraste como invitado, registra una solicitud indicando tu código de compra para que Administración la revise.","Consulta de compras",List.of(solicitud("PAGO")));
        String texto=String.join("\n\n",compras.stream().limit(3).map(o->"Compra "+o.referencia()+
                (o.programas().isEmpty()?"":" · "+String.join(", ",o.programas()))+"\n"+o.pago()+". "+o.aula()+".").toList());
        if(compras.size()>3) texto+="\n\nPuedes ver el resto en Mis compras o indicar el código que quieres revisar.";
        return respuestaCuenta(texto,"Compras",List.of(new AccionChat("MIS_COMPRAS","Mis compras",null,null),solicitud("PAGO")));
    }
    private ChatRagResponse misSolicitudes(ChatRagCommand c) {
        if(c.idUsuario()==null) return respuesta("Para revisar una solicitud de invitado, utiliza Ver seguimiento después de registrarla. Si iniciaste sesión al crearla, puedes consultarla en Mis solicitudes.","Seguimiento",List.of(new AccionChat("MIS_SOLICITUDES","Mis solicitudes",null,null),login()));
        var propias=soporte.propias(c.idUsuario());
        var codigo=Pattern.compile("(?i)ATC-[0-9a-f]{12}").matcher(c.pregunta());
        if(codigo.find()) propias=propias.stream().filter(s->s.referencia().equalsIgnoreCase(codigo.group())).toList();
        String texto=propias.isEmpty()?"No encuentro solicitudes asociadas a tu cuenta.":String.join("\n\n",propias.stream().limit(3).map(s->s.referencia()+" · "+s.area()+" · "+s.estado().name().replace('_',' ')+
                (s.respuesta().isBlank()?"":"\n"+s.respuesta())).toList());
        return respuestaCuenta(texto,"Solicitudes",List.of(new AccionChat("MIS_SOLICITUDES","Mis solicitudes",null,null),solicitud("GENERAL")));
    }
    private ChatRagResponse general(String seccion,String categoria) {
        var fuentes=documentos.buscarPorTitulo(TITULO,128).stream().filter(d->d.getMetadata()!=null && "VIGENTE".equals(d.getMetadata().get("estado"))
                && RespuestaBreve.normalizar(seccion).equals(RespuestaBreve.normalizar(String.valueOf(d.getMetadata().get("seccion"))))).toList();
        List<AccionChat> acciones=new ArrayList<>();
        if(categoria.equals("ACCESO")) acciones.add(new AccionChat("ENLACE","Recuperar contraseña","/intranet?modo=recuperar",null));
        if(categoria.equals("INSCRIPCION")) acciones.add(new AccionChat("ENLACE","Ver programas","/#catalogo-section",null));
        if(categoria.equals("PAGO") || categoria.equals("AULA_VIRTUAL")) acciones.add(new AccionChat("MIS_COMPRAS","Mis compras",null,null));
        acciones.add(solicitud(categoria));
        if(!fuentes.isEmpty()) {
            String texto=String.join("\n",fuentes.stream().map(DocumentoChunk::getContenido).toList());
            var citas=fuentes.stream().map(f->new SourceCitation(f.getIdDocumento(),f.getNumeroPagina(),f.getContenido(),null,TITULO,seccion,String.valueOf(f.getMetadata().get("version")),"VIGENTE",null)).toList();
            return new ChatRagResponse(texto,citas,0,0,List.copyOf(acciones));
        }
        return respuesta(guia.getOrDefault(seccion,guia.get("Atención humana")),seccion,List.copyOf(acciones));
    }
    private ChatRagResponse respuesta(String texto,String seccion,List<AccionChat> acciones) {
        return new ChatRagResponse(texto,List.of(new SourceCitation(null,null,
                guia.containsKey(seccion)?texto:"Consulta de atención al cliente y acceso a registros propios.",null,TITULO,seccion,"1","VIGENTE",null)),0,0,acciones);
    }
    private ChatRagResponse respuestaCuenta(String texto,String seccion,List<AccionChat> acciones) {
        return new ChatRagResponse(texto,List.of(new SourceCitation(null,null,
                "Estado consultado de los registros vinculados a tu cuenta autenticada.",null,"Registros de tu cuenta",seccion,null,null,null)),0,0,acciones);
    }
    private AccionChat login(){return new AccionChat("ENLACE","Iniciar sesión","/intranet",null);}
    private AccionChat solicitud(String categoria){return new AccionChat("SOLICITUD","Registrar solicitud",null,categoria);}
    private static Map<String,String> leerGuia() {
        try(var in=new ClassPathResource("conocimiento/atencion-cliente.md").getInputStream()) {
            String contenido=new String(in.readAllBytes(),StandardCharsets.UTF_8);
            var secciones=Pattern.compile("(?m)^## ([^\\n]+)\\n([\\s\\S]*?)(?=^## |\\z)").matcher(contenido);
            Map<String,String> mapa=new LinkedHashMap<>();while(secciones.find()) mapa.put(secciones.group(1).strip(),secciones.group(2).strip());return Map.copyOf(mapa);
        } catch(java.io.IOException e) {throw new IllegalStateException("No se pudo cargar la guía de atención.",e);}
    }
}
