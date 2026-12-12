#!/usr/bin/env bash
# One-command demo: builds everything and starts all services with in-memory databases (no MySQL needed).
# Usage: ./scripts/demo.sh start | stop | status
set -euo pipefail
cd "$(dirname "$0")/.."
RUN=.demo
SERVICES="eureka-server api-gateway authentication-service user-service admin-service filetransfer-service"
export SPRING_PROFILES_ACTIVE=demo
export JWT_SECRET="${JWT_SECRET:-demo-only-secret-demo-only-secret-123456}"

wait_for() { for _ in $(seq 1 90); do curl -fs "$1" >/dev/null 2>&1 && return 0; sleep 1; done; echo "timeout waiting for $1"; return 1; }

case "${1:-start}" in
  start)
    mkdir -p $RUN
    [ -f filetransfer-service/target/filetransfer-service-0.0.1-SNAPSHOT.jar ] || mvn -B -q -DskipTests clean install
    for s in $SERVICES; do
      nohup java -jar "$s/target/$s-0.0.1-SNAPSHOT.jar" > "$RUN/$s.log" 2>&1 &
      echo $! > "$RUN/$s.pid"
      [ "$s" = eureka-server ] && wait_for http://localhost:8761/actuator/health || true
    done
    wait_for http://localhost:8095/actuator/health
    wait_for http://localhost:8081/actuator/health
    wait_for http://localhost:9090/user-service/   # gateway has discovered the services
    echo "Backend is up: gateway http://localhost:9090  |  Eureka http://localhost:8761"
    echo "Start the UI with:  cd product-webapp/dashboard-frontend && npm install && npm start"
    ;;
  stop)
    for s in $SERVICES; do [ -f "$RUN/$s.pid" ] && kill "$(cat "$RUN/$s.pid")" 2>/dev/null || true; rm -f "$RUN/$s.pid"; done
    echo "stopped" ;;
  status)
    curl -s http://localhost:8761/eureka/apps -H 'Accept: application/json' \
      | python3 -c "import sys,json;[print(a['name'],len(a['instance'])) for a in json.load(sys.stdin)['applications']['application']]" ;;
esac
