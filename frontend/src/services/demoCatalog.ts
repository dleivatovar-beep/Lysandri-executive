import { Playbook, ProgramaResponse } from '../types';
import { toCatalogCourse } from './courseCatalog';

// Catálogo local para recorrer la interfaz y el checkout de prueba en desarrollo.
// IDs reservados por el flujo de compra de práctica (1001–1006).
const demoPrograms: ProgramaResponse[] = [
  { idPrograma: 1001, titulo: 'Inteligencia Artificial para Directivos & C-Suite', nivel: 'ENTERPRISE', precio: 950, moneda: 'USD', duracionPrograma: '6 semanas' },
  { idPrograma: 1002, titulo: 'Ciberseguridad & Protección Antifraude para Empresas', nivel: 'ADVANCED', precio: 899, moneda: 'USD', duracionPrograma: '8 semanas' },
  { idPrograma: 1003, titulo: 'Gestión Financiera Estratégica & Optimización de Costos', nivel: 'ENTERPRISE', precio: 950, moneda: 'USD', duracionPrograma: '6 semanas' },
  { idPrograma: 1004, titulo: 'Automatización de Procesos con Herramientas No-Code', nivel: 'ESSENTIAL', precio: 799, moneda: 'USD', duracionPrograma: '4 semanas' },
  { idPrograma: 1005, titulo: 'Transformación Digital & Liderazgo de Negocios', nivel: 'ADVANCED', precio: 899, moneda: 'USD', duracionPrograma: '6 semanas' },
  { idPrograma: 1006, titulo: 'Dirección Estratégica & Negociación para Alta Gerencia', nivel: 'ESSENTIAL', precio: 799, moneda: 'USD', duracionPrograma: '4 semanas' },
];

export const demoCatalog: Playbook[] = demoPrograms.map((program) => ({
  ...toCatalogCourse(program),
  isDemo: true,
}));
