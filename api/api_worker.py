#!/usr/bin/env python3
import os
import time
import requests
import json

# Ia cheia din environment (nu pune cheia în cod!)
API_KEY = os.getenv("OPENROUTER_API_KEY")
if not API_KEY:
    print("ERROR: OPENROUTER_API_KEY environment variable not set.")
    exit(1)

TEXT_PATH = "/data/text.txt"
OUTPUT_PATH = "/data/raspuns.txt"

MODEL_NAME = "z-ai/glm-4.5-air:free"

SYSTEM_PROMPT = """
Răspunde strict cu varianta corectă. 
Nu explica, nu analiza, nu folosi introduceri.
Nu adăuga text suplimentar. 
Scrie doar răspunsul final, linear.
Dacă sunt variante multiple, scrie doar una – cea corectă.
Fără bullet points.
"""

print("API worker pornit. Aștept text la:", TEXT_PATH)

while True:
    try:
        if os.path.exists(TEXT_PATH):
            print("Text găsit:", TEXT_PATH)

            try:
                with open(TEXT_PATH, "r", encoding="utf-8") as f:
                    text = f.read().strip()
            except Exception as e:
                print("Eroare la citirea fișierului text:", e)
                os.remove(TEXT_PATH)
                time.sleep(1)
                continue

            if not text:
                print("Fisier text gol.")
                os.remove(TEXT_PATH)
                time.sleep(1)
                continue

            payload = {
                "model": MODEL_NAME,
                "messages": [
                    {"role": "system", "content": SYSTEM_PROMPT},
                    {
                        "role": "user",
                        "content": f"Text:\n{text}\n\nRăspuns final corect:"
                    },
                ],
                "max_tokens": 200,
                "temperature": 0,
            }

            headers = {
                "Authorization": f"Bearer {API_KEY}",
                "Content-Type": "application/json",
            }

            try:
                print("Trimit text la OpenRouter...")
                resp = requests.post(
                    "https://openrouter.ai/api/v1/chat/completions",
                    headers=headers,
                    data=json.dumps(payload),
                    timeout=40
                )
            except Exception as e:
                print("Eroare HTTP:", e)
                time.sleep(3)
                continue

            if resp.status_code == 200:
                data = resp.json()

                answer = (
                    data.get("choices", [{}])[0]
                    .get("message", {})
                    .get("content", "")
                    .strip()
                )

                if not answer:
                    answer = "Eroare răspuns."

                print("Scriu răspunsul...")
            else:
                answer = f"API ERROR {resp.status_code}: {resp.text}"
                print(answer)

            try:
                with open(OUTPUT_PATH, "w", encoding="utf-8") as f:
                    f.write(answer)
            except:
                print("Eroare la scriere")

            try:
                os.remove(TEXT_PATH)
            except:
                pass

            print("Done, next...\n")

    except KeyboardInterrupt:
        break
    except Exception as e:
        print("Eroare generală:", e)
        time.sleep(2)

    time.sleep(1)
