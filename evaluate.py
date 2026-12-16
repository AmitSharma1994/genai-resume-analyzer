"""Run against the active server. Bedrock profile incurs up to ten model calls plus retries."""
import json, urllib.request, pathlib, os
cases = json.loads(pathlib.Path("src/test/resources/cases.json").read_text(encoding="utf8"))
valid = correct = 0
for i, case in enumerate(cases, 1):
    port = int(os.getenv("ANALYZER_PORT", "8080"))
    request = urllib.request.Request(f"http://127.0.0.1:{port}/analyze",
        json.dumps({"resume":case["resume"]}).encode(), {"Content-Type":"application/json"})
    try:
        with urllib.request.urlopen(request, timeout=40) as r:
            skills = json.load(r)["skills"]
        valid += 1
        match = sorted(x["name"] for x in skills) == sorted(case["expected"])
        correct += match
        print(i, "match" if match else "mismatch")
    except Exception as e:
        print(i, type(e).__name__)
print(f"{valid}/10 accepted, {correct}/10 exact")
raise SystemExit(int(valid != 10 or correct < 9))
