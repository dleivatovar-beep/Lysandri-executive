export type TierLevel = 'ESSENTIAL' | 'ADVANCED' | 'ENTERPRISE';

export type UserRole = 'ESTUDIANTE' | 'INSTRUCTOR' | 'ADMIN' | 'CONTABILIDAD' | 'GERENTE';

export type ActiveView =
  | 'MARKETPLACE'
  | 'MY_COURSES'
  | 'PROGRESS'
  | 'CHAT'
  | 'LIBROS'
  | 'INSTRUCTOR_DASHBOARD'
  | 'MANAGE_COURSES'
  | 'CONTENT'
  | 'STUDENTS'
  | 'ADMIN_DASHBOARD'
  | 'ADMIN_IA'
  | 'USERS'
  | 'ENROLLMENTS'
  | 'INFORMATION_REQUESTS'
  | 'REPORTS'
  | 'ACCOUNTING'
  | 'MANUAL_PAYMENTS'
  | 'IN_COMPANY'
  | 'LOGIN';

export interface CourseModule {
  id?: string;
  titulo: string;
  duracion: string;
  temas: string[];
  entregable?: string;
}

export interface ProgramaEjecutivo {
  id: string;
  programId: number;
  title: string;
  price?: number;
  currency?: string;
  coverUrl?: string;
  slug: string;
  description: string;
  category: string;
  tier: TierLevel;
  tags: string[];
  duration?: string;
  instructor?: string;
  modalidad?: string;
  isDemo?: boolean;
  syllabus?: CourseModule[];
  isDemo?: boolean;
  isSample?: boolean;
  origin?: 'BACKEND' | 'SAMPLE';
  activo?: boolean;
  precioAprobado?: boolean;
  verificacionTransferencia?: boolean;
  transferenciaDisponible?: boolean;
  pagoOnlineDisponible?: boolean;
  esGratuito?: boolean;
  moodleVerificado?: boolean;
  disponibleParaCompra?: boolean;
  disponibilidadVerificada?: boolean;
  moodleCourseId?: number | null;
  noDisponible?: boolean;
  motivoNoDisponible?: string;
}

// Alias de compatibilidad arquitectónica
export type Playbook = ProgramaEjecutivo;

export interface Category {
  id: string;
  name: string;
  count: number;
  iconName: string;
}

export interface UserProfile {
  id: string;
  name: string;
  role: UserRole;
  jobTitle: string;
  company: string;
  avatarUrl: string;
}

export interface AuthUser {
  id: number;
  nombre: string;
  email: string;
  rol: UserRole;
}

export interface AuthResponse extends AuthUser {
  token: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  nombre: string;
  apellidos: string;
  email: string;
  password: string;
  telefono?: string;
  aceptaTerminos: boolean;
  aceptaPrivacidad: boolean;
  version: string;
}

export interface ApiErrorResponse {
  timestamp?: string;
  status?: number;
  error?: string;
  message?: string;
  errors?: Record<string, string>;
  details?: Record<string, string>;
}

export interface UsuarioResponse {
  idUser: number;
  nombres: string;
  apellidos: string;
  email: string;
  telefono?: string;
  rol: UserRole;
  activo?: boolean;
}

export interface MoodleCourseVerification {
  status: 'VERIFICADO' | 'NO_ENCONTRADO' | 'SIN_VINCULACION' | 'NO_DISPONIBLE' | 'PENDIENTE_VERIFICACION';
  moodleCourseId?: number | null;
  courseFullName?: string | null;
  courseShortName?: string | null;
  detalle?: string | null;
  verificadoEn?: string | null;
}

