from dotenv import load_dotenv
import os
load_dotenv() # Charge le fichier .env
api_key = os.getenv('GOOGLE_API_KEY')
