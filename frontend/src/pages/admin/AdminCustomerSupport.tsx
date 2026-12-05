import React,{useEffect,useState} from 'react';
import {customerSupportService as service,categoriasSoporte,estadosSoporte,SolicitudSoporte,EstadoSoporte} from '../../services/customerSupportService';
import {getApiErrorMessage} from '../../services/authService';
export const AdminCustomerSupport:React.FC=()=>{
 const [casos,setCasos]=useState<SolicitudSoporte[]>([]);const [filtro,setFiltro]=useState('TODAS');
 const [seleccion,setSeleccion]=useState<SolicitudSoporte|null>(null);const [respuesta,setRespuesta]=useState('');
 const [estado,setEstado]=useState<EstadoSoporte>('PENDIENTE');const [busy,setBusy]=useState(false);const [error,setError]=useState('');const [aviso,setAviso]=useState('');
 const cargar=async()=>{setBusy(true);setError('');try{setCasos(await service.listar());setSeleccion(null);setRespuesta('');setAviso('');}catch(e){setError(getApiErrorMessage(e));}finally{setBusy(false);}};
 useEffect(()=>{void cargar();},[]);
 const guardar=async(e:React.FormEvent)=>{e.preventDefault();if(!seleccion||busy)return;setBusy(true);setError('');setAviso('');try{
  const actualizada=await service.actualizar(seleccion,estado,respuesta);setCasos(prev=>prev.map(s=>s.id===actualizada.id?actualizada:s));setSeleccion(actualizada);setAviso('El estado y la respuesta quedaron guardados.');
 }catch(e){setError(getApiErrorMessage(e));}finally{setBusy(false);}};
 return <section className="p-5 md:p-8 space-y-5" aria-label="Bandeja de atención al cliente">
  <header className="flex flex-wrap items-center justify-between gap-4"><div><h1 className="text-2xl font-bold">Atención al cliente</h1><p className="text-sm opacity-70 mt-1">Solicitudes recibidas desde el asistente y respuestas del equipo.</p></div><button type="button" onClick={()=>void cargar()} disabled={busy} className="px-4 py-2 border rounded">{busy?'Consultando…':'Actualizar'}</button></header>
  {error&&<p role="alert" className="rounded border border-rose-500 bg-rose-500/10 p-3">{error}</p>}{aviso&&<p role="status" className="rounded border border-emerald-500 p-3">{aviso}</p>}
  <label className="block text-sm">Estado<select aria-label="Filtrar solicitudes por estado" className="ml-3 rounded border border-slate-600 bg-transparent p-2" value={filtro} onChange={e=>setFiltro(e.target.value)}><option value="TODAS">Todas</option>{Object.entries(estadosSoporte).map(([k,v])=><option key={k} value={k}>{v}</option>)}</select></label>
  <div className="grid gap-5 lg:grid-cols-2">
   <div className="space-y-3">{!busy&&!error&&casos.filter(s=>filtro==='TODAS'||s.estado===filtro).length===0&&<p className="p-6 border border-slate-700 rounded">No hay solicitudes con este estado.</p>}
    {casos.filter(s=>filtro==='TODAS'||s.estado===filtro).map(s=><button type="button" key={s.id} disabled={busy} onClick={()=>{setSeleccion(s);setEstado(s.estado);setRespuesta(s.respuesta);setAviso('');}} className={`block w-full text-left rounded-lg border p-4 ${seleccion?.id===s.id?'border-cyan-400':'border-slate-700'}`}><strong className="block">{s.referencia} · {categoriasSoporte[s.categoria]}</strong><span className="block text-sm mt-1">{s.nombre} · {s.area}</span><small className="opacity-70">{estadosSoporte[s.estado]} · {new Date(s.creada).toLocaleString('es-PE')}</small></button>)}
   </div>
   {seleccion?<form onSubmit={guardar} className="rounded-lg border border-slate-700 p-5 space-y-4 self-start">
    <h2 className="text-lg font-bold">{seleccion.referencia}</h2><p className="text-sm">Área responsable: <strong>{seleccion.area}</strong></p>
    <p className="text-sm">{seleccion.nombre}<br/>{seleccion.email}{seleccion.telefono&&<><br/>{seleccion.telefono}</>}</p>
    <div className="rounded bg-slate-500/10 p-3 whitespace-pre-wrap text-sm">{seleccion.mensaje}</div>
    <label className="block text-sm font-semibold">Estado<select aria-label="Estado de solicitud" value={estado} onChange={e=>setEstado(e.target.value as EstadoSoporte)} className="block w-full mt-2 rounded border border-slate-600 bg-transparent p-2" disabled={busy}>{Object.entries(estadosSoporte).map(([k,v])=><option key={k} value={k}>{v}</option>)}</select></label>
    <label className="block text-sm font-semibold">Respuesta para el cliente<textarea rows={6} maxLength={4000} required={estado==='RESUELTA'||estado==='CERRADA'} value={respuesta} onChange={e=>setRespuesta(e.target.value)} disabled={busy} className="block w-full mt-2 rounded border border-slate-600 bg-transparent p-3"/></label>
    <p className="text-xs opacity-70">El cliente podrá consultar esta respuesta en el seguimiento de su solicitud.</p>
    <button type="submit" disabled={busy} className="rounded bg-cyan-400 text-slate-950 font-bold px-4 py-3 disabled:opacity-50">{busy?'Guardando…':'Guardar atención'}</button>
   </form>:<p className="p-6 border border-slate-700 rounded self-start opacity-70">Selecciona una solicitud para revisar el detalle y responder.</p>}
  </div>
 </section>;
};
