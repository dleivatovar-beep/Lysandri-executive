package com.lysandri.application.service;
import com.lysandri.domain.ports.out.ProgramRepositoryPort;
import com.lysandri.domain.ports.in.ChatRagUseCase.*;
import com.lysandri.domain.model.Programa;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.*;
@Service @Profile("operacion | production | prod") @RequiredArgsConstructor
public class CondicionesComercialesService {
 private final ProgramRepositoryPort programas;
 @Transactional(readOnly=true) public ChatRagResponse responder(ChatRagCommand c){
  String q=RespuestaBreve.normalizar(c.pregunta());
  if(!q.matches(".*\\b(precios?|cuest[a-z]*|costos?|tarifas?|barat[a-z]*|economic[a-z]*|descuentos?|becas?|cuotas?|promociones?|presupuesto)\\b.*"))return null;
  var activos=programas.listarTodos().stream().filter(Programa::isActivo).toList();
  var elegidos=c.idPrograma()!=null?activos.stream().filter(p->c.idPrograma().equals(p.getIdPrograma())).toList():activos.stream().filter(p->q.contains(RespuestaBreve.normalizar(p.getTitulo()))||Arrays.stream(RespuestaBreve.normalizar(p.getTitulo()).split(" ")).filter(t->t.length()>4).filter(q::contains).count()>=2||Arrays.stream(new String[]{"finops","liderazgo","ciberseguridad","metodologias"}).anyMatch(t->q.contains(t)&&RespuestaBreve.normalizar(p.getTitulo()).contains(t))).toList();
  if(elegidos.isEmpty()&&!q.matches(".*\\b(cursos?|programas?|inscripcion)\\b.*"))return null;
  if(elegidos.isEmpty())elegidos=activos;
  if(elegidos.isEmpty())return null;
  boolean condiciones=q.matches(".*\\b(descuentos?|becas?|cuotas?|promociones?)\\b.*");
  String texto=condiciones?"Consulta con Atención de Lysandri las condiciones de inscripción aplicables a tu programa. Solo se aplican beneficios autorizados por Administración.":String.join("\n",elegidos.stream().map(p->p.getTitulo()+": "+(p.isPrecioAprobado()&&p.getPrecio()!=null&&p.getMoneda()!=null?p.getMoneda()+" "+p.getPrecio().toPlainString():"consulta el precio con Atención de Lysandri.")).toList());
  return new ChatRagResponse(texto,List.of(new SourceCitation(null,null,"Se muestran únicamente importes aprobados en el catálogo administrativo.",null,"Condiciones comerciales","Inscripción",null,null,null)),0,0,List.of(new AccionChat("SOLICITUD","Consultar inscripción",null,"INSCRIPCION")));
 }
}
