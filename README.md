📄 DocuMind – Smart Scan Chatbot (Android)

DocuMind is an Android application that turns physical and digital documents into interactive, AI-powered conversations. Users can scan documents or images, extract text, and chat with the content using an AI chatbot that responds only within the document’s context.

🚀 Features

🖨️ Document & Image Scanning

  Scan physical documents and images using the device camera
  
  Powered by Google ML Kit Document Scanner

🔤 Text Extraction (OCR)
  
  Extract accurate text from scanned images
  
  Uses Google ML Kit Text Recognition

🤖 AI Document Chat
  
   Chat with extracted text using an AI chatbot

Supports:
  
   Summarization
   
   Question answering
   
   Explanation & rewriting
   
   AI responses are strictly limited to the document content
   
   Powered by Google Gemini

📑 PDF Support
  
   Upload PDF files
    
   Automatically extract and preview all pages
   
   Extract text page-by-page
   
   Chat individually with each extracted page

👤 Profile & Document Management
   
   Create user profiles stored locally using Room Database
   
   Documents are linked to their respective profiles
   
   Profile images are saved and cached locally

💾 Local Storage & Caching
   
   Offline-first approach
   
   Cached document data and images for better performance

🔐 Authentication & Backup
   
   User authentication using Firebase Authentication
   
   Google Sign-In support
  
  Firebase used for secure data backup

🏗 Architecture
   
   Clean Architecture for scalability and maintainability
   
   Clear separation of presentation, domain, and data layers

🛠 Tech Stack
   
   Kotlin
   
   Jetpack Compose
   
   Room Database
   
   Firebase Authentication & Backup
   
   Google ML Kit (Document Scanner & Text Recognition)
   
   Google Gemini (Text Generation Model)

🎯 Use Cases
   
   Students summarizing notes and PDFs
   
   Professionals analyzing documents
   
   Researchers interacting with scanned papers using AI
