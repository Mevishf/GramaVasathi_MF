Grama-Vasathi – Rural Home-stay 

Project Overview

Grama-Vasathi is an Android application developed to promote rural tourism and agri-tourism by connecting village homestay hosts with city guests. The application acts as a Hospitality School for rural hosts and a Verified Catalog for guests seeking authentic village and farm-stay experiences.

The app provides features such as host readiness evaluation, AI-powered hospitality suggestions, homestay listing management, guest browsing and filtering, booking management, and conversational AI assistance using Google Gemini AI.

Features
Host Features
Host Readiness Checklist
Dynamic Readiness Score Calculation
Gemini AI Hospitality Tips
Add Homestay Details
Manage Homestay Information
Guest Features
Browse Homestays
Filter by Activities and Amenities
View Homestay Details
Booking and Reservation System
AI Assistant Chat Support
AI Features
Google Gemini AI Integration
Hospitality Improvement Suggestions
Conversational AI Assistant
Tech Stack
Frontend
Java
XML Layouts
Material Design Components
RecyclerView
Backend
Firebase Firestore
Firebase Authentication
Firebase Storage
AI Integration
Google Gemini API
Development Tools
Android Studio
Gradle
Project Structure
com.mevish.gramavasathi
│
├── MainActivity.java
├── SplashActivity.java
├── HomeActivity.java
├── HostChecklistActivity.java
├── addhomestayActivity.java
├── GuestBrowseActivity.java
├── BookingActivity.java
├── AiAssistantActivity.java
│
├── adapters
│   ├── HomestayAdapter.java
│   └── ChatAdapter.java
│
├── models
│   ├── Homestay.java
│   └── ChatMessage.java
Firebase Collections
homestays

Stores all homestay details:

Name
Location
Price
Amenities
Activities
bookings

Stores booking information:

User ID
Homestay ID
Booking Dates
Guest Details
Installation Steps
Clone the repository
Open the project in Android Studio
Connect Firebase to the project
Add google-services.json
Sync Gradle files
Run the application on an Android device or emulator
Minimum Requirements
Android API 24+
Internet Connection
Firebase Project Setup
Future Enhancements
Payment Gateway Integration
Multi-language Support
Maps and Navigation
Ratings and Reviews
Voice-based AI Assistance
Developed By

Mevish Fatima
Sri Venkateshwara College of Engineering, Bengaluru

Internship Program

MindMatrix VTU Internship Program

Project Title

Android App Development using GenAI — Grama-Vasathi (Hospitality)
