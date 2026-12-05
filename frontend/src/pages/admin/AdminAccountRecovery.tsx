import { useCallback, useEffect, useRef, useState } from 'react';
import { KeyRound, RefreshCw, Search, Clock3, CheckCircle2, ShieldCheck, Mail, Phone, ArrowRight, Copy, Check, X, Link2, Inbox, LoaderCircle, AlertCircle } from 'lucide-react';
import { apiClient } from '../../services/api';
import { getApiErrorMessage } from '../../services/authService';

type Solicitud = { referencia:string; nombre:string; email:string; telefono:string; estado:string; creada:string; verificacion?:string; responsable?:number };
const estados: Record<string,string> = {PENDIENTE:'Pendiente',AUTORIZADA:'Enlace autorizado',COMPLETADA:'Completada',RECHAZADA:'Rechazada',VENCIDA:'Enlace vencido'};
const fecha = (value:string) => new Intl.DateTimeFormat('es-PE',{day:'2-digit',month:'short',hour:'2-digit',minute:'2-digit'}).format(new Date(value));

export function AdminAccountRecovery({onPendientes}: {onPendientes?: (cantidad:number)=>void}) {
  const [rows,setRows] = useState<Solicitud[]>([]);
  const [selected,setSelected] = useState<Solicitud|null>(null);
  const [password,setPassword] = useState(''), [checked,setChecked] = useState(false);
  const [busy,setBusy] = useState(false), [loading,setLoading] = useState(true), [error,setError] = useState('');
  const [enlace,setEnlace] = useState(''), [copiado,setCopiado] = useState(false);
  const [accion,setAccion]=useState<'enlace'|'password'>('enlace');
  const [nueva,setNueva]=useState(''),[confirmacion,setConfirmacion]=useState(''),[resultado,setResultado]=useState('');
  const [busqueda,setBusqueda] = useState(''), [filtro,setFiltro] = useState('TODAS');
  const reviewHeading = useRef<HTMLHeadingElement>(null);
  const load = useCallback(async () => {
    setLoading(true);
    try { const result = await apiClient.get<Solicitud[]>('/admin/recuperaciones'); setRows(result.data); onPendientes?.(result.data.filter(item=>item.estado==='PENDIENTE').length); }
    catch(e) { setError(getApiErrorMessage(e)); }
    finally { setLoading(false); }
  },[onPendientes]);
  useEffect(()=>{void load();},[load]);
  useEffect(()=>{if(selected)reviewHeading.current?.focus();},[selected]);
  const resolver = async (autorizar:boolean) => {
    if(!selected||busy)return;setError('');
    if(autorizar&&accion==='password'&&(nueva.length<10||new TextEncoder().encode(nueva).length>72)){setError('Usa una nueva contraseña de al menos 10 caracteres y hasta 72 bytes.');return;}
    if(autorizar&&accion==='password'&&nueva!==confirmacion){setError('Las nuevas contraseñas no coinciden.');return;}
    setBusy(true);setResultado('');
    try {
      const directo=autorizar&&accion==='password';
      const nota=autorizar ? 'El administrador confirmó la verificación de identidad antes de autorizar la recuperación.' : 'Solicitud rechazada por el administrador.';
      const result = await apiClient.post(`/admin/recuperaciones/${selected.referencia}/${directo?'password':'resolver'}`,directo?{identidadVerificada:checked,nota,password,nueva}:{autorizar,identidadVerificada:checked,nota,password});
      if(directo)setResultado(result.data.mensaje);
      setEnlace(result.data.enlace||'');setCopiado(false);setSelected(null);setChecked(false);await load();
    } catch(e) {setError(getApiErrorMessage(e));} finally {setPassword('');setNueva('');setConfirmacion('');setBusy(false);}
  };
  const pendientes = rows.filter(row=>row.estado==='PENDIENTE').length;
  const completadas = rows.filter(row=>row.estado==='COMPLETADA').length;
  const visibles = rows.filter(row => (filtro==='TODAS'||row.estado===filtro) && `${row.nombre} ${row.email} ${row.telefono} ${row.referencia}`.toLowerCase().includes(busqueda.trim().toLowerCase()));
  const abrir = (row:Solicitud) => {setSelected(row);setPassword('');setChecked(false);setNueva('');setConfirmacion('');setAccion('enlace');setError('');setResultado('');};

  return <section className="lx-recovery-page">
    <header className="lx-recovery-head"><div><span className="lx-requests-eyebrow">ACCESO A LA PLATAFORMA</span><h1>Recuperación de cuentas</h1><p>Revisa las solicitudes y ayuda a cada persona a recuperar su acceso.</p></div>
      <button type="button" disabled={loading||busy} onClick={()=>{setError('');void load();}} className="lx-recovery-button"><RefreshCw size={16} className={loading?'lx-recovery-spin':''}/>{loading?'Cargando…':'Actualizar solicitudes'}</button>
    </header>
    <div className="lx-recovery-metrics" aria-label="Resumen de recuperaciones">
      {[{label:'Solicitudes recibidas',value:rows.length,icon:Inbox,tone:'cyan'},{label:'Pendientes de revisión',value:pendientes,icon:Clock3,tone:'amber'},{label:'Cuentas recuperadas',value:completadas,icon:CheckCircle2,tone:'green'}].map(({label,value,icon:Icon,tone})=><div className={`lx-recovery-metric is-${tone}`} key={label}><span><Icon size={21}/></span><div><small>{label}</small><strong>{loading?'—':value}</strong></div></div>)}
    </div>
    {error&&<div role="alert" className="lx-recovery-alert"><AlertCircle size={18}/><span>{error}</span></div>}
    {resultado&&<div role="status" className="lx-recovery-granted"><CheckCircle2 size={23}/><div><h2>Contraseña restablecida</h2><p>{resultado}</p></div></div>}
    {enlace&&<div role="status" className="lx-recovery-granted"><span className="lx-recovery-granted-icon"><Link2 size={23}/></span><div><span className="lx-requests-eyebrow">IDENTIDAD VERIFICADA</span><h2>El enlace de recuperación está listo</h2><p>Válido durante 15 minutos y para un solo uso. Entrégalo únicamente por el canal donde verificaste la identidad. Se muestra una sola vez y no se envía por correo.</p><label className="lx-recovery-link"><input aria-label="Enlace de recuperación autorizado" readOnly value={enlace}/><button type="button" onClick={async()=>{try{await navigator.clipboard.writeText(enlace);setCopiado(true);}catch{setError('Selecciona y copia el enlace del campo.');}}}>{copiado?<Check size={16}/>:<Copy size={16}/>}<span>{copiado?'Copiado':'Copiar enlace'}</span></button></label><button type="button" onClick={()=>setEnlace('')} className="lx-recovery-text-button">Ya entregué el enlace <Check size={14}/></button></div></div>}
    <div className={`lx-recovery-layout ${selected?'has-review':''}`}>
      <div className="lx-recovery-inbox">
        <div className="lx-recovery-toolbar"><label className="lx-recovery-search"><Search size={17}/><input aria-label="Buscar solicitudes de recuperación" placeholder="Buscar nombre, correo o código…" value={busqueda} onChange={e=>setBusqueda(e.target.value)}/></label><label className="lx-recovery-filter"><span className="sr-only">Estado de la solicitud</span><select aria-label="Estado de la solicitud" value={filtro} onChange={e=>setFiltro(e.target.value)}><option value="TODAS">Todos los estados</option>{Object.entries(estados).map(([key,label])=><option key={key} value={key}>{label}</option>)}</select></label></div>
        <div className="lx-recovery-list-caption"><strong>Solicitudes de acceso</strong><span>{visibles.length} {visibles.length===1?'solicitud':'solicitudes'}</span></div>
        {loading&&rows.length===0?<div className="lx-recovery-empty"><LoaderCircle size={30} className="lx-recovery-spin"/><h2>Cargando solicitudes</h2></div>:visibles.length===0?<div className="lx-recovery-empty"><span><KeyRound size={28}/></span><h2>{rows.length?'No encontramos coincidencias':'Todo al día'}</h2><p>{rows.length?'Prueba con otro nombre, correo o estado.':'Las solicitudes para recuperar cuentas aparecerán aquí.'}</p>{rows.length>0&&<button type="button" className="lx-recovery-text-button" onClick={()=>{setBusqueda('');setFiltro('TODAS');}}>Limpiar filtros</button>}</div>:visibles.map(row=><article key={row.referencia} className={`lx-recovery-row ${selected?.referencia===row.referencia?'is-selected':''}`}>
          <div className="lx-recovery-person"><span className="lx-recovery-avatar">{row.nombre.trim().split(/\s+/).slice(0,2).map(word=>word[0]).join('').toUpperCase()}</span><div><h2>{row.nombre}</h2><span className="lx-recovery-date">{fecha(row.creada)}</span></div><span className={`lx-recovery-status is-${row.estado.toLowerCase()}`}>{estados[row.estado]||row.estado}</span></div>
          <div className="lx-recovery-contact"><span><Mail size={14}/>{row.email}</span><span><Phone size={14}/>{row.telefono}</span></div>
          <div className="lx-recovery-row-footer"><span className="lx-recovery-reference" title={row.referencia}>Solicitud <span>{row.referencia}</span></span>{row.estado==='PENDIENTE'&&<button type="button" disabled={busy} onClick={()=>abrir(row)} className="lx-recovery-review-button">Revisar solicitud <ArrowRight size={15}/></button>}</div>
          {row.verificacion&&<details className="lx-recovery-history"><summary>Ver revisión del encargado</summary><p>{row.verificacion}</p><small>Responsable #{row.responsable}</small></details>}
        </article>)}
      </div>
      {selected?<aside className="lx-recovery-review"><header><span className="lx-recovery-step">REVISIÓN DE IDENTIDAD</span><button type="button" aria-label="Cerrar revisión" disabled={busy} onClick={()=>{setSelected(null);setPassword('');setNueva('');setConfirmacion('');}}><X size={18}/></button></header><h2 ref={reviewHeading} tabIndex={-1}>Verifica antes de autorizar</h2><p className="lx-recovery-review-person">{selected.nombre}<br/><span>{selected.email}</span></p><div className="lx-recovery-guidance"><ShieldCheck size={20}/><p>Usa un contacto ya registrado o un procedimiento autorizado. Los datos escritos en esta solicitud no prueban la identidad.</p></div>
        <form onSubmit={e=>{e.preventDefault();void resolver(true);}}>
          <label className="lx-recovery-checkbox"><input type="checkbox" checked={checked} disabled={busy} onChange={e=>setChecked(e.target.checked)}/><span>Confirmo que verifiqué la identidad por un medio independiente de los datos de esta solicitud.</span></label>
          <label className="lx-recovery-field">Cómo restablecer el acceso<select aria-label="Cómo restablecer el acceso" value={accion} disabled={busy} onChange={e=>{setAccion(e.target.value as 'enlace'|'password');setNueva('');setConfirmacion('');setError('');}}><option value="enlace">Autorizar enlace de recuperación</option><option value="password">Establecer nueva contraseña</option></select></label>
          {accion==='password'&&<>
            <p className="lx-recovery-password-note">La contraseña anterior está protegida y no puede consultarse. Puedes reemplazarla por una nueva.</p>
            <label className="lx-recovery-field">Nueva contraseña para el usuario<input type="password" autoComplete="new-password" required minLength={10} maxLength={72} value={nueva} disabled={busy} onChange={e=>setNueva(e.target.value)}/></label>
            <label className="lx-recovery-field">Confirma la nueva contraseña<input type="password" autoComplete="new-password" required minLength={10} maxLength={72} value={confirmacion} disabled={busy} onChange={e=>setConfirmacion(e.target.value)}/></label>
          </>}
          <label className="lx-recovery-field">Tu contraseña de administrador<input type="password" autoComplete="current-password" required maxLength={200} value={password} disabled={busy} onChange={e=>setPassword(e.target.value)}/></label>
          <button type="submit" disabled={busy||!checked||!password||(accion==='password'&&(!nueva||!confirmacion))} className="lx-recovery-primary"><KeyRound size={17}/>{busy?'Guardando…':accion==='password'?'Establecer nueva contraseña':'Autorizar enlace de recuperación'}</button>
          <div className="lx-recovery-secondary-actions"><button type="button" disabled={busy||!password} onClick={()=>void resolver(false)} className="lx-recovery-reject">Rechazar solicitud</button><button type="button" disabled={busy} onClick={()=>{setSelected(null);setPassword('');setNueva('');setConfirmacion('');}} className="lx-recovery-text-button">Cancelar</button></div>
        </form>
      </aside>:<aside className="lx-recovery-help"><span className="lx-recovery-help-icon"><ShieldCheck size={25}/></span><h2>Una recuperación segura, paso a paso</h2><ol><li><span>1</span><div><strong>Revisa la solicitud</strong><p>Localiza a la persona por nombre, correo o código.</p></div></li><li><span>2</span><div><strong>Confirma su identidad</strong><p>Contacta por un medio que ya conozcas y registra la comprobación.</p></div></li><li><span>3</span><div><strong>Entrega el enlace</strong><p>La persona elige su nueva contraseña. Tú no necesitas conocerla.</p></div></li></ol><div className="lx-recovery-help-note"><Clock3 size={16}/><span>El enlace vence en 15 minutos y solo se puede usar una vez.</span></div></aside>}
    </div>
  </section>;
}
