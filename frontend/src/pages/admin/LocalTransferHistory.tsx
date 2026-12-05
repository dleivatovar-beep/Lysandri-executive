import { useEffect, useState } from 'react';
import { apiClient } from '../../services/api';
import { getApiErrorMessage } from '../../services/authService';
type Registro = { codigoOrden: string; total: number; moneda: string; nombre: string; programas: string; fecha: string };
export function LocalTransferHistory() {
 const [items,setItems]=useState<Registro[]>([]),[visible,setVisible]=useState(false),[error,setError]=useState('');
 const cargar=async()=>{try {const r=await apiClient.get<Registro[]>('/local/transferencias');setItems(r.data);setVisible(true);setError('');}catch(e:any){if(e.response?.status===404){setVisible(false);return;}setError(getApiErrorMessage(e));}};
 useEffect(()=>{void cargar();},[]);
 if(!visible&&!error)return null;
 return <section className="rounded-xl border border-slate-600 p-5 space-y-3" aria-label="Verificaciones locales de Interbank"><h2 className="text-xl font-semibold">Verificaciones locales de Interbank</h2><p>Solo recorrido de prueba. Estos registros no son ventas ni depósitos recibidos y no pueden aprobarse como pagos.</p><button type="button" onClick={()=>void cargar()}>Actualizar verificaciones</button>{error&&<p role="alert">{error}</p>}{items.length===0?<p>No hay verificaciones registradas.</p>:<div className="overflow-x-auto"><table className="w-full text-sm"><thead><tr><th className="p-2 text-left">Código</th><th className="p-2 text-left">Cliente y cursos</th><th className="p-2 text-left">Importe referencial</th><th className="p-2 text-left">Estado</th></tr></thead><tbody>{items.map(i=><tr key={i.codigoOrden}><td className="p-2">{i.codigoOrden}</td><td className="p-2">{i.nombre}<br/>{i.programas}</td><td className="p-2">{Number(i.total).toFixed(2)} {i.moneda}</td><td className="p-2">Verificación guardada</td></tr>)}</tbody></table></div>}</section>;
}
