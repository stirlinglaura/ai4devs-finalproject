// ════════════════════════════════════════════════════════════════════════════════════════════
// CLIENTE HTTP: el único lugar que sabe hablar con la API.
//
// 📘 ¿Por qué centralizarlo y no usar fetch en cada componente? Porque hay cuatro cosas que
//    tienen que pasar SIEMPRE y en el mismo orden: poner el token, serializar el cuerpo,
//    traducir los errores problem+json a algo que la interfaz pueda mostrar, y cerrar sesión si
//    el token venció. Repetir eso en veinte componentes garantiza que alguno lo haga distinto.
// ════════════════════════════════════════════════════════════════════════════════════════════

import type {
  CambioEstado, Equipo, EstadoA3, EstadoAccion, Informe, Miembro, Observacion, PresetRubro,
  ResumenInforme, Revision, Seccion, Sesion, TipoA3,
} from './tipos';

/** Ruta relativa: en desarrollo la reenvía el proxy de Vite; en producción es el mismo origen. */
const BASE = '/api';
const CLAVE_SESION = 'raiza3.sesion';

// ── Sesión ──────────────────────────────────────────────────────────────────────────────────
//
// ⚠️ SEGURIDAD: el token se guarda en localStorage, que es simple y alcanza para el MVP, pero
//    un ataque XSS podría leerlo. Para producción conviene una cookie HttpOnly, que el
//    JavaScript no puede leer.
//    ⏳ ENTREGA 2: migrar a cookie HttpOnly junto con Spring Security.

export function leerSesion(): Sesion | null {
  try {
    const guardado = localStorage.getItem(CLAVE_SESION);
    return guardado ? (JSON.parse(guardado) as Sesion) : null;
  } catch {
    return null;
  }
}

export function guardarSesion(sesion: Sesion): void {
  localStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
}

export function borrarSesion(): void {
  localStorage.removeItem(CLAVE_SESION);
}

// ── Errores ─────────────────────────────────────────────────────────────────────────────────

/**
 * Un error de la API, ya interpretado.
 *
 * 📘 Los dos arreglos son la parte importante, y vienen del problem+json del backend:
 *    • `faltantes`: lo que falta para avanzar de estado (viene con un 422). Son varios a la vez
 *      a propósito: el backend devuelve TODOS, así la pantalla los muestra todos.
 *    • `campos`: errores de forma del formulario (viene con un 400).
 */
export class ErrorApi extends Error {
  status: number;
  faltantes: string[];
  campos: string[];
  /** Segundos a esperar cuando el coach devuelve 429. */
  reintentarEnSegundos: number | null;

  constructor(
    mensaje: string,
    status: number,
    faltantes: string[] = [],
    campos: string[] = [],
    reintentarEnSegundos: number | null = null,
  ) {
    super(mensaje);
    this.status = status;
    this.faltantes = faltantes;
    this.campos = campos;
    this.reintentarEnSegundos = reintentarEnSegundos;
  }

  /** ¿Es un choque de edición concurrente? La pantalla lo resuelve recargando. */
  get esConflicto(): boolean {
    return this.status === 409;
  }
}

interface ProblemDetail {
  title?: string;
  detail?: string;
  faltantes?: string[];
  campos?: string[];
  reintentarEnSegundos?: number;
}

type Metodo = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';

async function pedir<T>(metodo: Metodo, ruta: string, cuerpo?: unknown): Promise<T> {
  const sesion = leerSesion();

  const respuesta = await fetch(BASE + ruta, {
    method: metodo,
    headers: {
      ...(cuerpo !== undefined ? { 'Content-Type': 'application/json' } : {}),
      ...(sesion ? { Authorization: `Bearer ${sesion.token}` } : {}),
    },
    ...(cuerpo !== undefined ? { body: JSON.stringify(cuerpo) } : {}),
  });

  if (respuesta.ok) {
    // 204 No Content no trae cuerpo: intentar parsearlo tiraría un error.
    return respuesta.status === 204 ? (undefined as T) : ((await respuesta.json()) as T);
  }

  let problema: ProblemDetail = {};
  try {
    problema = (await respuesta.json()) as ProblemDetail;
  } catch {
    // El servidor no devolvió JSON (puede estar caído o haber un proxy en el medio).
  }

  // El token venció o es inválido: se limpia la sesión para que la app vuelva al login.
  // 💡 Ojo con el detalle: un 403 NO cierra sesión. Un 403 significa "estás autenticado pero
  //    esto no es tuyo", y echar a alguien de la aplicación por eso sería desconcertante.
  if (respuesta.status === 401) {
    borrarSesion();
  }

  throw new ErrorApi(
    problema.detail ?? problema.title ?? `Error ${respuesta.status}`,
    respuesta.status,
    problema.faltantes ?? [],
    problema.campos ?? [],
    problema.reintentarEnSegundos ?? null,
  );
}

