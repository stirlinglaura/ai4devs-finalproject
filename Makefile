# ─────────────────────────────────────────────────────────────────────────────────────────────
#  RaízA3 — atajos de desarrollo.
#
#  📘 ¿Por qué un Makefile en un proyecto Java + React? Porque los comandos reales viven en dos
#     herramientas distintas (mvn y npm) y en dos carpetas distintas. Tener un solo lugar donde
#     están escritos evita que cada persona (y cada agente) invente su propia variante.
#
#  En Windows: necesitás `make` (viene con Git Bash si instalaste las herramientas opcionales,
#  o con `choco install make` / `winget install GnuWin32.Make`). Si no lo tenés, cada receta de
#  abajo es un comando normal que podés copiar y pegar.
# ─────────────────────────────────────────────────────────────────────────────────────────────

.DEFAULT_GOAL := help
.PHONY: help install dev dev-back dev-front test test-back test-front \
        typecheck build arquitectura openspec-check api-diff limpiar

BACK  := backend
FRONT := frontend

## ── Ayuda ───────────────────────────────────────────────────────────────────────────────────

help: ## Muestra esta ayuda
	@echo "RaizA3 - comandos disponibles:"
	@echo ""
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) \
		| awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-18s\033[0m %s\n", $$1, $$2}'
	@echo ""

## ── Puesta en marcha ────────────────────────────────────────────────────────────────────────

install: ## Instala las dependencias del frontend (el backend las baja solo con mvn)
	cd $(FRONT) && npm install

dev-back: ## Levanta el backend en modo demo (sin BD, sin API key) en :8080
	cd $(BACK) && mvn spring-boot:run -Dspring-boot.run.profiles=demo

dev-front: ## Levanta el frontend en :5173 (necesita el backend corriendo)
	cd $(FRONT) && npm run dev

dev: ## Recuerda cómo levantar las dos mitades (hacen falta dos terminales)
	@echo "Abri dos terminales:"
	@echo "  1) make dev-back     -> http://localhost:8080"
	@echo "  2) make dev-front    -> http://localhost:5173"
	@echo ""
	@echo "Cuentas demo (password: raiza3demo):"
	@echo "  ana@raiza3.demo    autora"
	@echo "  bruno@raiza3.demo  facilitador"

## ── Verificación ────────────────────────────────────────────────────────────────────────────

test: test-back ## Corre todos los tests que existen hoy (el frontend todavia no tiene)

test-back: ## Tests del backend (sin red, sin base de datos)
	cd $(BACK) && mvn test

test-front: ## Tests del frontend (⏳ entrega final: Vitest + Testing Library)
	@echo "Todavia no hay tests de frontend. Entrega final: Vitest + React Testing Library."

arquitectura: ## Solo la verificacion de limites entre modulos (Spring Modulith)
	cd $(BACK) && mvn test -Dtest=ArquitecturaTest

typecheck: ## Chequeo de tipos del frontend (no genera nada)
	cd $(FRONT) && npm run typecheck

build: ## Compila las dos mitades
	cd $(BACK) && mvn clean package
	cd $(FRONT) && npm run build

## ── Contrato de la API ──────────────────────────────────────────────────────────────────────

openspec-check: ## Valida openspec/openapi.yaml y lo compara con los controladores
	@python openspec/verificar.py

api-diff: ## Compara el contrato con /v3/api-docs (necesita el backend corriendo)
	@curl -sf http://localhost:8080/v3/api-docs > .api-viva.json \
		&& echo "Spec viva guardada en .api-viva.json" \
		|| echo "No pude leer /v3/api-docs. Levanta el backend con: make dev-back"

## ── Limpieza ────────────────────────────────────────────────────────────────────────────────

limpiar: ## Borra los artefactos de build de las dos mitades
	cd $(BACK) && mvn clean
	rm -rf $(FRONT)/dist $(FRONT)/.vite .api-viva.json
