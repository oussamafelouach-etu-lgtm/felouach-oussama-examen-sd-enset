#!/usr/bin/env bash
set -euo pipefail

base="${1:-http://localhost:3000}"
curl --fail --silent --show-error --retry 24 --retry-all-errors --retry-delay 5 "$base/" > /dev/null
curl --fail --silent --show-error --retry 24 --retry-all-errors --retry-delay 5 "$base/api/beneficiaries" > /dev/null
curl --fail --silent --show-error --retry 12 --retry-all-errors --retry-delay 5 "$base/api/transfers" > /dev/null

post() {
  curl --fail-with-body --silent --show-error -X POST -H 'Content-Type: application/json' -d "$2" "$base/api/$1"
}

wait_for() {
  local path="$1" filter="$2"
  for attempt in {1..20}; do
    if curl --fail --silent "$base/api/$path" | jq -e "$filter" > /dev/null; then
      return
    fi
    sleep 2
  done
  echo "Projection indisponible : $path" >&2
  return 1
}

beneficiary=$(post beneficiaries '{"firstName":"Salma","lastName":"Mansouri","rib":"000000000000000000000098","personType":"PHYSICAL"}' | jq -er .id)
wait_for "beneficiaries/$beneficiary" '.firstName == "Salma"'

payment=$(jq -n --arg id "$beneficiary" '{beneficiaryId: $id, sourceRib: "000000000000000000000098", amount: 125.50, description: "Test POC", type: "NORMAL"}')
transfer=$(post transfers "$payment" | jq -er .id)
wait_for "transfers/$transfer" '.status == "PENDING"'
curl --fail-with-body --silent --show-error -X PATCH   -H 'Content-Type: application/json' -d '{"status":"EXECUTED"}' "$base/api/transfers/$transfer/status"
wait_for "transfers/$transfer" '.status == "EXECUTED"'

for attempt in {1..20}; do
  if post chat '{"message":"Liste des bénéficiaires"}' | jq -e '.answer | contains("Salma Mansouri")' > /dev/null; then
    exit 0
  fi
  sleep 3
done
echo "Consultation MCP indisponible." >&2
exit 1