// ════════════════════════════════════════════════════════════════════════════════════════════
//  LA API, agrupada por módulo del backend
//
//  💡 Fijate que casi toda función de escritura de informes recibe `version` y devuelve el
//     Informe completo. No es verborragia: la respuesta trae la versión nueva y la lista
//     actualizada de faltantes, así la pantalla queda sincronizada con el servidor sin pedir
//     nada más.
// ════════════════════════════════════════════════════════════════════════════════════════════

export const api = {
  // ── identidad ──
  login: (email: string, password: string) =>
    pedir<Sesion>('POST', '/auth/login', { email, password }),

  registro: (email: string, nombre: string, password: string) =>
    pedir<Sesion>('POST', '/auth/registro', { email, nombre, password }),

  equipos: () => pedir<Equipo[]>('GET', '/equipos'),

  crearEquipo: (nombre: string, rubro: string) =>
    pedir<Equipo>('POST', '/equipos', { nombre, rubro }),

  miembros: (equipoId: string) => pedir<Miembro[]>('GET', `/equipos/${equipoId}/miembros`),

  generarInvitacion: (equipoId: string, usosMaximos: number) =>
    pedir<{ codigo: string; expiraEn: string; usosMaximos: number; usos: number }>(
      'POST', `/equipos/${equipoId}/invitaciones`, { usosMaximos }),

  aceptarInvitacion: (codigo: string) =>
    pedir<Equipo>('POST', `/invitaciones/${encodeURIComponent(codigo)}/aceptar`),

  // ── informes ──
  rubros: () => pedir<PresetRubro[]>('GET', '/rubros'),

  informesDe: (equipoId: string, estado?: EstadoA3, tipo?: TipoA3) => {
    const q = new URLSearchParams();
    if (estado) q.set('estado', estado);
    if (tipo) q.set('tipo', tipo);
    const cola = q.toString() ? `?${q}` : '';
    return pedir<ResumenInforme[]>('GET', `/equipos/${equipoId}/informes${cola}`);
  },

  crearInforme: (equipoId: string, titulo: string, tipo: TipoA3, plantillaOrigen?: string) =>
    pedir<Informe>('POST', `/equipos/${equipoId}/informes`, { titulo, tipo, plantillaOrigen: plantillaOrigen ?? null }),

  informe: (id: string) => pedir<Informe>('GET', `/informes/${id}`),

  historial: (id: string) => pedir<CambioEstado[]>('GET', `/informes/${id}/historial`),

  guardarSecciones: (id: string, datos: {
    antecedentes: string; situacionActual: string; objetivoDescripcion: string;
    objetivoFecha: string | null; version: number;
  }) => pedir<Informe>('PATCH', `/informes/${id}`, datos),

  guardarMetricas: (id: string, items: unknown[], version: number) =>
    pedir<Informe>('PUT', `/informes/${id}/metricas`, { items, version }),

  guardarCadenas: (id: string, items: unknown[], version: number) =>
    pedir<Informe>('PUT', `/informes/${id}/cadenas-porques`, { items, version }),

  guardarIshikawa: (id: string, items: unknown[], version: number) =>
    pedir<Informe>('PUT', `/informes/${id}/causas-ishikawa`, { items, version }),

  guardarCausasRaiz: (id: string, items: unknown[], version: number) =>
    pedir<Informe>('PUT', `/informes/${id}/causas-raiz`, { items, version }),

  guardarContramedidas: (id: string, items: unknown[], version: number) =>
    pedir<Informe>('PUT', `/informes/${id}/contramedidas`, { items, version }),

  cambiarEstadoAccion: (id: string, accionId: string, estado: EstadoAccion, version: number) =>
    pedir<Informe>('PATCH', `/informes/${id}/acciones/${accionId}`, { estado, version }),

  asignarFacilitador: (id: string, facilitadorId: string, version: number) =>
    pedir<Informe>('PUT', `/informes/${id}/facilitador`, { facilitadorId, version }),

  guardarNoConformidad: (id: string, datos: unknown) =>
    pedir<Informe>('PUT', `/informes/${id}/no-conformidad`, datos),

  guardarVerificacionEficacia: (id: string, fecha: string, evidencia: string, version: number) =>
    pedir<Informe>('PUT', `/informes/${id}/verificacion-eficacia`, { fecha, evidencia, version }),

  decidirCierre: (id: string, decision: string, conclusion: string, version: number) =>
    pedir<Informe>('PUT', `/informes/${id}/cierre`, { decision, conclusion, version }),

  avanzar: (id: string, destino: EstadoA3, version: number) =>
    pedir<Informe>('POST', `/informes/${id}/transiciones`, { destino, version }),

  // ── coach ──
  revisar: (informeId: string, seccion: Seccion) =>
    pedir<Revision>('POST', `/informes/${informeId}/secciones/${seccion}/revisiones`),

  resolverObservacion: (observacionId: string, estado: 'ACEPTADA' | 'DESCARTADA') =>
    pedir<Observacion>('PATCH', `/observaciones/${observacionId}`, { estado }),
};
