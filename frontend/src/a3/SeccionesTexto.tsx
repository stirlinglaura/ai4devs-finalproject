import { api } from '../api/cliente';
import type { Informe } from '../api/tipos';
import { useTextoConGuardadoAutomatico } from '../compartido/useInforme';

interface Textos {
  antecedentes: string;
  situacionActual: string;
  objetivoDescripcion: string;
  objetivoFecha: string | null;
}

/**
 * Las secciones de texto del A3: antecedentes, situación actual y objetivo (HU-05).
 *
 * 💡 Se guardan solas. El backend acepta secciones a medio escribir a propósito: un A3 se
 *    completa en varias sesiones. Lo que no se puede dejar a medias es AVANZAR de estado.
 */
export function SeccionesTexto({
  informe,
  guardar,
  soloLectura,
}: {
  informe: Informe;
  guardar: (accion: (version: number) => Promise<Informe>) => void;
  soloLectura: boolean;
}) {
  const { valor, cambiar, guardarYa, sucio } = useTextoConGuardadoAutomatico<Textos>(
    {
      antecedentes: informe.antecedentes,
      situacionActual: informe.situacionActual,
      objetivoDescripcion: informe.objetivoDescripcion,
      objetivoFecha: informe.objetivoFecha,
    },
    (textos) => guardar((version) => api.guardarSecciones(informe.id, { ...textos, version })),
  );

  const editar = (parche: Partial<Textos>) => cambiar({ ...valor, ...parche });

  return (
    <section className="seccion">
      <header>
        <h3>1 · El problema</h3>
        <span className={sucio ? 'guardado guardado--pendiente' : 'guardado'}>
          {sucio ? 'Guardando…' : 'Guardado'}
        </span>
      </header>

      <label>
        Antecedentes — ¿por qué este problema importa ahora?
        <textarea
          rows={3}
          value={valor.antecedentes}
          disabled={soloLectura}
          onChange={(e) => editar({ antecedentes: e.target.value })}
          onBlur={guardarYa}
        />
      </label>

      <label>
        Situación actual — hechos observados, no hipótesis
        <textarea
          rows={5}
          value={valor.situacionActual}
          disabled={soloLectura}
          onChange={(e) => editar({ situacionActual: e.target.value })}
          onBlur={guardarYa}
          placeholder="Qué pasa, dónde, desde cuándo y cuánto. Con números."
        />
      </label>

      <div className="fila">
        <label className="crece">
          Objetivo — qué querés lograr
          <textarea
            rows={2}
            value={valor.objetivoDescripcion}
            disabled={soloLectura}
            onChange={(e) => editar({ objetivoDescripcion: e.target.value })}
            onBlur={guardarYa}
          />
        </label>
        <label>
          Fecha objetivo
          <input
            type="date"
            value={valor.objetivoFecha ?? ''}
            disabled={soloLectura}
            onChange={(e) => editar({ objetivoFecha: e.target.value || null })}
            onBlur={guardarYa}
          />
        </label>
      </div>

      {informe.advertenciasDeLenguaje.length > 0 && (
        <div className="aviso aviso--sugerencia">
          <strong>Sobre cómo está escrito</strong>
          <ul>
            {informe.advertenciasDeLenguaje.map((a) => (
              <li key={a}>{a}</li>
            ))}
          </ul>
          <p className="aviso__nota">
            Son sugerencias: el A3 se guarda igual. El método busca mejorar el sistema que
            permitió el problema, no encontrar a quién culpar.
          </p>
        </div>
      )}
    </section>
  );
}
