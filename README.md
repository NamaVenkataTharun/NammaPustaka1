# Namma-Pustaka

Namma-Pustaka is a native Android prototype for a smart school library assistant. It is designed for rural school libraries where books are often tracked manually.

## Included Features

- Student Login and Teacher Login screens
- Login and registration for Student and Teacher users
- Users create their own username and password before login
- Step-by-step navigation buttons for catalog, QR borrow, reviews, AI features, notifications, and leaderboard
- Book catalog with search by book name, author, category, and language
- Book categories for Story, Science, History, Biography, Kannada, and English
- Teacher book management: add, edit, and delete books
- Smart catalog cards with cover-style tiles, summaries, ratings, and availability
- Kannada and English summary support
- QR borrow workflow using book IDs as QR values
- Issue book, return book, and borrow history
- Review and rating system with star ratings and one-sentence feedback
- AI Kannada summary, recommendations, chatbot, and voice search screens
- Due date reminder, overdue alert, and new book notification screens
- Top readers, monthly ranking, and reading statistics

## Open In Android Studio

1. Open this folder in Android Studio.
2. Let Gradle sync the project.
3. Run the `app` configuration on an emulator or Android phone.

## Production Integration Points

- Connect the QR screen to Google ML Kit Barcode Scanner.
- Replace the local AI helper responses with Gemini or OpenAI API calls.

## Package

Application ID: `com.nammapustaka`
