#!/usr/bin/env bash
# Run the PRODUCTION Fabric server (gradle prodServer: CityWorld, Terrarium Expanded, Architectury and this jar, as a
# player's server loads them) until a line appears in its log, then stop it.
#   scripts/prodserver.sh "<java -D options>" "<log marker, a grep -E pattern>" [seconds to wait, default 900]
#   e.g. scripts/prodserver.sh "-Dcityworld.probe=survey:sites -Dcityworld.probe.at=5931,-64" "PROBE complete"
# The world (run-mc<version>-fabric/world) is kept but for its regions: its datapacks folder carries the Earth
# settings. The server is stopped by job-control process group, then by its working directory: never by a name.
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; cd "$ROOT"
export JAVA_HOME="${JAVA_HOME:-$ROOT/tools/jdk21}"; export PATH="$JAVA_HOME/bin:$PATH"
MC=$(grep '^minecraft_version=' gradle.properties | cut -d= -f2); RUN="run-mc$MC-fabric"
OPTS="${1:-}"; MARK="${2:-Done \(}"; WAIT="${3:-900}"
stop_leftover() {
    for p in $(pgrep -x java); do
        [ "$(readlink /proc/$p/cwd 2>/dev/null)" = "$ROOT/$RUN" ] || continue
        kill "$p"; for _ in 1 2 3 4 5 6 7 8 9 10; do kill -0 "$p" 2>/dev/null || break; sleep 1; done
        kill -KILL "$p" 2>/dev/null
    done
}
stop_leftover
rm -rf "$RUN/world/region" "$RUN/world/entities" "$RUN/world/poi" "$RUN/world/level.dat" "$RUN/world/level.dat_old" "$RUN/world/session.lock" "$RUN/logs/latest.log"
LOG="$ROOT/build/prodserver.log"; mkdir -p build
set -m
if [ -n "$OPTS" ]; then ./gradlew prodServer "-PprodJvmArgs=$OPTS" --console=plain > "$LOG" 2>&1 & else ./gradlew prodServer --console=plain > "$LOG" 2>&1 & fi
PID=$!
set +m
for _ in $(seq 1 $((WAIT / 5))); do
    grep -aqE "$MARK" "$RUN/logs/latest.log" 2>/dev/null && break
    kill -0 "$PID" 2>/dev/null || break
    sleep 5
done
grep -aqE "$MARK" "$RUN/logs/latest.log" 2>/dev/null && echo "marker seen" || echo "NO MARKER (see $LOG and $RUN/logs/latest.log)"
kill -TERM "-$PID" 2>/dev/null
for _ in 1 2 3 4 5 6 7 8 9 10; do kill -0 "-$PID" 2>/dev/null || break; sleep 1; done
kill -KILL "-$PID" 2>/dev/null
wait "$PID" 2>/dev/null
stop_leftover
