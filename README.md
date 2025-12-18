📄 DocuMind – Smart Scan Chatbot (Android)

DocuMind is an intelligent Android application that transforms physical and digital documents into interactive, AI-powered conversations. It allows users to scan documents or images, extract text, and chat with the content using an AI chatbot that responds strictly based on the provided document. The app also supports PDF processing, document summarization, and profile-based document management.

🚀 Key Features
🖨️ Document & Image Scanning

Scan physical documents using the device camera

Scan images containing text

Powered by Google ML Kit Document Scanner

High-quality scanning with edge detection and image optimization

🔤 Text Extraction (OCR)

Extract text from scanned documents and images

Accurate on-device text recognition using Google ML Kit Text Recognition

Supports step-by-step extraction for better control and accuracy

🤖 AI-Powered Document Chat

Chat with documents using an AI chatbot

The chatbot responds only within the context of the uploaded or scanned document

Perform actions like:

Summarization

Question answering

Explanation and rewriting

Key points extraction

Powered by Google Gemini Text Generation Model

📑 PDF Handling & Preview

Upload PDF files directly into the app

Automatically:

Extract all pages from the PDF

Preview each page on screen

Extract text page by page

Chat individually with extracted content from each page

👤 Profile-Based Document Management

Create and manage user profiles

Profile data stored locally using Room Database

Each profile has:

Associated documents

Extracted text history

Profile images are saved locally and cached efficiently

💾 Local Storage & Caching

Offline-first approach with Room Database

Efficient data caching for:

Profile data

Documents

Extracted text

Improves performance and reduces repeated processing

🔐 Authentication & Backup

Secure user authentication using Firebase Authentication

Google Sign-In support

Firebase used for:

User authentication

Cloud data backup (for recovery and multi-device support)

🏗️ Architecture

Clean Architecture

Separation of concerns

Scalable and maintainable codebase

Layers:

Presentation

Domain

Data

🛠️ Tech Stack & Tools

Language: Kotlin

UI: Jetpack Compose

Architecture: Clean Architecture

Local Database: Room

Authentication & Backup: Firebase

OCR & Scanning: Google ML Kit

Text Recognition

Document Scanner

AI Model: Google Gemini (Text Generation)

Authentication: Google Sign-In

State Management: Jetpack Compose State

Image Handling: Local storage + caching

🎯 Use Cases

Students summarizing notes and PDFs

Professionals analyzing documents quickly

Researchers extracting insights from scanned papers

Anyone who wants to talk to their documents intelligently
