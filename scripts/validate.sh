#!/usr/bin/env bash
set -u

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT" || exit 1

RESOURCES=src/test/resources/projects
OUTPUT=output
REFERENCE=output/reference
JAR=target/assembler.jar
ASSEMBLER=tools/Assembler.sh

TESTS=(
  "6/add/Add"
  "6/max/MaxL"
  "6/rect/RectL"
  "6/pong/PongL"
  "6/max/Max"
  "6/rect/Rect"
  "6/pong/Pong"
)

PAIRS=(
  "6/max/Max 6/max/MaxL"
  "6/rect/Rect 6/rect/RectL"
  "6/pong/Pong 6/pong/PongL"
)

first_difference() {
  cmp "$1" "$2" 2>&1 | grep -o 'line [0-9]*' | head -n 1
}

if ! ./mvnw -q -DskipTests package; then
  echo "build failed"
  exit 1
fi

rm -rf "$OUTPUT"
mkdir -p "$OUTPUT"

passed=0
for path in "${TESTS[@]}"; do
  name="$(basename "$path")"
  dir="$(dirname "$path")"
  mkdir -p "$OUTPUT/$dir" "$REFERENCE/$dir"
  cp "$RESOURCES/$path.asm" "$OUTPUT/$dir/"
  cp "$RESOURCES/$path.asm" "$REFERENCE/$dir/"

  sh "$ASSEMBLER" "$ROOT/$REFERENCE/$path.asm" > "$REFERENCE/$path.log" 2>&1
  if [ ! -f "$REFERENCE/$path.hack" ]; then
    echo "FAIL $path (reference: $(tail -n 1 "$REFERENCE/$path.log"))"
  elif ! java -jar "$JAR" "$OUTPUT/$path.asm" > "$OUTPUT/$path.log" 2>&1; then
    echo "FAIL $path ($(head -n 1 "$OUTPUT/$path.log"))"
  elif ! cmp -s "$OUTPUT/$path.hack" "$REFERENCE/$path.hack"; then
    echo "FAIL $path (differs from reference at $(first_difference "$OUTPUT/$path.hack" "$REFERENCE/$path.hack"))"
  else
    echo "OK   $path"
    passed=$((passed + 1))
  fi
done

for entry in "${PAIRS[@]}"; do
  read -r symbolic symbolless <<< "$entry"
  label="$symbolic = $(basename "$symbolless")"
  if [ ! -f "$OUTPUT/$symbolic.hack" ] || [ ! -f "$OUTPUT/$symbolless.hack" ]; then
    echo "FAIL $label (missing .hack)"
  elif ! cmp -s "$OUTPUT/$symbolic.hack" "$OUTPUT/$symbolless.hack"; then
    echo "FAIL $label (differs at $(first_difference "$OUTPUT/$symbolic.hack" "$OUTPUT/$symbolless.hack"))"
  else
    echo "OK   $label"
    passed=$((passed + 1))
  fi
done

total=$((${#TESTS[@]} + ${#PAIRS[@]}))
echo "$passed/$total OK"
[ "$passed" -eq "$total" ]
