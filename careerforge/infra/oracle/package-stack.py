#!/usr/bin/env python3
"""Builds infra/oracle/careerforge-stack.zip (the OCI Resource Manager stack) from infra/oracle/stack/.

The zip is reproducible (fixed timestamps and order), so it changes only when the stack files change.
Run after editing anything in stack/:  python3 infra/oracle/package-stack.py
"""
import pathlib
import zipfile

HERE = pathlib.Path(__file__).resolve().parent
FILES = ["main.tf", "variables.tf", "outputs.tf", "schema.yaml", "cloud-init.sh.tftpl"]
OUT = HERE / "careerforge-stack.zip"

with zipfile.ZipFile(OUT, "w", compression=zipfile.ZIP_DEFLATED) as z:
    for name in FILES:
        info = zipfile.ZipInfo(name, date_time=(2026, 1, 1, 0, 0, 0))
        info.external_attr = 0o644 << 16
        info.compress_type = zipfile.ZIP_DEFLATED
        z.writestr(info, (HERE / "stack" / name).read_bytes())
print(f"wrote {OUT.relative_to(HERE.parent.parent)} ({OUT.stat().st_size} bytes)")
