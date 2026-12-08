"""Ensaios sintéticos de host. Executar com Python 3 e dependências do README."""
import io
import json
import platform
import sqlite3
import statistics
import subprocess
import tempfile
import time
from pathlib import Path

import fitz
import numpy as np
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from PIL import Image, ImageDraw, ImageFont
from reportlab.pdfgen import canvas

results = {"host": platform.platform(), "python": platform.python_version(),
           "sqlite": sqlite3.sqlite_version, "pymupdf": fitz.VersionBind,
           "numpy": np.__version__, "corpus": "sintético", "runs": 7}


def measure(label, fn):
    fn()
    samples = []
    for _ in range(7):
        start = time.perf_counter_ns()
        details = fn()
        samples.append(round((time.perf_counter_ns() - start) / 1e6, 3))
    results[label] = dict(median_ms=statistics.median(samples),
                          min_ms=min(samples), max_ms=max(samples),
                          samples_ms=samples, details=details)


def geometry():
    image = Image.new("L", (1600, 1200), 255)
    out = image.transform((1000, 800), Image.Transform.PERSPECTIVE,
                          (1, .08, 50, .03, 1, 30, .0001, .00003),
                          Image.Resampling.BILINEAR)
    assert out.getpixel((20, 20)) == 255
    return {"output_pixels": out.width * out.height}


def filters():
    y, x = np.ogrid[:1200, :1600]
    data = ((x + y) % 256).astype(np.uint8)
    output = np.where(data >= 128, 255, 0).astype(np.uint8)
    assert set(np.unique(output)) == {0, 255}
    return {"pixels": output.size, "operation": "global threshold + verification"}


def ocr():
    expected = "SCAN NEW synthetic document 12345"
    image = Image.new("L", (1100, 120), 255)
    ImageDraw.Draw(image).text((20, 20), expected, fill=0,
                               font=ImageFont.truetype("DejaVuSans.ttf", 44))
    buf = io.BytesIO()
    image.save(buf, format="PNG")
    out = subprocess.run(["tesseract", "stdin", "stdout", "-l", "eng", "--psm", "7"],
                         input=buf.getvalue(), capture_output=True, check=True)
    actual = out.stdout.decode().strip()
    return {"expected": expected, "actual": actual, "exact_match": actual == expected}


def pdf(pages):
    buf = io.BytesIO()
    writer = canvas.Canvas(buf, invariant=1)
    for i in range(pages):
        writer.drawString(36, 700, f"SCAN page {i}")
        writer.line(36, 690, 100, 690)
        writer.showPage()
    writer.save()
    with fitz.open(stream=buf.getvalue(), filetype="pdf") as doc:
        assert len(doc) == pages
        assert f"SCAN page {pages - 1}" in doc[-1].get_text()
    return {"pages": pages, "bytes": len(buf.getvalue())}


def crypto():
    import os
    data = b"a" * (4 * 1024 * 1024)
    key = AESGCM(AESGCM.generate_key(bit_length=256))
    nonce = os.urandom(12)
    payload = key.encrypt(nonce, data, b"document:v1")
    assert key.decrypt(nonce, payload, b"document:v1") == data
    from cryptography.exceptions import InvalidTag
    try:
        key.decrypt(nonce, payload[:-1] + bytes([payload[-1] ^ 1]), b"document:v1")
    except InvalidTag:
        return {"plaintext_bytes": len(data), "tamper_rejected": True}
    raise AssertionError("Tampered ciphertext accepted")


def db():
    with tempfile.TemporaryDirectory() as dirname:
        from contextlib import closing
        with closing(sqlite3.connect(Path(dirname) / "corpus.db")) as conn:
            mode = conn.execute("PRAGMA journal_mode=WAL").fetchone()[0]
            conn.execute("CREATE VIRTUAL TABLE text_index USING fts4(body, tokenize=unicode61)")
            with conn:
                conn.executemany("INSERT INTO text_index VALUES (?)",
                                 ((f"document scan alpha item {i}",) for i in range(10000)))
            count = conn.execute("SELECT count(*) FROM text_index WHERE body MATCH ?",
                                 ("alpha",)).fetchone()[0]
            assert count == 10000
    return {"inserted_and_matched": count, "journal": mode}


def redaction():
    with fitz.open() as doc:
        page = doc.new_page()
        page.insert_text((36, 60), "SYNTHETIC_SENTINEL_1637")
        page.insert_text((36, 160), "KEEP_THIS")
        page.add_redact_annot(fitz.Rect(30, 40, 240, 70))
        assert page.apply_redactions()
        encoded = doc.tobytes(garbage=4, deflate=True)
    with fitz.open(stream=encoded, filetype="pdf") as doc:
        assert "SYNTHETIC_SENTINEL_1637" not in doc[0].get_text()
        assert "KEEP_THIS" in doc[0].get_text()
        assert all(b"SYNTHETIC_SENTINEL_1637" not in (doc.xref_stream(x) or b"")
                   for x in range(1, doc.xref_length()) if doc.xref_is_stream(x))
    pipe = subprocess.run(["pdftotext", "-", "-"], input=encoded, capture_output=True, check=True)
    assert b"KEEP_THIS" in pipe.stdout and b"SYNTHETIC_SENTINEL_1637" not in pipe.stdout
    return {"native_text_extractors": 2, "sanitized_cases": 1, "bytes": len(encoded)}


if __name__ == "__main__":
    results["tesseract"] = subprocess.check_output(["tesseract", "--version"],
                                                  text=True).splitlines()[0]
    for label, fn in [("poc03_geometry", geometry), ("poc04_filters", filters),
                      ("poc05_ocr_single_english_line", ocr), ("poc07_pdf_10", lambda: pdf(10)),
                      ("poc08_pdf_500", lambda: pdf(500)), ("poc09_crypto", crypto),
                      ("poc11_fts", db), ("poc15_redaction", redaction)]:
        measure(label, fn)
    print(json.dumps(results, indent=2, ensure_ascii=False))
