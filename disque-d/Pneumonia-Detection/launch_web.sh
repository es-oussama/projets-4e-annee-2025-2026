#!/bin/bash
echo "Installing required packages..."
pip install -r requirements.txt

echo ""
echo "Launching Pneumonia Detection Dashboard..."
echo ""
echo "The web interface will open at http://localhost:8501"
echo "Press Ctrl+C to stop the server"
echo ""

streamlit run web_app.py
