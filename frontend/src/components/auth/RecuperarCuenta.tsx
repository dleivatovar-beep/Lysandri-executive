import React, { useState } from 'react';
import { authService, getApiErrorMessage } from '../../services/authService';
interface Props { token: string; emailInicial?: string; onBack: () => void; onCambio: () => void; }
export const RecuperarCuenta: React.FC<Props> = ({ token, emailInicial = '', onBack, onCambio }) => {
 const [email,setEmail]=useState(emailInicial),[nombre,setNombre]=useState(''),[telefono,setTelefono]=useState('');
 const [modo,setModo]=useState<'recordada'|'manual'>('recordada');
 const [actual,setActual]=useState('');
 const cambiaClave=!!token||modo==='recordada';
 const [password,setPassword]=useState(''),[confirmacion,setConfirmacion]=useState('');
 const [enviando,setEnviando]=useState(false),[mensaje,setMensaje]=useState(''),[error,setError]=useState(''),[completado,setCompletado]=useState(false),[referencia,setReferencia]=useState('');
 const enviar=async(event:React.FormEvent)=>{
  event.preventDefault();if(enviando||completado)return;setError('');
  if(token&&(!/^[A-Za-z0-9_-]{43}$/.test(token))){setError('El enlace no es válido. Solicita ayuda al encargado.');return;}
  if(cambiaClave&&(password.length<10||new TextEncoder().encode(password).length>72)){setError('Usa una contraseña de al menos 10 caracteres y hasta 72 bytes.');return;}
  if(cambiaClave&&password!==confirmacion){setError('Las contraseñas no coinciden.');return;}
  if(!token&&modo==='recordada'&&password===actual){setError('Elige una contraseña diferente de la actual.');return;}
  setEnviando(true);
  try{
   if(token){await authService.restablecerPassword(token,password);setMensaje('Tu contraseña se actualizó. Inicia sesión con la nueva contraseña.');setPassword('');setConfirmacion('');onCambio();}
   else if(modo==='recordada'){await authService.cambiarConPasswordRecordada(email,actual,password);setMensaje('Tu contraseña se actualizó. Inicia sesión con la nueva contraseña.');setActual('');setPassword('');setConfirmacion('');onCambio();}
   else {const result=await authService.solicitarRecuperacionManual({nombre:nombre.trim(),email:email.trim().toLowerCase(),telefono:telefono.trim()});setMensaje(result.mensaje);setReferencia(result.referencia);}
   setCompletado(true);
  }catch(e){const status=(e as {response?:{status?:number}})?.response?.status;setError(!token&&modo==='recordada'&&(status===401||status===403)?'No pudimos verificar el correo y la contraseña. Solo sirve la contraseña que sigue vigente en tu cuenta.':getApiErrorMessage(e));}finally{setActual('');setEnviando(false);}
 };
 return <div>
  {!token&&!completado&&<>
   <div className="mb-5 flex flex-wrap gap-3" role="group" aria-label="Opciones de recuperación">
    <button type="button" disabled={enviando} aria-pressed={modo==='recordada'} className="lx-login-link text-sm" onClick={()=>{setModo('recordada');setError('');setActual('');setPassword('');setConfirmacion('');}}>Recuerdo mi contraseña</button>
    <button type="button" disabled={enviando} aria-pressed={modo==='manual'} className="lx-login-link text-sm" onClick={()=>{setModo('manual');setError('');setActual('');setPassword('');setConfirmacion('');}}>No recuerdo ninguna</button>
   </div>
   <p className="mb-5 text-sm">{modo==='recordada'?'Escribe la última contraseña que recuerdas. Si sigue vigente, podrás cambiarla sin correo ni aprobación de otra persona.':'El encargado verificará tu identidad antes de autorizar el cambio. No escribas contraseñas ni envíes documentos en la solicitud.'}</p>
  </>}
  {error&&<div role="alert" className="lx-login-alert is-error mb-5 px-4 py-3 text-sm">{error}</div>}
  {mensaje&&<div role="status" className="lx-login-alert is-success mb-5 px-4 py-3 text-sm">{mensaje}{referencia&&<p className="mt-3 break-all">Código de solicitud: <strong>{referencia}</strong></p>}</div>}
  {!completado&&<form onSubmit={enviar} className="lx-login-form space-y-4">
   {!token&&<>
    {modo==='manual'&&<div className="lx-login-field"><label htmlFor="recNombre" className="mb-1.5 block text-xs font-semibold">Nombres y apellidos</label><input id="recNombre" required maxLength={150} autoComplete="name" value={nombre} disabled={enviando} onChange={e=>setNombre(e.target.value)} className="h-12 w-full px-4 text-sm"/></div>}
    <div className="lx-login-field"><label htmlFor="recCorreo" className="mb-1.5 block text-xs font-semibold">Correo registrado de tu cuenta</label><input id="recCorreo" type="email" required maxLength={150} autoComplete="email" value={email} disabled={enviando} onChange={e=>setEmail(e.target.value)} className="h-12 w-full px-4 text-sm"/></div>
    {modo==='manual'&&<div className="lx-login-field"><label htmlFor="recTelefono" className="mb-1.5 block text-xs font-semibold">Teléfono de contacto</label><input id="recTelefono" type="tel" required pattern="[+0-9 ()-]{7,30}" maxLength={30} autoComplete="tel" value={telefono} disabled={enviando} onChange={e=>setTelefono(e.target.value)} className="h-12 w-full px-4 text-sm"/></div>}
   </>}
   {!token&&modo==='recordada'&&<div className="lx-login-field"><label htmlFor="recActual" className="mb-1.5 block text-xs font-semibold">Última contraseña que recuerdas</label><input id="recActual" type="password" required maxLength={200} autoComplete="current-password" value={actual} disabled={enviando} onChange={e=>setActual(e.target.value)} className="h-12 w-full px-4 text-sm"/></div>}
   {cambiaClave&&<>
    <div className="lx-login-field"><label htmlFor="nuevaClave" className="mb-1.5 block text-xs font-semibold">Nueva contraseña</label><input id="nuevaClave" type="password" required minLength={10} autoComplete="new-password" value={password} disabled={enviando} onChange={e=>setPassword(e.target.value)} className="h-12 w-full px-4 text-sm"/></div>
    <div className="lx-login-field"><label htmlFor="confirmarClave" className="mb-1.5 block text-xs font-semibold">Confirma la nueva contraseña</label><input id="confirmarClave" type="password" required minLength={10} autoComplete="new-password" value={confirmacion} disabled={enviando} onChange={e=>setConfirmacion(e.target.value)} className="h-12 w-full px-4 text-sm"/></div>
   </>}
   <button type="submit" disabled={enviando} className="lx-login-submit mt-6 flex h-12 w-full items-center justify-center text-sm font-bold">{enviando?'Procesando...':cambiaClave?'Guardar nueva contraseña':'Solicitar recuperación de cuenta'}</button>
  </form>}
  <button type="button" disabled={enviando} onClick={onBack} className="lx-login-link mt-5 text-sm">Volver a iniciar sesión</button>
 </div>;
};
