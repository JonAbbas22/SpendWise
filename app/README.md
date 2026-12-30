# SpendWise – Android Expense Tracker

\<p align="center">   \<h2>SpendWise\</h2>   \<p>Manage Money, Live Better.\</p>   \<p>A personal expense tracking application developed using Android Studio.\</p> \</p>

## About the Project

SpendWise is an Android Expense Tracker application designed to help users manage their daily expenses, organize transactions, and monitor their spending.

The application is developed as part of the Android Application Development course.

## Technologies Used

- Java
- XML
- Android Studio
- SQLite Database
- RecyclerView
- Material Design Components
- Android Intents

## Main Features

- Dashboard displaying expense information.
- Add and manage expenses.
- Expense history using RecyclerView.
- Custom RecyclerView Adapter.
- SQLite database integration.
- Options Menu for application actions.
- Context Menu for individual expense actions.
- Popup Menu for additional transaction options.
- Tab Navigation for expense categories.
- Navigation Drawer for application modules.
- Edit and delete expense records.
- Expense calculations in Pakistani Rupees (PKR).

## Assignment Requirements

This project demonstrates:

1. Adapters and data display.
2. Internal data source integration.
3. Options Menu.
4. Context Menu.
5. Popup Menu.
6. Tab Navigation.
7. Navigation Drawer.
8. Event and click handling.

## Project Structure

```text
SpendWise/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/example/expensetracker/
│           │       ├── MainActivity.java
│           │       ├── DatabaseHelper.java
│           │       ├── Expense.java
│           │       ├── ExpenseAdapter.java
│           │       └── Activities and Fragments
│           │
│           ├── res/
│           │   ├── layout/
│           │   ├── drawable/
│           │   ├── menu/
│           │   └── values/
│           │
│           └── AndroidManifest.xml
│
├── README.md
└── build.gradle
```

## Database

SpendWise uses SQLite to store and retrieve expense information.

Expense records include:

- Expense ID
- Expense Title
- Amount
- Category
- Date
- Payment Method

## Application Modules

- Dashboard
- Add Expense
- Expense History
- Budget Management
- Reports
- Profile and Settings

## How to Run

1. Clone this repository.
2. Open Android Studio.
3. Select Open Project.
4. Choose the SpendWise project folder.
5. Wait for Gradle synchronization.
6. Select an Android emulator or physical device.
7. Click Run.

## Developer

**Project:** SpendWise Expense Tracker

**Developer:** Jon Abbas

**Registration Number:** 24-Arid-926

**Program:** BS Computer Science (BSCS)

**Section:** BSCS 5A Evening

**University:** PMAS Arid Agriculture University Rawalpindi

## Purpose

Developed for academic learning and practical implementation of Android application development concepts using Java and XML.

## License

This project is developed for educational purposes.
