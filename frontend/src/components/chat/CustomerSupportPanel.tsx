import React,{useEffect,useState,useRef} from 'react';
import {useAuth} from '../../context/AuthContext';
import {getApiErrorMessage} from '../../services/authService';
import {customerSupportService as service,categoriasSoporte,estadosSoporte,CategoriaSoporte,RecepcionSoporte,SolicitudSoporte,CompraSoporte} from '../../services/customerSupportService';

export interface SupportPanelState {tipo:'SOLICITUD'|'MIS_SOLICITUDES'|'MIS_COMPRAS'|'SEGUIMIENTO';categoria?:CategoriaSoporte;referencia?:string;token?:string|null;mensaje?:string;invitados?:Record<string,string|null>}
interface Props {panel:SupportPanelState;onClose:()=>void;onCreated:(r:RecepcionSoporte)=>void}
export const CustomerSupportPanel:React.FC<Props>=({panel,onClose,onCreated})=>{
 const {user}=useAuth();
 const panelRef=useRef<HTMLElement>(null);
 const invitadoConCasos=panel.tipo==='MIS_SOLICITUDES'&&Object.keys(panel.invitados||{}).length>0;
 useEffect(()=>{panelRef.current?.scrollIntoView({block:'start',behavior:'auto'});},[]);
 const [categoria,setCategoria]=useState<CategoriaSoporte>(panel.categoria||'GENERAL');
 const [nombre,setNombre]=useState(user?.nombre||'');
 const [email,setEmail]=useState(user?.email||'');const [telefono,setTelefono]=useState('');
 const [mensaje,setMensaje]=useState(panel.mensaje||'');const [consentimiento,setConsentimiento]=useState(false);
 const [busy,setBusy]=useState(false);const [error,setError]=useState('');
 const [solicitudes,setSolicitudes]=useState<SolicitudSoporte[]>([]);const [compras,setCompras]=useState<CompraSoporte[]>([]);
 const cargar=async()=>{setBusy(true);setError('');try{
  if(panel.tipo==='MIS_COMPRAS')setCompras(await service.compras());
  else if(panel.tipo==='SEGUIMIENTO'&&panel.referencia)setSolicitudes([await service.seguimiento(panel.referencia,panel.token)]);
  else if(!user&&invitadoConCasos){
   const resultados=await Promise.allSettled(Object.entries(panel.invitados||{}).map(([r,t])=>service.seguimiento(r,t)));
   const vigentes=resultados.filter((r):r is PromiseFulfilledResult<SolicitudSoporte>=>r.status==='fulfilled').map(r=>r.value);
   setSolicitudes(vigentes);if(!vigentes.length)throw new Error('No se pudo consultar el seguimiento guardado. Revisa tu conexión o contacta con tu referencia.');
  }else setSolicitudes(await service.propias());
 }catch(e){setError(getApiErrorMessage(e));}finally{setBusy(false);}};
 useEffect(()=>{if(panel.tipo!=='SOLICITUD'&&(user||panel.tipo==='SEGUIMIENTO'||invitadoConCasos))void cargar();},[panel.tipo,panel.referencia,user?.id]);
 const enviar=async(e:React.FormEvent)=>{e.preventDefault();if(busy)return;setBusy(true);setError('');try{
  const r=await service.crear({categoria,nombre,email,telefono,mensaje,consentimiento});onCreated(r);
 }catch(e){setError(getApiErrorMessage(e));}finally{setBusy(false);}};
 const titulo=panel.tipo==='SOLICITUD'?'Registrar solicitud':panel.tipo==='MIS_COMPRAS'?'Mis compras':panel.tipo==='SEGUIMIENTO'?'Seguimiento de solicitud':'Mis solicitudes';
 return <section ref={panelRef} className="lx-support-panel" aria-label={titulo} aria-busy={busy}>
  <div className="lx-support-heading"><h3>{titulo}</h3><button type="button" onClick={onClose} disabled={busy} aria-label="Cerrar atención">Cerrar</button></div>
  {error&&<p role="alert" className="lx-support-error">{error}</p>}
  {panel.tipo==='SOLICITUD'?<form onSubmit={enviar} className="lx-support-form">
   <label>Motivo<select value={categoria} onChange={e=>setCategoria(e.target.value as CategoriaSoporte)} disabled={busy}>{Object.entries(categoriasSoporte).map(([k,v])=><option key={k} value={k}>{v}</option>)}</select></label>
   <label>Nombre completo<input required maxLength={120} value={nombre} onChange={e=>setNombre(e.target.value)} readOnly={!!user} disabled={busy} autoComplete="name"/></label>
   <label>Correo de contacto<input type="email" required maxLength={150} value={email} onChange={e=>setEmail(e.target.value)} readOnly={!!user} disabled={busy} autoComplete="email"/></label>
   <label>Teléfono (opcional)<input maxLength={30} value={telefono} onChange={e=>setTelefono(e.target.value)} disabled={busy} autoComplete="tel"/></label>
   <label>Cuéntanos qué necesitas<textarea required minLength={10} maxLength={2000} rows={4} value={mensaje} onChange={e=>setMensaje(e.target.value)} disabled={busy}/></label>
   <p>Si consultas un pago, incluye el código de compra y el número de operación. No incluyas contraseñas ni datos completos de tarjetas.</p>
   {!user&&<p>El seguimiento de invitado se conserva en esta pestaña. Inicia sesión antes de enviar si quieres guardar la solicitud en tu cuenta.</p>}
   <label className="lx-support-consent"><input type="checkbox" required checked={consentimiento} onChange={e=>setConsentimiento(e.target.checked)} disabled={busy}/>Autorizo el uso de estos datos para atender mi solicitud.</label>
   <button className="lx-support-submit" type="submit" disabled={busy||!consentimiento}>{busy?'Enviando…':'Enviar solicitud'}</button>
  </form>:!user&&panel.tipo!=='SEGUIMIENTO'&&!invitadoConCasos?<p>Inicia sesión para consultar los registros de tu cuenta. <a href="/intranet">Iniciar sesión</a></p>:<>
   <button type="button" onClick={()=>void cargar()} disabled={busy} className="lx-support-refresh">{busy?'Consultando…':'Actualizar'}</button>
   {!busy&&panel.tipo==='MIS_COMPRAS'&&compras.length===0&&<p>No hay compras asociadas a tu cuenta.</p>}
   {panel.tipo==='MIS_COMPRAS'?compras.map(c=><article key={c.referencia} className="lx-support-item"><strong>{c.programas.join(', ')||'Compra'}</strong><small>{c.referencia}</small><p>{c.pago}. {c.aula}.</p></article>):<>
    {!busy&&solicitudes.length===0&&<p>No hay solicitudes asociadas a tu cuenta.</p>}
    {solicitudes.map(s=><article key={s.referencia} className="lx-support-item"><strong>{s.referencia} · {estadosSoporte[s.estado]}</strong><small>{s.area} · {new Date(s.creada).toLocaleDateString('es-PE')}</small><p className="whitespace-pre-wrap">{s.mensaje}</p><p className="whitespace-pre-wrap">{s.respuesta||'Todavía no hay una respuesta del equipo. Puedes volver a consultar este seguimiento.'}</p></article>)}
   </>}
  </>}
 </section>;
};
