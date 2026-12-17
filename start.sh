#!/usr/bin/env bash
# =====================================================================
# CodeAlpha Student Grade Tracker — Live Demo Startup
# =====================================================================
set -euo pipefail

cd "$(dirname "$0")"

JAVA_CMD="${JAVA_CMD:-}"
if [ -z "$JAVA_CMD" ]; then
    if command -v java >/dev/null 2>&1; then JAVA_CMD="java"
    elif [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ]; then JAVA_CMD="$JAVA_HOME/bin/java"
    elif [ -x "/d/advancedJava/jdk-24/bin/java" ]; then JAVA_CMD="/d/advancedJava/jdk-24/bin/java"
    else echo "ERROR: Could not find java." >&2; exit 1; fi
fi

MVN_CMD="${MVN_CMD:-}"
if [ -z "$MVN_CMD" ]; then
    if command -v mvn >/dev/null 2>&1; then MVN_CMD="mvn"
    elif [ -x "C:/Users/Eshwar Boini/.m2/wrapper/dists/apache-maven-3.9.9/977a63e90f436cd6ade95b4c0e10c20c/bin/mvn.cmd" ]; then MVN_CMD="C:/Users/Eshwar Boini/.m2/wrapper/dists/apache-maven-3.9.9/977a63e90f436cd6ade95b4c0e10c20c/bin/mvn.cmd"
    else echo "ERROR: Could not find maven (mvn)." >&2; exit 1; fi
fi

GSON_JAR=""
[ -z "$GSON_JAR" ] && GSON_JAR=$(find "$HOME/.m2/repository/com/google/code/gson/gson" -name "gson-*.jar" 2>/dev/null | head -1 || true)
if [ -z "$GSON_JAR" ]; then
    echo "ERROR: Could not find gson jar in ~/.m2. Run 'mvn package' once." >&2; exit 1
fi

PORT="${1:-8090}"

echo "================================================================"
echo " CodeAlpha Student Grade Tracker"
echo "================================================================"
echo " Java:  $JAVA_CMD"
echo " Maven: $MVN_CMD"
echo " Gson:  $GSON_JAR"
echo " Port:  $PORT"
echo "================================================================"

echo "[1/2] Building with Maven..."
"$MVN_CMD" -q package

echo "[2/2] Starting server on http://localhost:$PORT/"
echo "   Frontend: http://localhost:$PORT/"
echo "   API:      http://localhost:$PORT/api/students"
echo "   Press Ctrl+C to stop."
echo "------------------------------------------------------------"
"$JAVA_CMD" -cp "target/classes;$GSON_JAR" com.github.codealpha.GradeServer "$PORT"
