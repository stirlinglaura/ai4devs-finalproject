import { useState } from 'react';
import { api } from '../api/cliente';
import type { Cadena, CausaIshikawa, Informe, PresetRubro } from '../api/tipos';

/**
 * El análisis: cadenas de porqués, Ishikawa y marcado de causas raíz (HU-07, HU-08).
 *
 * 📘 LA INVARIANTE QUE ESTA PANTALLA TIENE QUE RESPETAR: una causa raíz no se escribe de cero,
 *    se MARCA sobre un porqué o sobre una causa de Ishikawa que ya existe. Por eso no hay un
 *    campo libre para escribir causas raíz: hay casillas al lado de cada porqué y de cada causa.
 *    Esa trazabilidad es lo que distingue una causa verificada de una hipótesis suelta, y el
 *    backend la rechaza si no se cumple.
 *
 * 💡 Sobre los 5 porqués: el método NO obliga a llegar a cinco. Si la causa aparece en el
 *    tercero, forzar dos más produce relleno. Lo que el backend pide para avanzar es que al
 *    menos una cadena llegue a tres.
 */
export function Analisis({
  informe,
  preset,
  guardar,
  soloLectura,
}: {
  informe: Informe;
  preset: PresetRubro | undefined;
  guardar: (accion: (version: number) => Promise<Informe>) => void;
  soloLectura: boolean;
}) {
  const [textoPorque, setTextoPorque] = useState<Record<string, string>>({});
  const [problemaNuevo, setProblemaNuevo] = useState('');
  const [causaNueva, setCausaNueva] = useState({ categoria: '', texto: '' });

  const aCuerpoCadena = (c: Cadena) => ({
    orden: c.orden,
    problemaInicial: c.problemaInicial,
    porques: c.porques.map((p) => ({ nivel: p.nivel, texto: p.texto })),
  });

  const aCuerpoCausa = (c: CausaIshikawa) => ({ categoria: c.categoria, texto: c.texto });

  function mandarCadenas(items: unknown[]) {
    guardar((version) => api.guardarCadenas(informe.id, items, version));
  }

  function mandarIshikawa(items: unknown[]) {
    guardar((version) => api.guardarIshikawa(informe.id, items, version));
  }

  function agregarCadena() {
    const orden = informe.cadenasPorques.length + 1;
    mandarCadenas([
      ...informe.cadenasPorques.map(aCuerpoCadena),
      { orden, problemaInicial: problemaNuevo, porques: [{ nivel: 1, texto: '¿Por qué pasa esto?' }] },
    ]);
    setProblemaNuevo('');
  }

  function agregarPorque(cadena: Cadena) {
    const texto = (textoPorque[cadena.id] ?? '').trim();
    if (!texto) {
      return;
    }
    mandarCadenas(
      informe.cadenasPorques.map((c) =>
        c.id === cadena.id
          ? {
              ...aCuerpoCadena(c),
              porques: [...c.porques.map((p) => ({ nivel: p.nivel, texto: p.texto })),
                        { nivel: c.porques.length + 1, texto }],
            }
          : aCuerpoCadena(c),
      ),
    );
    setTextoPorque({ ...textoPorque, [cadena.id]: '' });
  }

  function quitarCadena(id: string) {
    mandarCadenas(
      informe.cadenasPorques
        .filter((c) => c.id !== id)
        // El orden tiene que quedar consecutivo: el backend exige 1..3 sin repetidos.
        .map((c, i) => ({ ...aCuerpoCadena(c), orden: i + 1 })),
    );
  }

  function agregarCausaIshikawa() {
    mandarIshikawa([...informe.causasIshikawa.map(aCuerpoCausa), { ...causaNueva }]);
    setCausaNueva({ categoria: causaNueva.categoria, texto: '' });
  }

  function quitarCausaIshikawa(id: string) {
    mandarIshikawa(informe.causasIshikawa.filter((c) => c.id !== id).map(aCuerpoCausa));
  }

  // ── Causas raíz: se marcan sobre lo que ya existe ──────────────────────────────────────────

  const esRaizPorque = (porqueId: string) => informe.causasRaiz.some((c) => c.porqueId === porqueId);
  const esRaizIshikawa = (causaId: string) => informe.causasRaiz.some((c) => c.causaIshikawaId === causaId);

  function alternarRaiz(origen: { porqueId?: string; causaIshikawaId?: string }, descripcion: string) {
    const yaEsta = informe.causasRaiz.find(
      (c) =>
        (origen.porqueId !== undefined && c.porqueId === origen.porqueId) ||
        (origen.causaIshikawaId !== undefined && c.causaIshikawaId === origen.causaIshikawaId),
    );

    const base = informe.causasRaiz
      .filter((c) => c !== yaEsta)
      .map((c) => ({
        porqueId: c.porqueId,
        causaIshikawaId: c.causaIshikawaId,
        descripcion: c.descripcion,
      }));

    const items = yaEsta
      ? base
      : [...base, {
          porqueId: origen.porqueId ?? null,
          causaIshikawaId: origen.causaIshikawaId ?? null,
          descripcion,
        }];

    guardar((version) => api.guardarCausasRaiz(informe.id, items, version));
  }

  return (
    <section className="seccion">
      <header>
        <h3>3 · Por qué pasa</h3>
      </header>
      <p className="meta">
        Marcá con la casilla qué porqués o causas son <strong>causa raíz</strong>. Las
        contramedidas después tienen que atacar alguna de ellas: el backend no deja avanzar con
        una contramedida que no ataca ninguna.
      </p>

      {/* ── Cadenas de porqués ── */}
      <h4>Cadenas de porqués</h4>
      {informe.cadenasPorques.length === 0 && (
        <p className="vacio">Todavía no hay ninguna cadena. Empezá por el problema tal como se observa.</p>
      )}

      {informe.cadenasPorques.map((cadena) => (
        <div key={cadena.id} className="cadena">
          <div className="fila fila--entre">
            <strong>
              Cadena {cadena.orden}: {cadena.problemaInicial}
            </strong>
            {!soloLectura && (
              <button type="button" className="boton boton--chico" onClick={() => quitarCadena(cadena.id)}>
                Quitar cadena
              </button>
            )}
          </div>

          <ol className="porques">
            {cadena.porques.map((p) => (
              <li key={p.id}>
                <label className="marcable">
                  <input
                    type="checkbox"
                    checked={esRaizPorque(p.id)}
                    disabled={soloLectura}
                    onChange={() => alternarRaiz({ porqueId: p.id }, p.texto)}
                  />
                  <span>{p.texto}</span>
                  {esRaizPorque(p.id) && <span className="chip chip--raiz">causa raíz</span>}
                </label>
              </li>
            ))}
          </ol>

          {!soloLectura && cadena.porques.length < 5 && (
            <form
              className="fila"
              onSubmit={(e) => {
                e.preventDefault();
                agregarPorque(cadena);
              }}
            >
              <label className="crece">
                ¿Y por qué pasa eso?
                <input
                  value={textoPorque[cadena.id] ?? ''}
                  onChange={(e) => setTextoPorque({ ...textoPorque, [cadena.id]: e.target.value })}
                />
              </label>
              <button type="submit" className="boton">
                Agregar porqué
              </button>
            </form>
          )}
          {cadena.porques.length >= 3 && <p className="meta">Esta cadena ya tiene profundidad suficiente.</p>}
        </div>
      ))}

      {!soloLectura && informe.cadenasPorques.length < 3 && (
        <form
          className="fila"
          onSubmit={(e) => {
            e.preventDefault();
            agregarCadena();
          }}
        >
          <label className="crece">
            Nueva cadena — el problema, como se observa
            <input
              value={problemaNuevo}
              onChange={(e) => setProblemaNuevo(e.target.value)}
              placeholder="Ej.: El 8,2% de las unidades sale con scrap"
              required
            />
          </label>
          <button type="submit" className="boton">
            Empezar cadena
          </button>
        </form>
      )}

      {/* ── Ishikawa ── */}
      <h4>Causas por categoría (Ishikawa)</h4>
      <p className="meta">
        Las categorías vienen del rubro del equipo ({preset?.nombre ?? informe.rubro}), definidas
        en un archivo de configuración y no en el código.
      </p>

      <div className="ishikawa">
        {preset?.categoriasIshikawa.map((categoria) => {
          const causas = informe.causasIshikawa.filter((c) => c.categoria === categoria.codigo);
          return (
            <div key={categoria.codigo} className="espina">
              <h5>{categoria.nombre}</h5>
              {causas.length === 0 && <p className="meta">—</p>}
              <ul>
                {causas.map((c) => (
                  <li key={c.id}>
                    <label className="marcable">
                      <input
                        type="checkbox"
                        checked={esRaizIshikawa(c.id)}
                        disabled={soloLectura}
                        onChange={() => alternarRaiz({ causaIshikawaId: c.id }, c.texto)}
                      />
                      <span>{c.texto}</span>
                    </label>
                    {!soloLectura && (
                      <button
                        type="button"
                        className="boton boton--chico"
                        onClick={() => quitarCausaIshikawa(c.id)}
                      >
                        ×
                      </button>
                    )}
                  </li>
                ))}
              </ul>
            </div>
          );
        })}
      </div>

      {!soloLectura && (
        <form
          className="fila"
          onSubmit={(e) => {
            e.preventDefault();
            agregarCausaIshikawa();
          }}
        >
          <label>
            Categoría
            <select
              value={causaNueva.categoria}
              onChange={(e) => setCausaNueva({ ...causaNueva, categoria: e.target.value })}
              required
            >
              <option value="">Elegí una</option>
              {preset?.categoriasIshikawa.map((c) => (
                <option key={c.codigo} value={c.codigo}>
                  {c.nombre}
                </option>
              ))}
            </select>
          </label>
          <label className="crece">
            Causa posible
            <input
              value={causaNueva.texto}
              onChange={(e) => setCausaNueva({ ...causaNueva, texto: e.target.value })}
              required
            />
          </label>
          <button type="submit" className="boton">
            Agregar causa
          </button>
        </form>
      )}

      {informe.causasRaiz.length > 0 && (
        <div className="causas-raiz">
          <h4>Causas raíz marcadas ({informe.causasRaiz.length})</h4>
          <ul>
            {informe.causasRaiz.map((c) => (
              <li key={c.id}>{c.descripcion}</li>
            ))}
          </ul>
        </div>
      )}
    </section>
  );
}
