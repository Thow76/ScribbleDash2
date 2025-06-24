from PyPDF2 import PdfReader
import os

# Scan and extract text from every PDF in the docs folder
docs_dir = os.path.join(os.path.dirname(__file__), 'docs')
for pdf in os.listdir(docs_dir):
    if not pdf.lower().endswith('.pdf'):
        continue
    path = os.path.join(docs_dir, pdf)
    reader = PdfReader(path)
    print(f"\n=== Extracting from {pdf} ===")
    for i, page in enumerate(reader.pages, start=1):
        text = page.extract_text() or ''
        print(f"--- Page {i} ---")
        print(text)
