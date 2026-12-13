#!/usr/bin/env bash
set -euo pipefail

case "${1:-no-dynamic-agents}" in
  no-dynamic-agents)
      flags=(-XX:-EnableDynamicAgentLoading)
      ;;
  no-attach)
      flags=(-XX:+DisableAttachMechanism)
      ;;
  *)
      echo "usage: $0 [no-dynamic-agents|no-attach]" >&2
      exit 1
      ;;
esac

exec java "${flags[@]}" -jar orders-api/build/libs/orders-api.jar