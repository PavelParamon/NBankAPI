#!/bin/bash

REPORT="swagger-coverage-results.json"
THRESHOLD=50

if [[ ! -f "$REPORT" ]]; then
    echo "ERROR: Swagger coverage report not found"
    exit 1
fi

COVERAGE=$(jq -r '
    .coverageOperationMap.counter as $counter |
    if $counter.all == 0 then
        error("No API operations found")
    else
        ($counter.full * 100 / $counter.all)
    end
' "$REPORT") || exit 1

echo "API coverage: ${COVERAGE}%"
echo "Required coverage: ${THRESHOLD}%"

if (( $(echo "$COVERAGE < $THRESHOLD" | bc -l) )); then
    echo "QUALITY GATE FAILED"
    exit 1
fi

echo "QUALITY GATE PASSED"
