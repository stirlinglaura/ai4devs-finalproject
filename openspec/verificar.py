"""
Verifica que openspec/openapi.yaml sea valido y que no se haya separado del codigo.

Tres chequeos, de mas barato a mas util:
  1. El YAML parsea.
  2. No hay $ref rotos ni operationId duplicados.
  3. Las rutas del contrato son exactamente las de los @RequestMapping de los controladores.

El tercero es el que importa: es el desvio mas facil de cometer (agregar un endpoint y olvidar
el contrato) y el mas barato de detectar.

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
    """/api/informes/{id} y /api/informes/{informeId} son la misma ruta."""
    return re.sub(r"\{[^}]+\}", "{}", ruta).rstrip("/")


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

rutas_codigo = set()
archivos = glob.glob(CONTROLADORES, recursive=True)
for archivo in archivos:
    with open(archivo, encoding="utf-8") as f:
        fuente = f.read()
    base = re.search(r'@RequestMapping\("([^"]+)"\)', fuente)
    base = base.group(1) if base else ""
    for m in re.finditer(r'@(Get|Post|Put|Patch|Delete)Mapping(?:\("([^"]*)"\))?', fuente):
        rutas_codigo.add(base + (m.group(2) or ""))

if not archivos:
    problemas.append(f"No encontre controladores en {CONTROLADORES}")
else:
    en_spec = {normalizar(r) for r in rutas_spec}
    en_codigo = {normalizar(r) for r in rutas_codigo}
    for ruta in sorted(en_codigo - en_spec):
        problemas.append(f"esta en el codigo pero falta en el contrato: {ruta}")
    for ruta in sorted(en_spec - en_codigo):
        problemas.append(f"esta en el contrato pero no en el codigo: {ruta}")
    print(f"Controladores: {len(archivos)} archivos, {len(en_codigo)} rutas.")

# ── Resultado ────────────────────────────────────────────────────────────────────────────────

if problemas:
    print(f"\n{len(problemas)} problema(s):\n")
    for p in problemas:
        print(f"  - {p}")
    print("\nRecorda: si difieren, decidi cual tiene razon. No sincronices a ciegas.")
    sys.exit(1)

print("\nEl contrato y el codigo coinciden.")
