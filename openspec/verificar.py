"""
Verifica que openspec/openapi.yaml sea valido y que no se haya separado del codigo.

Tres chequeos, de mas barato a mas util:
  1. El YAML parsea.
  2. No hay $ref rotos ni operationId duplicados.
  3. Las operaciones del contrato (metodo HTTP + ruta, con el nombre exacto de cada parametro)
     son exactamente las de los controladores.

El tercero es el que importa: es el desvio mas facil de cometer (agregar un endpoint y olvidar
el contrato) y el mas barato de detectar.

Por que el metodo y el nombre del parametro tambien cuentan:
  - Metodo: si el contrato dice PUT y el controlador tiene POST, la ruta "existe" pero quien
    siga el contrato recibe un 405. Antes este chequeo no lo veia.
  - Nombre del parametro: para el navegador /x/{id} y /x/{informeId} son la misma URL, pero un
    cliente generado desde el contrato usa el nombre. Se exige el mismo en los dos lados.

Uso:  python openspec/verificar.py      (o: make openspec-check)
Sale con codigo 1 si algo no cierra, para poder usarlo en CI.
"""

import glob
import os
import re
import sys

try:
    import yaml
except ImportError:
    sys.exit("Falta PyYAML. Instalalo con:  python -m pip install pyyaml")

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SPEC = os.path.join(RAIZ, "openspec", "openapi.yaml")
CONTROLADORES = os.path.join(RAIZ, "backend", "src", "main", "java", "**", "*Controller.java")

METODOS = ("get", "post", "put", "patch", "delete")
problemas = []


def normalizar(ruta):
    """Forma de la ruta sin nombres de parametros: /api/informes/{id} -> /api/informes/{}.

    Ya no decide si dos rutas coinciden (eso se compara exacto): sirve para EXPLICAR la
    diferencia. Si dos rutas solo difieren en el nombre de un parametro, se dice eso."""
    return re.sub(r"\{[^}]+\}", "{}", ruta).rstrip("/")


def describir_diferencias(de_un_lado, del_otro, este, aquel):
    """Explica cada operacion (metodo, ruta) de `de_un_lado` que no esta, tal cual, en `del_otro`."""
    gemelas = {(m, normalizar(r)): r for m, r in del_otro}
    formas_del_otro = {normalizar(r) for _, r in del_otro}
    mensajes = []
    for metodo, ruta in sorted(de_un_lado - del_otro):
        gemela = gemelas.get((metodo, normalizar(ruta)))
        if gemela:
            # La misma operacion con otro nombre de parametro aparece en los dos sentidos de la
            # comparacion: se informa una sola vez, desde el lado del codigo.
            if este == "codigo":
                mensajes.append(f"nombre de parametro distinto: {metodo} {ruta} en el codigo, "
                                f"{metodo} {gemela} en el contrato")
        elif normalizar(ruta) in formas_del_otro:
            mensajes.append(f"metodo distinto: {metodo} {ruta} esta en el {este} y no en el {aquel}")
        else:
            mensajes.append(f"esta en el {este} pero falta en el {aquel}: {metodo} {ruta}")
    return mensajes


# ── 1. El YAML parsea ────────────────────────────────────────────────────────────────────────

with open(SPEC, encoding="utf-8") as f:
    texto = f.read()
try:
    spec = yaml.safe_load(texto)
except yaml.YAMLError as e:
    sys.exit(f"El YAML no parsea:\n{e}")

rutas_spec = spec.get("paths", {})
operaciones = [
    (ruta, metodo, cuerpo)
    for ruta, metodos in rutas_spec.items()
    for metodo, cuerpo in metodos.items()
    if metodo in METODOS
]
print(f"YAML valido: {len(rutas_spec)} rutas, {len(operaciones)} operaciones.")

# ── 2. $ref rotos y operationId duplicados ───────────────────────────────────────────────────

componentes = spec.get("components", {})
for grupo, nombre in set(re.findall(r"#/components/(\w+)/(\w+)", texto)):
    if nombre not in componentes.get(grupo, {}):
        problemas.append(f"$ref roto: #/components/{grupo}/{nombre}")

ids = [c.get("operationId") for _, _, c in operaciones if c.get("operationId")]
for repetido in {i for i in ids if ids.count(i) > 1}:
    problemas.append(f"operationId duplicado: {repetido}")

sin_id = [f"{m.upper()} {r}" for r, m, c in operaciones if not c.get("operationId")]
for op in sin_id:
    problemas.append(f"operacion sin operationId: {op}")

# ── 3. El contrato contra los controladores ──────────────────────────────────────────────────

ops_codigo = set()
archivos = glob.glob(CONTROLADORES, recursive=True)
for archivo in archivos:
    with open(archivo, encoding="utf-8") as f:
        fuente = f.read()
    base = re.search(r'@RequestMapping\("([^"]+)"\)', fuente)
    base = base.group(1) if base else ""
    for m in re.finditer(r'@(Get|Post|Put|Patch|Delete)Mapping(?:\("([^"]*)"\))?', fuente):
        ops_codigo.add((m.group(1).upper(), (base + (m.group(2) or "")).rstrip("/")))

if not archivos:
    problemas.append(f"No encontre controladores en {CONTROLADORES}")
else:
    ops_spec = {(m.upper(), r.rstrip("/")) for r, m, _ in operaciones}
    problemas += describir_diferencias(ops_codigo, ops_spec, "codigo", "contrato")
    problemas += describir_diferencias(ops_spec, ops_codigo, "contrato", "codigo")
    rutas = {r for _, r in ops_codigo}
    print(f"Controladores: {len(archivos)} archivos, {len(rutas)} rutas, {len(ops_codigo)} operaciones.")

# ── Resultado ────────────────────────────────────────────────────────────────────────────────

if problemas:
    print(f"\n{len(problemas)} problema(s):\n")
    for p in problemas:
        print(f"  - {p}")
    print("\nRecorda: si difieren, decidi cual tiene razon. No sincronices a ciegas.")
    sys.exit(1)

print("\nEl contrato y el codigo coinciden.")
