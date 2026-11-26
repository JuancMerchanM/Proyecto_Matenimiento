#!/usr/bin/env bash
# Prueba de humo end-to-end contra una API de Taller 220 en ejecución.
#
# Uso:
#   ./scripts/smoke-test.sh                      # http://localhost:8080/api/v1
#   API=https://mi-api.onrender.com/api/v1 ./scripts/smoke-test.sh
#
# Requisitos: curl y jq. Crea una orden real y la deja cerrada; úsalo en
# entornos de demo, no en producción con datos reales.
set -euo pipefail

API="${API:-http://localhost:8080/api/v1}"
PASSWORD="${DEMO_PASSWORD:-Demo1234!}"
FALLOS=0

ok()   { printf '  \033[32m✓\033[0m %s\n' "$1"; }
fail() { printf '  \033[31m✗\033[0m %s\n' "$1"; FALLOS=$((FALLOS + 1)); }

# request METODO RUTA TOKEN [CUERPO] -> imprime "CODIGO CUERPO" en dos líneas
request() {
  local metodo=$1 ruta=$2 token=${3:-} cuerpo=${4:-}
  local args=(-s -w '\n%{http_code}' -X "$metodo" "$API$ruta" -H 'Accept: application/json')
  [[ -n $token ]] && args+=(-H "Authorization: Bearer $token")
  [[ -n $cuerpo ]] && args+=(-H 'Content-Type: application/json' -d "$cuerpo")
  curl "${args[@]}"
}

cuerpo() { sed '$d'; }
codigo() { tail -n1; }

login() {
  local respuesta
  respuesta=$(request POST /auth/login "" "{\"email\":\"$1\",\"password\":\"$PASSWORD\"}")
  if [[ $(echo "$respuesta" | codigo) != 200 ]]; then
    echo "No se pudo autenticar $1. ¿Está la API arriba y el seed cargado?" >&2
    exit 1
  fi
  echo "$respuesta" | cuerpo | jq -r .accessToken
}

echo "API: $API"

CLIENTE=$(login cliente@taller220.ec)
TECNICO=$(login tecnico@taller220.ec)
ADMIN=$(login admin@taller220.ec)
ok "login de cliente, técnico y administración"

# --- Equipo del cliente (se crea si la cuenta no tiene ninguno) ------------
EQUIPOS=$(request GET /equipos "$CLIENTE" | cuerpo)
EQUIPO_ID=$(echo "$EQUIPOS" | jq -r '.[0].id // empty')
if [[ -z $EQUIPO_ID ]]; then
  TIPO_ID=$(request GET /tipos-equipo "$CLIENTE" | cuerpo | jq -r '.[0].id')
  MARCA_ID=$(request GET /marcas "$CLIENTE" | cuerpo | jq -r '.[0].id')
  SERIE="SMOKE-$(date +%s)"
  CREADO=$(request POST /equipos "$CLIENTE" \
    "{\"tipoEquipoId\":$TIPO_ID,\"marcaId\":$MARCA_ID,\"modelo\":\"Equipo de humo\",\"numeroSerie\":\"$SERIE\"}")
  [[ $(echo "$CREADO" | codigo) == 201 ]] || { fail "no se pudo crear el equipo"; exit 1; }
  EQUIPO_ID=$(echo "$CREADO" | cuerpo | jq -r .id)
  ok "equipo de prueba creado (id $EQUIPO_ID)"
else
  ok "equipo existente del cliente (id $EQUIPO_ID)"
fi

# --- Crear solicitud -------------------------------------------------------
NUEVA=$(request POST /ordenes "$CLIENTE" \
  "{\"equipoId\":$EQUIPO_ID,\"fallaReportada\":\"Prueba de humo: no enfría y hace ruido.\",\"prioridad\":\"ALTA\"}")
[[ $(echo "$NUEVA" | codigo) == 201 ]] && ok "solicitud creada" || fail "no se creó la solicitud"
ORDEN_ID=$(echo "$NUEVA" | cuerpo | jq -r .id)
CODIGO=$(echo "$NUEVA" | cuerpo | jq -r .codigo)
ESTADO=$(echo "$NUEVA" | cuerpo | jq -r .estado)
[[ $ESTADO == RECIBIDO ]] && ok "nace en RECIBIDO ($CODIGO)" || fail "estado inicial inesperado: $ESTADO"

# --- Asignación ------------------------------------------------------------
TECNICO_ID=$(request GET /usuarios/tecnicos "$ADMIN" | cuerpo | jq -r '.[] | select(.email=="tecnico@taller220.ec") | .id')
ASIGNADA=$(request PATCH "/ordenes/$ORDEN_ID/asignacion" "$ADMIN" "{\"tecnicoId\":$TECNICO_ID}")
[[ $(echo "$ASIGNADA" | codigo) == 200 ]] && ok "asignada al técnico" || fail "no se pudo asignar"

# --- Diagnóstico y repuesto ------------------------------------------------
DIAG=$(request PUT "/ordenes/$ORDEN_ID/diagnostico" "$TECNICO" \
  '{"diagnostico":"Correa vencida. Se reemplaza.","manoObra":40.00}')
