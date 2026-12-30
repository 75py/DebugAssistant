#!/usr/bin/env python3
"""Collects the acceptance test output into a folder that GitHub shows as a page.

Usage: acceptance-report.py <acceptance folder> <report folder>

Fails unless every @Test in the acceptance folder and adb-switch-test.py ran and passed. Gradle alone is not enough: it
reports success when the app could not even be installed.

The folder gets README.md (results and screenshots), the screenshots and, for each failed test,
what was on the screen (.xml) and the device log (.txt).
"""
import collections
import os
import pathlib
import re
import shutil
import sys
import xml.etree.ElementTree as ET

module, report = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
outputs = module / "build" / "outputs"
expected = collections.Counter(
    name for f in (module / "src").rglob("*.kt") for name in re.findall(r"@Test\s+fun (\w+)", f.read_text())
)
expected.update(re.findall(r'^NAME = "(\w+)"', (module.parent / "scripts/adb-switch-test.py").read_text(), re.M))
ran, passed, problems = collections.Counter(), collections.Counter(), []
report.mkdir(parents=True, exist_ok=True)
files = sorted(p for p in outputs.rglob("*") if p.parent.name != "logcat" and p.suffix in (".png", ".xml", ".txt"))
rows, sections = [], []
for xml in sorted(outputs.rglob("TEST-*.xml")):
    for case in ET.parse(xml).getroot().iter("testcase"):
        name = case.get("name")
        problem = next((e for tag in ("failure", "error") if (e := case.find(tag)) is not None), None)
        skipped = case.find("skipped") is not None
        result = "❌ Failed" if problem is not None else "⚪ Skipped" if skipped else "✅ Passed"
        ran[name] += 1
        passed[name] += result.startswith("✅")
        rows.append(f"| {name} | {result} | {float(case.get('time', 0)):.0f} s |")
        lines = [f"## {result} {name}", ""]
        if problem is not None:
            reason = (problem.text or "")[:1000]
            lines += ["```", reason, "```", ""]
            print(f"{name}: {reason}\n")
        mine = [f for f in files if f.name.startswith(name + "-")]
        if not any(f.suffix == ".png" and f.stat().st_size for f in mine):
            problems.append(f"{name} left no screenshot.")
        for file in mine:
            shutil.copy(file, report / file.name)
            if file.suffix == ".png":
                lines.append(f'<img src="{file.name}" width="260" title="{file.stem}">')
            else:
                lines.append(f"\n[{file.name}]({file.name})\n")
                if file.suffix == ".txt":
                    print(f"{file.name}:\n{file.read_text(errors='replace')[-4000:]}\n")
        sections += lines + [""]

problems += [f"{name} did not run and pass exactly once." for name in expected | ran if not ran[name] == passed[name] == expected[name]]
verdict = f"{'❌' if problems or not expected else '✅'} {passed.total()} of {expected.total()} tests passed."
summary = "\n".join(["# Acceptance tests", "", verdict, *[f"- {p}" for p in problems], "", "| Test | Result | Time |", "| --- | --- | --- |", *rows, ""])
print(summary)
source = ""
if "GITHUB_RUN_ID" in os.environ:
    env = os.environ
    repo = f"{env['GITHUB_SERVER_URL']}/{env['GITHUB_REPOSITORY']}"
    source = f"`{env.get('GITHUB_HEAD_REF') or env['GITHUB_REF_NAME']}`, [run]({repo}/actions/runs/{env['GITHUB_RUN_ID']})\n\n"
(report / "README.md").write_text(summary + "\n" + source + "\n".join(sections), encoding="utf-8")
if path := os.environ.get("GITHUB_STEP_SUMMARY"):
    with open(path, "a", encoding="utf-8") as f:
        f.write(summary)
if not verdict.startswith("✅"):
    sys.exit(verdict)
