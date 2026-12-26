#!/usr/bin/env bash
set -euo pipefail
container=$(docker run -d -p 127.0.0.1::8080 "${1:?Specify image}")
trap 'docker rm -f "$container" >/dev/null' EXIT
address=$(docker port "$container" 8080/tcp)
base="http://$address"
curl -fsS --retry 8 --retry-delay 1 --retry-all-errors --max-time 3 "$base/api/health" >/dev/null
python3 - "$base" <<'PY'
import json, sys, unittest
from urllib.error import HTTPError
from urllib.request import Request, urlopen

class PlanAPI(unittest.TestCase):
    def test_plan(self):
        cases = [
            ('health', '/api/health', 'GET', 200, {'status': 'ok'}),
            ('exact fit', '55/25/5', 'GET', 200, {'blocks': 2, 'remaining': 0}),
            ('one minute less', '54/25/5', 'GET', 200, {'blocks': 1, 'remaining': 29}),
            ('zero duration', '55/0/5', 'GET', 400, {'error': 'invalid input'}),
            ('missing pause', '55/25', 'GET', 400, {'error': 'invalid input'}),
            ('wrong method', '55/25/5', 'POST', 405, {'error': 'GET required'}),
        ]
        for name, path, method, status, body in cases:
            with self.subTest(name=name):
                target = path if path.startswith('/') else f'/api/plan/{path}'
                request = Request(f'{sys.argv[1]}{target}', method=method)
                try:
                    response = urlopen(request, timeout=5)
                except HTTPError as error:
                    response = error
                with response:
                    actual = json.load(response)
                    print(name, response.status, actual)
                    self.assertEqual((response.status, actual), (status, body))

unittest.main(argv=['e2e'], verbosity=2)
PY
