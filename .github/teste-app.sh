#!/usr/bin/env bash
# Testa a aplicação em modo demonstração. Uso: teste-app.sh http://localhost:8080
set -euo pipefail
URL="$1"
JSON='Content-Type: application/json'

verificar() { # descrição, status esperado, argumentos do curl
  local descricao="$1" esperado="$2" recebido
  shift 2
  recebido=$(curl -s -m 20 -o /dev/null -w '%{http_code}' "$@")
  echo "$descricao: $recebido (esperado $esperado)"
  [ "$recebido" = "$esperado" ]
}

primeiro_id() { sed -E 's/^\[?\{"id":([0-9]+).*/\1/'; }

echo "Aguardando a aplicação..."
curl -s -o /dev/null --retry 40 --retry-delay 3 --retry-all-errors -f "$URL/api/configuracao"
curl -sf "$URL/api/configuracao" | grep -q '"demonstracao":true'

verificar "Página inicial" 200 "$URL/"
verificar "Rota do React" 200 "$URL/gerenciar"
SCRIPT=$(curl -sf "$URL/" | grep -oE '/assets/[^"]+\.js' | head -1)
verificar "JavaScript do front-end" 200 "$URL$SCRIPT"

USUARIO=$(curl -sf "$URL/api/usuarios" | primeiro_id)
QUADRA=$(curl -sf "$URL/api/quadras" | primeiro_id)
RESERVA="{\"quadraId\":$QUADRA,\"usuarioId\":$USUARIO,\"dataHoraInicio\":\"2099-01-10T10:00:00\",\"dataHoraFim\":\"2099-01-10T11:00:00\"}"
ID=$(curl -sf -H "$JSON" -d "$RESERVA" "$URL/api/reservas" | primeiro_id)
echo "Reserva criada: $ID"
verificar "Reserva no mesmo horário" 409 -H "$JSON" -d "$RESERVA" "$URL/api/reservas"
verificar "Excluir usuário com reserva" 409 -X DELETE "$URL/api/usuarios/$USUARIO"
verificar "Excluir reserva" 204 -X DELETE "$URL/api/reservas/$ID"
echo "Tudo certo!"
