#!/usr/bin/env python3
import time
import os
from PIL import Image
import pytesseract

# dacă tesseract este în /usr/bin (implicit în multe containere), setăm calea
pytesseract.pytesseract.tesseract_cmd = "/usr/bin/tesseract"

IMAGE_PATH = "/data/screencrack.png"
TEXT_PATH = "/data/text.txt"

print("OCR worker pornit - aștept imaginea:", IMAGE_PATH)

while True:
    try:
        if os.path.exists(IMAGE_PATH):
            print("Imagine găsită:", IMAGE_PATH)
            try:
                img = Image.open(IMAGE_PATH)
            except Exception as e:
                print("Eroare la deschiderea imaginii:", e)
                # mutăm/ștergem imaginea coruptă pentru a evita bucle infinite
                try:
                    os.remove(IMAGE_PATH)
                except:
                    pass
                time.sleep(1)
                continue

            # Extract text (limba română + engleză)
            try:
                text = pytesseract.image_to_string(img, lang="ron+eng")
            except Exception as e:
                print("Eroare Tesseract:", e)
                text = ""

            # scriem textul extras
            try:
                with open(TEXT_PATH, "w", encoding="utf-8") as f:
                    f.write(text.strip())
                print("Text salvat în:", TEXT_PATH)
            except Exception as e:
                print("Eroare la scrierea textului:", e)

            # opțional: ștergem imaginea pentru a nu re-procesa
            try:
                os.remove(IMAGE_PATH)
            except Exception as e:
                print("Nu am putut șterge imaginea:", e)

        time.sleep(1)
    except KeyboardInterrupt:
        print("OCR worker oprit.")
        break
    except Exception as e:
        print("Eroare neașteptată OCR worker:", e)
        time.sleep(2)
