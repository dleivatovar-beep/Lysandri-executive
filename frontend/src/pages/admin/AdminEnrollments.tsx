import React, {useCallback, useEffect, useMemo, useRef, useState} from 'react';
import {RefreshCw, UserPlus, BookOpen, UserCheck, Trash2, Pencil} from 'lucide-react';
import {academicService} from '../../services/academicService';
import {getApiErrorMessage} from '../../services/authService';
import {InscripcionResponse, ProgramaResponse, UsuarioRequest, UsuarioResponse} from '../../types';

const empty:UsuarioRequest={nombres:'',apellidos:'',email:'',telefono:'',passw:'',rol:'ESTUDIANTE'};
const control='w-full rounded-xl border border-slate-300 bg-white p-3 text-sm text-slate-900 dark:border-slate-700 dark:bg-slate-900 dark:text-white';
const button='lx-admin-primary rounded-xl px-4 py-3 text-sm font-bold disabled:opacity-50 disabled:cursor-not-allowed';
const name=(u:UsuarioResponse)=>`${u.nombres} ${u.apellidos}`.trim();
export const AdminEnrollments:React.FC=()=>{
 const [users,setUsers]=useState<UsuarioResponse[]>([]),[programs,setPrograms]=useState<ProgramaResponse[]>([]),[rows,setRows]=useState<InscripcionResponse[]>([]);
 const [loading,setLoading]=useState(true),[ready,setReady]=useState(false),[busy,setBusy]=useState(false),[notice,setNotice]=useState<{error:boolean;text:string}|null>(null);
 const lock=useRef(false);
 const [editing,setEditing]=useState<InscripcionResponse|null>(null),[editStudent,setEditStudent]=useState(''),[editProgram,setEditProgram]=useState('');
 const [user,setUser]=useState(empty),[student,setStudent]=useState(''),[program,setProgram]=useState(''),[enrollment,setEnrollment]=useState(''),[teacher,setTeacher]=useState('');
 const load=useCallback(async()=>{setLoading(true);setNotice(null);const resource=async<T,>(request:Promise<T>,label:string):Promise<T>=>{try{return await request;}catch(e){throw new Error(`No se pudieron cargar ${label}. ${getApiErrorMessage(e)}`);}};try{const [u,p,i]=await Promise.all([resource(academicService.getUsers(),'las cuentas'),resource(academicService.getAllProgramsAdmin(),'los programas'),resource(academicService.getEnrollments(),'las inscripciones')]);setUsers(u);setPrograms(p.filter(x=>x.activo!==false));setRows(i);setEditing(null);setReady(true);}catch(e){setReady(false);setNotice({error:true,text:getApiErrorMessage(e)});}finally{setLoading(false);}},[]);
 useEffect(()=>{void load();},[load]);
 const students=useMemo(()=>users.filter(u=>u.activo!==false&&['CLIENTE','ESTUDIANTE'].includes(String(u.rol))),[users]);
 const teachers=useMemo(()=>users.filter(u=>u.activo!==false&&['INSTRUCTOR','DOCENTE'].includes(String(u.rol))),[users]);
 const selected=rows.find(i=>i.id===Number(enrollment));
 const duplicate=rows.some(i=>i.usuarioId===Number(student)&&i.programaId===Number(program));
 async function perform(action:()=>Promise<void>){if(lock.current)return;lock.current=true;setBusy(true);setNotice(null);try{await action();}catch(e){setNotice({error:true,text:getApiErrorMessage(e)});}finally{lock.current=false;setBusy(false);}}
 function replace(i:InscripcionResponse){setRows(old=>old.map(x=>x.id===i.id?i:x));}
 const create=(e:React.FormEvent)=>{e.preventDefault();void perform(async()=>{const u=await academicService.createUser({...user,nombres:user.nombres.trim(),apellidos:user.apellidos.trim(),email:user.email.trim().toLowerCase(),telefono:user.telefono?.trim()});setUsers(old=>[u,...old]);setStudent(String(u.idUser));setUser({...empty});setNotice({error:false,text:'Cuenta ejecutiva creada. Ya puedes inscribirla en un programa.'});});};
 const enroll=(e:React.FormEvent)=>{e.preventDefault();if(duplicate)return;void perform(async()=>{const i=await academicService.enroll({usuarioId:Number(student),programaId:Number(program)});setRows(old=>[i,...old]);setEnrollment(String(i.id));setNotice({error:false,text:'Inscripción registrada y guardada correctamente.'});});};
 const assign=(e:React.FormEvent)=>{e.preventDefault();if(!selected)return;void perform(async()=>{const i=await academicService.assignTeacher(selected.id,Number(teacher),selected.revision??0);replace(i);setNotice({error:false,text:'Docente asignado. El cambio quedó guardado.'});});};
 const remove=(i:InscripcionResponse)=>{if(!window.confirm(`Retirar al docente de ${i.nombreEstudiante} en ${i.tituloPrograma}? La inscripción se conservará.`))return;void perform(async()=>{replace(await academicService.removeTeacher(i.id,i.revision??0));setNotice({error:false,text:'Docente retirado. La inscripción se conserva.'});});};
 const edit=(i:InscripcionResponse)=>{setEditing(i);setEditStudent(String(i.usuarioId));setEditProgram(String(i.programaId));};
 const editDuplicate=!!editing&&rows.some(i=>i.id!==editing.id&&i.usuarioId===Number(editStudent)&&i.programaId===Number(editProgram));
 const saveEdit=(e:React.FormEvent)=>{e.preventDefault();if(!editing||editDuplicate)return;void perform(async()=>{replace(await academicService.updateEnrollment(editing.id,Number(editStudent),Number(editProgram),editing.revision??0));setEditing(null);setNotice({error:false,text:'Inscripción actualizada y guardada correctamente.'});});};
 const deleteRow=(i:InscripcionResponse)=>{if(!window.confirm(`Eliminar la inscripción de ${i.nombreEstudiante} en ${i.tituloPrograma}? Se retirará del registro activo y se conservará su historial. La cuenta del ejecutivo no se elimina.`))return;void perform(async()=>{await academicService.deleteEnrollment(i.id,i.revision??0);setRows(old=>old.filter(x=>x.id!==i.id));if(editing?.id===i.id)setEditing(null);if(enrollment===String(i.id))setEnrollment('');setNotice({error:false,text:'Inscripción eliminada del registro activo. La cuenta del ejecutivo se conserva.'});});};
 return <section className="lx-admin-page lx-admin-enrollment-page">
  <header className="lx-admin-pagehead"><div className="lx-admin-pagehead-copy"><h1>Inscripciones y asignaciones</h1><p>Registra ejecutivos en los programas y organiza su acompañamiento docente.</p></div><button type="button" aria-label="Actualizar inscripciones" disabled={busy||loading} onClick={()=>void load()} className={button}><RefreshCw size={16}/> Actualizar</button></header>
  {notice&&<div role={notice.error?'alert':'status'} className={`fixed bottom-6 right-6 z-50 max-w-md rounded-xl border p-4 shadow-xl ${notice.error?'border-rose-500 bg-rose-950 text-white':'border-emerald-500 bg-emerald-950 text-white'}`}><p>{notice.text}</p><button type="button" className="mt-2 underline" onClick={()=>setNotice(null)}>Cerrar aviso</button></div>}
  <p className="mb-6 text-sm text-slate-500 dark:text-slate-400">La inscripción registra el vínculo con el programa. La confirmación del pago y el acceso al aula siguen sus procesos correspondientes.</p>
  {loading&&<p role="status">Cargando inscripciones…</p>}
  {!loading&&!ready&&<p role="alert">Los datos no están disponibles. Presiona Actualizar para volver a intentarlo.</p>}
  <fieldset disabled={busy||loading||!ready} className="min-w-0 space-y-6 disabled:opacity-60">
   <div className="grid gap-6 xl:grid-cols-3">
    <form onSubmit={create} className="space-y-4 rounded-2xl border border-slate-300 p-5 dark:border-slate-700"><h2 className="flex gap-2 text-lg font-bold"><UserPlus/>Crear ejecutivo</h2>
     {(['nombres','apellidos','email','telefono','passw'] as const).map(key=><label className="block space-y-2 text-sm" key={key}><span>{{nombres:'Nombres',apellidos:'Apellidos',email:'Correo electrónico',telefono:'Teléfono',passw:'Contraseña (mínimo 10 caracteres)'}[key]}</span><input className={control} required={key!=='telefono'} type={key==='passw'?'password':key==='email'?'email':key==='telefono'?'tel':'text'} autoComplete={key==='passw'?'new-password':'off'} minLength={key==='passw'?10:undefined} maxLength={key==='passw'?72:key==='email'?150:100} value={user[key]??''} onChange={e=>setUser({...user,[key]:e.target.value})}/></label>)}
     <button className={button} type="submit">Crear cuenta ejecutiva</button>
    </form>
    <form onSubmit={enroll} className="space-y-4 rounded-2xl border border-slate-300 p-5 dark:border-slate-700"><h2 className="flex gap-2 text-lg font-bold"><BookOpen/>Inscribir en un programa</h2>
     <label className="block space-y-2 text-sm"><span>Ejecutivo</span><select aria-label="Ejecutivo" required className={control} value={student} onChange={e=>setStudent(e.target.value)}><option value="">Selecciona una cuenta</option>{students.map(u=><option key={u.idUser} value={u.idUser}>{name(u)} · {u.email}</option>)}</select></label>
     <label className="block space-y-2 text-sm"><span>Programa</span><select aria-label="Programa" required className={control} value={program} onChange={e=>setProgram(e.target.value)}><option value="">Selecciona un programa</option>{programs.map(p=><option key={p.idPrograma} value={p.idPrograma}>{p.tituloPrograma??p.titulo}</option>)}</select></label>
     {duplicate&&<p role="status" className="text-sm text-amber-600">Esta cuenta ya está inscrita en el programa.</p>}
     {!students.length&&<p className="text-sm">No hay cuentas ejecutivas activas.</p>}
     <button className={button} type="submit" disabled={!student||!program||duplicate}>Registrar inscripción</button>
    </form>
    <form onSubmit={assign} className="space-y-4 rounded-2xl border border-slate-300 p-5 dark:border-slate-700"><h2 className="flex gap-2 text-lg font-bold"><UserCheck/>Asignar docente</h2>
     <label className="block space-y-2 text-sm"><span>Inscripción registrada</span><select aria-label="Inscripción registrada" required className={control} value={enrollment} onChange={e=>setEnrollment(e.target.value)}><option value="">Selecciona una inscripción</option>{rows.map(i=><option key={i.id} value={i.id}>{i.nombreEstudiante} · {i.tituloPrograma}</option>)}</select></label>
     <label className="block space-y-2 text-sm"><span>Docente</span><select aria-label="Docente" required className={control} value={teacher} onChange={e=>setTeacher(e.target.value)}><option value="">Selecciona un docente</option>{teachers.map(u=><option key={u.idUser} value={u.idUser}>{name(u)} · {u.email}</option>)}</select></label>
     {!teachers.length&&<p className="text-sm">No hay cuentas docentes activas para asignar.</p>}
     <button className={button} disabled={!selected||!teacher||selected.docenteId===Number(teacher)} type="submit">Guardar asignación</button>
    </form>
   </div>
   <article className="rounded-2xl border border-slate-300 p-5 dark:border-slate-700"><h2 className="mb-4 text-lg font-bold">Inscripciones registradas ({rows.length})</h2>
    {editing&&<form onSubmit={saveEdit} className="mb-5 space-y-4 rounded-xl border border-cyan-500 p-4" aria-label="Editar inscripción">
     <h3 className="font-bold">Editar inscripción de {editing.nombreEstudiante}</h3>
     <label className="block space-y-2"><span>Ejecutivo de la inscripción</span><select aria-label="Ejecutivo de la inscripción" className={control} required value={editStudent} onChange={e=>setEditStudent(e.target.value)}><option value="">Selecciona una cuenta activa</option>{students.map(u=><option key={u.idUser} value={u.idUser}>{name(u)} · {u.email}</option>)}</select></label>
     <label className="block space-y-2"><span>Programa de la inscripción</span><select aria-label="Programa de la inscripción" className={control} required value={editProgram} onChange={e=>setEditProgram(e.target.value)}><option value="">Selecciona un programa activo</option>{programs.map(p=><option key={p.idPrograma} value={p.idPrograma}>{p.tituloPrograma??p.titulo}</option>)}</select></label>
     {Number(editProgram)!==editing.programaId&&editing.docenteId&&<p className="text-sm">Al cambiar el programa se retirará la asignación docente actual. Podrás asignar un docente al nuevo programa.</p>}
     {editDuplicate&&<p role="alert">Esta cuenta ya está inscrita en ese programa.</p>}
     <div className="flex gap-3"><button type="submit" className={button} disabled={!editStudent||!editProgram||editDuplicate}>Guardar cambios</button><button type="button" onClick={()=>setEditing(null)}>Cancelar edición</button></div>
    </form>}
    {!rows.length?<p>No hay inscripciones registradas.</p>:<div className="overflow-x-auto"><table className="w-full text-left text-sm"><thead><tr>{['Ejecutivo','Programa','Estado','Docente','Fecha','Acciones'].map(h=><th key={h} className="p-3">{h}</th>)}</tr></thead><tbody>{rows.map(i=><tr key={i.id} className="border-t border-slate-300 dark:border-slate-700"><td className="p-3">{i.nombreEstudiante}</td><td className="p-3">{i.tituloPrograma}</td><td className="p-3">{i.estado==='REGISTRADA'?'Registrada':i.estado}</td><td className="p-3">{i.nombreDocente||'Sin asignar'}</td><td className="p-3">{i.fechaInscripcion?new Date(i.fechaInscripcion).toLocaleDateString('es-PE'):'—'}</td><td className="p-3"><div className="flex flex-wrap gap-3"><button type="button" aria-label={`Editar inscripción de ${i.nombreEstudiante}`} className="flex items-center gap-2 text-cyan-500" onClick={()=>edit(i)}><Pencil size={16}/>Editar</button><button type="button" aria-label={`Eliminar inscripción de ${i.nombreEstudiante}`} className="flex items-center gap-2 text-rose-500" onClick={()=>deleteRow(i)}><Trash2 size={16}/>Eliminar</button>{i.docenteId&&<button type="button" aria-label={`Retirar docente de ${i.nombreEstudiante}`} className="flex gap-2 text-rose-500" onClick={()=>remove(i)}><Trash2 size={16}/>Retirar docente</button>}</div></td></tr>)}</tbody></table></div>}
   </article>
  </fieldset>
 </section>;
};
