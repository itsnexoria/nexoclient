#!/usr/bin/env python3
"""Regenerates docs/MODULES.md and docs/COMMANDS.md from the source code.
Run from the repository root:  python3 tools/gen_docs.py
Module names, descriptions, options, defaults, ranges and tooltips are all read from the Java files,
so the docs can't drift away from the client."""
import glob
import os
import re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "src/client/java/net/nexoria/client")
STR = r'"((?:[^"\\]|\\.)*)"'


def unescape(s):
    s = re.sub(r"\\u00a7.", "", s)
    return s.replace('\\"', '"').replace("\\\\", "\\").replace("\\n", " ")


# ---- tooltips ----
tips = {}
tips_src = open(os.path.join(SRC, "core/Tips.java"), encoding="utf-8").read()
for m in re.finditer(r't\(' + STR + r'\s*,\s*' + STR + r'\s*,\s*' + STR + r'\)', tips_src):
    tips[(unescape(m.group(1)), unescape(m.group(2)))] = unescape(m.group(3))


def tip(module, setting):
    return tips.get((module, setting)) or tips.get(("*", setting)) or ""


BASE = [("Hold Bind", "On/off", "off"), ("Show In List", "On/off", "on"), ("Favorite", "On/off", "off")]
ORDER = ["COMBAT", "MOVEMENT", "RENDER", "PLAYER", "CLIENT"]
modules = {}

for path in sorted(glob.glob(os.path.join(SRC, "modules/*.java"))):
    src = open(path, encoding="utf-8").read()
    m = re.search(r'super\(\s*' + STR + r'\s*,\s*' + STR + r'\s*,\s*Category\.(\w+)', src)
    if not m:
        continue
    name, desc, cat = unescape(m.group(1)), unescape(m.group(2)), m.group(3)
    settings = []
    for s in re.finditer(r'\b(bool|num|mode|color)\(' + STR + r'\s*,\s*([^;]*?)\);', src):
        kind, label, rest = s.group(1), unescape(s.group(2)), s.group(3)
        if kind == "bool":
            settings.append((label, "On/off", "on" if rest.strip().startswith("true") else "off"))
        elif kind == "num":
            parts = [p.strip() for p in rest.split(",")]
            if len(parts) >= 4:
                settings.append((label, "Number", parts[0] + "  (" + parts[1] + " to " + parts[2] + ", step " + parts[3] + ")"))
        elif kind == "mode":
            opts = re.findall(STR, rest)
            default = unescape(opts[0]) if opts else ""
            choices = ", ".join(unescape(o) for o in opts[1:]) if len(opts) > 1 else ""
            settings.append((label, "Choice", default + "  (one of: " + choices + ")"))
        elif kind == "color":
            settings.append((label, "Color", rest.strip().split(",")[0]))
    modules.setdefault(cat, []).append((name, desc, settings))

# ---- menu buttons (UiActions) ----
ui_src = open(os.path.join(SRC, "core/UiActions.java"), encoding="utf-8").read()
CALL = r'(?:command|askOne|ask)\(m,\s*' + STR + r'\s*,\s*' + STR


def buttons_in(body, what=""):
    found = []
    for b in re.finditer(CALL, body):
        label, text = unescape(b.group(1)), unescape(b.group(2))
        found.append((label, text.replace('" + what + "', what)))
    return found


helper = {}
for h in ("blockList", "itemList"):
    mm = re.search(r'public static void ' + h + r'\(Module m, String cmd, String what\) \{(.*?)\n\t\}', ui_src, re.S)
    helper[h] = mm.group(1) if mm else ""
private = {}
for mm in re.finditer(r'private static void (\w+)\(Module m\) \{(.*?)\n\t\}', ui_src, re.S):
    private[mm.group(1)] = mm.group(2)
buttons = {}
install = re.search(r'public static void install\(\) \{(.*?)\n\t\}', ui_src, re.S).group(1)
for mm in re.finditer(r'(blockList|itemList)\(ModuleManager\.get\("(\w+)"\), "(\w+)", "([^"]+)"\)', install):
    kind, module, _cmd, what = mm.groups()
    buttons.setdefault(module, []).extend(buttons_in(helper[kind], what))
for mm in re.finditer(r'\b(\w+)\(ModuleManager\.get\("(\w+)"\)\);', install):
    fn, module = mm.groups()
    if fn in private:
        buttons.setdefault(module, []).extend(buttons_in(private[fn]))

out = ["# Modules", "",
       "Generated from the source by `tools/gen_docs.py`. Every module also has **Hold Bind**, **Show In List** and **Favorite**.",
       "Hover any option in the menu for the same explanation, middle-click an option to reset it, and use **Reset all options** at the bottom of a module.", ""]
total = sum(len(v) for v in modules.values())
out.append("%d modules in %d categories." % (total, len(modules)))
out.append("")
for cat in ORDER:
    mods = sorted(modules.get(cat, []), key=lambda x: x[0].lower())
    if not mods:
        continue
    out.append("## " + cat.capitalize())
    out.append("")
    for name, desc, settings in mods:
        out.append("### " + name)
        out.append("")
        out.append(desc)
        out.append("")
        if settings:
            out.append("| Option | Type | Default | What it does |")
            out.append("|---|---|---|---|")
            for label, kind, default in settings:
                out.append("| %s | %s | %s | %s |" % (label, kind, default.replace("|", "/"), tip(name, label).replace("|", "/")))
            out.append("")
        if name in buttons:
            out.append("**Buttons** (at the bottom of the options, the same as the chat commands):")
            out.append("")
            for label, text in buttons[name]:
                out.append("- **%s**: %s" % (label, text))
            out.append("")
open(os.path.join(ROOT, "docs/MODULES.md"), "w", encoding="utf-8").write("\n".join(out))

# ---- commands ----
cmds = ["# Commands", "", "Type these in chat. They start with a dot and are never sent to the server.", "",
        "| Command | What it does |", "|---|---|"]
src = open(os.path.join(SRC, "core/Commands.java"), encoding="utf-8").read()
seen = set()
for m in re.finditer(r'say\(' + STR + r'\);', src):
    line = unescape(m.group(1)).strip()
    if not line.startswith(".") or line in seen:
        continue
    seen.add(line)
    parts = re.split(r"\s{2,}", line, maxsplit=1)
    usage = parts[0]
    text = parts[1] if len(parts) > 1 else ""
    cmds.append("| `%s` | %s |" % (usage.replace("|", "\\|"), text.replace("|", "\\|")))
open(os.path.join(ROOT, "docs/COMMANDS.md"), "w", encoding="utf-8").write("\n".join(cmds) + "\n")
print("wrote docs/MODULES.md (%d modules) and docs/COMMANDS.md (%d commands)" % (total, len(seen)))
