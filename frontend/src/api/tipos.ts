// ════════════════════════════════════════════════════════════════════════════════════════════
// Tipos de la API de RaízA3.
//
// 📘 Son el reflejo de los DTO del backend (uy.raiza3.*.aplicacion.dto). Están escritos a mano
//    a propósito: así se ve exactamente qué consume esta pantalla y el editor avisa cuando el
//    backend cambia algo.
//
// ⏳ ENTREGA 2: generarlos desde el OpenAPI que publica springdoc (/v3/api-docs) con
//    openapi-typescript. Mientras el contrato siga moviéndose, mantenerlos a mano es más
//    liviano que configurar la generación.
//
// 💡 Los nombres están en español porque el dominio y la API están en español. Traducir acá
//    obligaría a mantener un diccionario mental entre lo que dice la API y lo que dice el
//    código, que es la forma más rápida de introducir errores tontos.
// ════════════════════════════════════════════════════════════════════════════════════════════

export type Rubro = 'SOFTWARE' | 'INDUSTRIA_AGRO' | 'GESTION_SERVICIOS';
export type TipoA3 = 'MEJORA' | 'NO_CONFORMIDAD';
export type EstadoA3 = 'BORRADOR' | 'ANALISIS' | 'IMPLEMENTACION' | 'SEGUIMIENTO' | 'CERRADO';
export type EstadoAccion = 'PENDIENTE' | 'EN_CURSO' | 'COMPLETADA';
export type SentidoMetrica = 'MENOR_ES_MEJOR' | 'MAYOR_ES_MEJOR';
export type DecisionCierre = 'ESTANDARIZAR' | 'ITERAR';
export type Severidad = 'ALTA' | 'MEDIA' | 'BAJA';
export type EstadoObservacion = 'PENDIENTE' | 'ACEPTADA' | 'DESCARTADA';

export type Seccion =
  | 'ANTECEDENTES'
  | 'SITUACION_ACTUAL'
  | 'OBJETIVO'
  | 'CAUSA_RAIZ'
  | 'CONTRAMEDIDAS'
  | 'PLAN'
  | 'SEGUIMIENTO';

/** El orden del ciclo PDCA. El backend no deja saltear etapas ni volver atrás. */
export const ESTADOS: EstadoA3[] = ['BORRADOR', 'ANALISIS', 'IMPLEMENTACION', 'SEGUIMIENTO', 'CERRADO'];

export interface Sesion {
  token: string;
  usuarioId: string;
  nombre: string;
  email: string;
}

export interface Equipo {
  id: string;
  nombre: string;
  rubro: Rubro;
  rolDelUsuario: 'ADMIN' | 'MIEMBRO';
  cantidadDeMiembros: number;
}

export interface Miembro {
  id: string;
  nombre: string;
  email: string;
  rol: 'ADMIN' | 'MIEMBRO';
}

export interface CategoriaIshikawa {
  codigo: string;
  nombre: string;
}

export interface PresetRubro {
  codigo: Rubro;
  nombre: string;
  categoriasIshikawa: CategoriaIshikawa[];
  plantillasSugeridas: string[];
  contextoCoach: string;
}

export interface ResumenInforme {
  id: string;
  titulo: string;
  tipo: TipoA3;
  estado: EstadoA3;
  autorId: string;
  facilitadorId: string | null;
  actualizadoEn: string;
}

export interface Metrica {
  id: string;
  nombre: string;
  unidad: string;
  sentido: SentidoMetrica;
  lineaBase: number;
  valorObjetivo: number;
  resultado: number | null;
  objetivoAlcanzado: boolean | null;
}

export interface Porque {
  id: string;
  nivel: number;
  texto: string;
}

export interface Cadena {
  id: string;
  orden: number;
  problemaInicial: string;
  porques: Porque[];
}

export interface CausaIshikawa {
  id: string;
  categoria: string;
  texto: string;
}

export interface CausaRaiz {
  id: string;
  porqueId: string | null;
  causaIshikawaId: string | null;
  descripcion: string;
}

export interface Accion {
  id: string;
  descripcion: string;
  responsableId: string | null;
  fechaLimite: string | null;
  estado: EstadoAccion;
  completadaEn: string | null;
}

export interface Contramedida {
  id: string;
  titulo: string;
  descripcion: string;
  causasVinculadas: string[];
  acciones: Accion[];
}

export interface NoConformidad {
  origen: string;
  norma: string;
  requisito: string;
  correccionInmediata: string;
  correccionFecha: string | null;
}

export interface VerificacionEficacia {
  verificadaPorId: string;
  fecha: string;
  evidencia: string;
}

/** El A3 completo. Es lo que devuelve CADA endpoint de escritura, no solo el GET. */
export interface Informe {
  id: string;
  equipoId: string;
  autorId: string;
  facilitadorId: string | null;
  titulo: string;
  tipo: TipoA3;
  rubro: Rubro;
  estado: EstadoA3;
  antecedentes: string;
  situacionActual: string;
  objetivoDescripcion: string;
  objetivoFecha: string | null;
  conclusion: string;
  decisionCierre: DecisionCierre | null;
  metricas: Metrica[];
  cadenasPorques: Cadena[];
  causasIshikawa: CausaIshikawa[];
  causasRaiz: CausaRaiz[];
  contramedidas: Contramedida[];
  noConformidad: NoConformidad | null;
  verificacionEficacia: VerificacionEficacia | null;
  /** Sugerencias de lenguaje "sin culpables": avisos, no errores. */
  advertenciasDeLenguaje: string[];
  /** Qué falta para avanzar al estado siguiente. Vacío = se puede avanzar. */
  faltantesParaAvanzar: string[];
  /** 🔒 Se manda de vuelta en cada escritura: es el bloqueo optimista. */
  version: number;
  creadoEn: string;
  actualizadoEn: string;
  cerradoEn: string | null;
}

export interface CambioEstado {
  estadoAnterior: EstadoA3;
  estadoNuevo: EstadoA3;
  usuarioId: string;
  ocurridoEn: string;
}

export interface Observacion {
  id: string;
  tipo: string;
  severidad: Severidad;
  mensaje: string;
  pregunta: string;
  estado: EstadoObservacion;
  resueltaPorId: string | null;
  resueltaEn: string | null;
}

export interface Revision {
  revisionId: string;
  informeId: string;
  seccion: Seccion;
  observaciones: Observacion[];
  versionPrompt: string;
  modelo: string;
  /** true si no se llamó al modelo porque la sección no había cambiado. */
  desdeCache: boolean;
  revisionesRestantes: number;
  creadaEn: string;
}
