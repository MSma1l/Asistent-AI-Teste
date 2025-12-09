FROM python:3.11-slim

# instalăm tesseract și pachetele necesare
RUN apt-get update \
 && apt-get install -y --no-install-recommends \
    tesseract-ocr \
    tesseract-ocr-ron \
    libtesseract-dev \
    libleptonica-dev \
    pkg-config \
    poppler-utils \
 && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# instalăm Python libs
COPY ocr_worker.py /app/ocr_worker.py
RUN pip install --no-cache-dir pillow pytesseract

# mount point comun pentru fișiere
VOLUME ["/data"]

CMD ["python", "/app/ocr_worker.py"]