export interface ProgramaResponse {
  idPrograma: number;
  idInstructorDni?: string;
  nombreInstructor?: string;
  tituloPrograma?: string;
  titulo?: string;
  subtitulo?: string;
  descripcionCorta?: string;
  descripcionDetallada?: string;
  imagenPortadaUrl?: string;
  instructorNombre?: string;
  nivel?: string;
  duracionHoras?: number;
  slug?: string;
  precio?: number;
  moneda?: string;
  moodleCourseId?: number;
  moodleCourseNombre?: string;
  moodleVerificado?: boolean;
  moodleVerificadoEn?: string;
  moodleUltimoIntentoEn?: string;
  moodleEstadoVerificacion?: 'VERIFICADO' | 'NO_ENCONTRADO' | 'SIN_VINCULACION' | 'NO_DISPONIBLE' | 'PENDIENTE_VERIFICACION';
  moodleVerificacionExpirada?: boolean;
  desvincularMoodle?: boolean;
  activo?: boolean;
  precioAprobado?: boolean;
  verificacionTransferencia?: boolean;
  transferenciaDisponible?: boolean;
  pagoOnlineDisponible?: boolean;
  esGratuito?: boolean;
  disponibleParaCompra?: boolean;
  motivoNoDisponible?: string;
  duracionPrograma?: string;
  tipoPrograma?: string;
  level?: string;
  fechaInicioGlobal?: string;
  fechaFinalGlobal?: string;
  requisitos?: string;
  metodologia?: string;
  descripcion?: string;
  coverUrl?: string;
  modalidad?: string;
  syllabus?: CourseModule[];
  isDemo?: boolean;
  isSample?: boolean;
  origin?: 'BACKEND' | 'SAMPLE';
  noDisponible?: boolean;
}

export interface InscripcionRequest {
  programaId: number;
  usuarioId?: number;
}

export interface InscripcionResponse {
  id: number;
  usuarioId: number;
  nombreEstudiante: string;
  programaId: number;
  tituloPrograma: string;
  fechaInscripcion: string;
  estado: string;
  docenteId?: number | null;
  nombreDocente?: string | null;
  revision?: number;
}

export interface EstudianteInscritoResponse {
  idInscripcion: number;
  usuarioId: number;
  nombres: string;
  apellidos: string;
  email: string;
  telefono?: string;
  programaId: number;
  tituloPrograma: string;
  fechaInscripcion: string;
  estado: string;
  porcentajeProgreso: number;
}

export interface UsuarioRequest {
  nombres: string;
  apellidos: string;
  email: string;
  passw: string;
  telefono?: string;
  rol: UserRole;
}

export interface LeccionRequest {
  titulo: string;
  descripcion?: string;
  contenidoUrl?: string;
  duracionMinutos?: number;
  orden: number;
}

export interface LeccionResponse {
  id: number;
  programaId: number;
  titulo: string;
  descripcion?: string;
  contenidoUrl?: string;
  duracionMinutos?: number;
  orden: number;
}

export interface ProgresoResponse {
  id: number;
  usuarioId: number;
  leccionId: number;
  completado: boolean;
  fechaCompletado?: string;
}

export interface ProgresoPorcentajeResponse {
  programaId: number;
  totalLecciones: number;
  leccionesCompletadas: number;
  porcentaje: number;
}

export interface ChatMessage {
  id: string;
  sessionId: string;
  sender: 'USER' | 'ASSISTANT';
  content: string;
  timestamp: string;
  sources?: string[];
  fuentes?: string[];
  isError?: boolean;
}

export interface ChatRequest {
  mensaje: string;
}

export interface ChatResponse {
  respuesta?: string;
  mensaje?: string;
  response?: string;
  content?: string;
  fuentes?: Array<string | { titulo?: string; seccion?: string; version?: string; estado?: string; idDocumento?: number; url?: string }>;
  sources?: Array<string | { titulo?: string; seccion?: string; version?: string; estado?: string; idDocumento?: number; url?: string }>;
}


export type SolicitudInformacionEstado =
  | 'PENDIENTE'
  | 'CONTACTADA'
  | 'CERRADA';

export interface SolicitudInformacionRequest {
  nombreCompleto: string;
  email: string;
  telefono?: string;
  empresa?: string;
  cargo?: string;
  mensaje?: string;
  idPrograma?: number;
}

export interface SolicitudInformacionResponse {
  idSolicitud: number;
  nombreCompleto: string;
  nombres?: string;
  apellidos?: string;
  email: string;
  telefono: string;
  estado: SolicitudInformacionEstado;
  fechaSolicitud: string;
  fechaActualizacion?: string;
  empresa?: string;
  cargo?: string;
  mensaje?: string;
  idPrograma?: number;
}
