import { apiClient } from './api';
export type CategoriaSoporte='INSCRIPCION'|'PAGO'|'ACCESO'|'AULA_VIRTUAL'|'CERTIFICADO'|'RECLAMO'|'GENERAL';
export type EstadoSoporte='PENDIENTE'|'EN_ATENCION'|'RESUELTA'|'CERRADA';
export const categoriasSoporte:Record<CategoriaSoporte,string>={INSCRIPCION:'Inscripción',PAGO:'Pagos y comprobantes',ACCESO:'Acceso y contraseña',AULA_VIRTUAL:'Aula virtual',CERTIFICADO:'Certificados',RECLAMO:'Reclamo',GENERAL:'Otra consulta'};
export const estadosSoporte:Record<EstadoSoporte,string>={PENDIENTE:'Pendiente',EN_ATENCION:'En atención',RESUELTA:'Resuelta',CERRADA:'Cerrada'};
export interface SolicitudSoporte {id:number;referencia:string;idUsuario:number|null;categoria:CategoriaSoporte;area:string;estado:EstadoSoporte;nombre:string;email:string;telefono?:string;mensaje:string;respuesta:string;creada:string;actualizada:string;version:number}
export interface RecepcionSoporte {referencia:string;estado:EstadoSoporte;tokenSeguimiento?:string|null}
export interface CompraSoporte {referencia:string;pago:string;aula:string;programas:string[]}
export const customerSupportService={
 async crear(body:{categoria:CategoriaSoporte;nombre:string;email:string;telefono:string;mensaje:string;consentimiento:boolean}):Promise<RecepcionSoporte>{return (await apiClient.post('/atencion/solicitudes',body)).data;},
 async propias():Promise<SolicitudSoporte[]>{return (await apiClient.get('/atencion/mis-solicitudes')).data;},
 async compras():Promise<CompraSoporte[]>{return (await apiClient.get('/atencion/mis-compras')).data;},
 async seguimiento(referencia:string,token?:string|null):Promise<SolicitudSoporte>{return (await apiClient.get('/atencion/seguimiento/'+encodeURIComponent(referencia),{headers:token?{'X-Support-Token':token}:{}})).data;},
 async listar():Promise<SolicitudSoporte[]>{return (await apiClient.get('/atencion/administracion/solicitudes')).data;},
 async actualizar(s:SolicitudSoporte,estado:EstadoSoporte,respuesta:string):Promise<SolicitudSoporte>{return (await apiClient.patch('/atencion/administracion/solicitudes/'+encodeURIComponent(s.referencia),{estado,respuesta,version:s.version})).data;},
};
