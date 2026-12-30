import google.generativeai as genai
from dotenv import load_dotenv
import os

load_dotenv()  # Charge le fichier .env

genai.configure(api_key=os.getenv('GOOGLE_API_KEY'))

model = genai.GenerativeModel('gemini-1.5-flash')
response = model.generate_content('Explique l intelligence artificielle en 2 phrases.')
print(response.text)