TOTAL=$(echo "$DIAG" | cuerpo | jq -r .total)
[[ $TOTAL == "40.00" ]] && ok "diagnóstico con total 40.00" || fail "total tras diagnóstico: $TOTAL"

REPUESTOS=$(request GET /repuestos "$TECNICO" | cuerpo)
REPUESTO_ID=$(echo "$REPUESTOS" | jq -r '[.[] | select(.stock > 0)][0].id')
STOCK_ANTES=$(echo "$REPUESTOS" | jq -r --argjson id "$REPUESTO_ID" '.[] | select(.id==$id) | .stock')
CON_REPUESTO=$(request POST "/ordenes/$ORDEN_ID/repuestos" "$TECNICO" "{\"repuestoId\":$REPUESTO_ID,\"cantidad\":1}")
[[ $(echo "$CON_REPUESTO" | codigo) == 200 ]] && ok "repuesto agregado" || fail "no se pudo agregar el repuesto"
STOCK_DESPUES=$(request GET /repuestos "$TECNICO" | cuerpo | jq -r --argjson id "$REPUESTO_ID" '.[] | select(.id==$id) | .stock')
[[ $STOCK_DESPUES -eq $((STOCK_ANTES - 1)) ]] && ok "stock descontado ($STOCK_ANTES → $STOCK_DESPUES)" || fail "stock no cambió como se esperaba"

# --- Flujo de estados ------------------------------------------------------
transicion() {
  local estado=$1 token=$2 extra=${3:-}
  request POST "/ordenes/$ORDEN_ID/transiciones" "$token" "{\"estado\":\"$estado\"$extra}"
}
for paso in DIAGNOSTICO ESPERANDO_APROBACION; do
  R=$(transicion "$paso" "$TECNICO")
  [[ $(echo "$R" | codigo) == 200 ]] && ok "técnico → $paso" || fail "falló la transición a $paso"
done

R=$(transicion APROBADO "$TECNICO")
[[ $(echo "$R" | codigo) == 403 ]] && ok "el técnico no puede aprobar (403)" || fail "el técnico pudo aprobar"

R=$(transicion APROBADO "$CLIENTE" ',"comentario":"Apruebo la cotización."')
[[ $(echo "$R" | codigo) == 200 ]] && ok "cliente aprueba" || fail "el cliente no pudo aprobar"

for paso in EN_REPARACION LISTO; do
  R=$(transicion "$paso" "$TECNICO")
  [[ $(echo "$R" | codigo) == 200 ]] && ok "técnico → $paso" || fail "falló la transición a $paso"
done

R=$(transicion EN_REPARACION "$TECNICO")
[[ $(echo "$R" | codigo) == 409 ]] && ok "transición inválida rechazada (409)" || fail "se aceptó una transición inválida"

# --- Pago y entrega --------------------------------------------------------
R=$(request POST "/ordenes/$ORDEN_ID/pagos" "$CLIENTE" '{"monto":10,"metodo":"EFECTIVO"}')
[[ $(echo "$R" | codigo) == 403 ]] && ok "el cliente no registra pagos (403)" || fail "el cliente pudo pagar"

SALDO=$(request GET "/ordenes/$ORDEN_ID" "$ADMIN" | cuerpo | jq -r .saldo)
R=$(request POST "/ordenes/$ORDEN_ID/pagos" "$ADMIN" "{\"monto\":$SALDO,\"metodo\":\"TARJETA\",\"referencia\":\"SMOKE\"}")
[[ $(echo "$R" | cuerpo | jq -r .saldo) == "0.00" ]] && ok "pago total, saldo 0" || fail "el saldo no quedó en 0"

R=$(transicion ENTREGADO "$ADMIN")
[[ $(echo "$R" | codigo) == 200 ]] && ok "administración entrega" || fail "no se pudo entregar"
GARANTIA=$(echo "$R" | cuerpo | jq -r .garantiaHasta)
[[ $GARANTIA != null && $GARANTIA != "" ]] && ok "garantía calculada hasta $GARANTIA" || fail "no se calculó la garantía"

# --- Calificación ----------------------------------------------------------
R=$(request POST "/ordenes/$ORDEN_ID/calificacion" "$CLIENTE" '{"puntuacion":5,"comentario":"Prueba de humo."}')
[[ $(echo "$R" | cuerpo | jq -r .estado) == CERRADO ]] && ok "calificación cierra la orden" || fail "la orden no se cerró"

# --- Seguridad -------------------------------------------------------------
R=$(request GET /ordenes "" "")
[[ $(echo "$R" | codigo) == 401 ]] && ok "sin token responde 401" || fail "sin token no respondió 401"

R=$(request GET "/ordenes/$ORDEN_ID" "$TECNICO" "")
[[ $(echo "$R" | codigo) == 200 ]] && ok "el técnico asignado ve la orden" || fail "el técnico no ve su orden"

echo
if [[ $FALLOS -eq 0 ]]; then
  echo "Prueba de humo completa: todos los controles pasaron."
else
  echo "Prueba de humo con $FALLOS fallo(s)."
  exit 1
fi
