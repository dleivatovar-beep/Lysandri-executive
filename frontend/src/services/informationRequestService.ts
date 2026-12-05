import {SolicitudInformacionEstado,SolicitudInformacionRequest,SolicitudInformacionResponse} from '../types';
import {apiClient} from './api';
type Registro=SolicitudInformacionResponse&{fechaCreacion?:string};
const normalizar=(s:Registro):SolicitudInformacionResponse=>({...s,fechaSolicitud:s.fechaSolicitud||s.fechaCreacion||''});
export const informationRequestService={
 async create(data:SolicitudInformacionRequest):Promise<SolicitudInformacionResponse>{return normalizar((await apiClient.post<Registro>('/solicitudes-informacion',data)).data);},
 async createAccessRequest(data:SolicitudInformacionRequest):Promise<SolicitudInformacionResponse>{return this.create(data);},
 async getAll(estado?:SolicitudInformacionEstado):Promise<SolicitudInformacionResponse[]>{return (await apiClient.get<Registro[]>('/admin/solicitudes-informacion',{params:estado?{estado}:undefined})).data.map(normalizar);},
 async getById(id:number):Promise<SolicitudInformacionResponse>{return normalizar((await apiClient.get<Registro>(`/admin/solicitudes-informacion/${id}`)).data);},
 async updateStatus(id:number,estado:SolicitudInformacionEstado):Promise<SolicitudInformacionResponse>{return normalizar((await apiClient.patch<Registro>(`/admin/solicitudes-informacion/${id}/estado`,null,{params:{estado}})).data);},
 async remove(id:number):Promise<void>{await apiClient.delete(`/admin/solicitudes-informacion/${id}`);},
};
