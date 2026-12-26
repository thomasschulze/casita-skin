#!/usr/bin/env bash
# PostToolUse: once the preview skill's show.py has shown a picture, end Claude's turn, so the owner can look at it and
# answer. A shown picture is a command that runs show.py and a line "Preview: <path>" in its output; a command that only
# mentions the script lacks one of them, and so does a failed run. In a subagent, ending the turn would only lose its
# report, so there Claude is told to hand that on with the paths.
# It runs after every Bash call, so all others leave before Python starts.
input=$(cat)
case "$input" in *show.py*) ;; *) exit 0 ;; esac
# On Windows python3 can be the Microsoft Store stub, which only fails; python is the real one there.
python=python3
"$python" -c '' </dev/null >/dev/null 2>&1 || python=python
printf '%s' "$input" | "$python" -c '
import json, re, sys
call = json.load(sys.stdin.buffer)
# Python or a variable that holds it, its flags, then a path that ends in show.py, in quotes if it has spaces.
runs_show = r"""(python[\w.]*|\$\{?\w+\}?)["\x27]?(\s+-\w+)*\s+("[^"\n]*|\x27[^\x27\n]*|[^\s;&|]*)(?<![\w-])show\.py\b"""
if not re.search(runs_show, call["tool_input"]["command"]):
    sys.exit()
response = call.get("tool_response")
# A failed call has the error as a string here.
output = response.get("stdout", "") if isinstance(response, dict) else ""
paths = [path.strip() for path in re.findall(r"^Preview: (.+)$", output, re.MULTILINE)]
if not paths:
    sys.exit()
if "agent_id" in call:
    answer = {"decision": "block", "reason": "A subagent does not show previews. Hand over your report with the paths, as the preview skill says under \"Show the owner\": the main session shows both and waits for the owner."}
else:
    answer = {"continue": False, "stopReason": "Preview ready: " + ", ".join(paths) + ". Answer any questions above, and tell Claude what to change or to go on."}
print(json.dumps(answer))
'
