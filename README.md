# Purdue Dining Hall Dietary Tracker

A Java application that retrieves Purdue dining court menus and filters food options based on users' nutritional preferences.

## The Problem

Managing daily nutritional goals, such as calorie intake and protein targets, can be challenging and time-consuming for students who rely on campus dining halls. Students often have to manually search through menus and nutritional information to find foods that fit their goals.

This application simplifies that process by retrieving current dining hall menus and filtering food items according to user-defined nutritional requirements.

## How It Works

1. Choose from Earhart, Ford, Hillenbrand, Wiley, or Windsor.
2. The application uses Purdue's dining API to fetch the selected dining hall's menu for the current date.
3. The application retrieves nutritional data for menu items that have nutrition information available.
4. Users specify a maximum calorie amount and minimum protein requirement.
5. The application displays foods that satisfy both requirements, including their calorie and protein values.

## Tech Stack

- **Language:** Java 21
- **HTTP Requests:** Java HttpClient
- **JSON Parsing:** Google Gson
- **Build and Dependency Management:** Apache Maven
- **External API:** Purdue Dining Menus API


### How the Code Works

- **Main.java:** Handles user interaction, dining hall selection, nutritional requirements, and displaying filtered results.
- **MenuFetcher.java:** Makes HTTP requests to Purdue's API to retrieve menu and nutritional data.
- **MenuParser.java:** Uses Gson to parse JSON responses and extract menu items and nutritional information.
- **FoodItem.java:** Represents individual food items and stores their names, calories, and protein values.


## Setup and Installation

### Requirements

- Java Development Kit (JDK) 21 or newer
- Apache Maven

### Running the Application

1. Clone the repository:

git clone https://github.com/ayushrao2612/cs193-final-project-dining-hall-item-calculator.git


2. Navigate into the project directory:


cd cs193-final-project-dining-hall-item-calculator


3. Compile the project:


mvn clean compile


4. Run the application:


mvn exec:java


Maven automatically downloads the required Gson dependency.


## Video Submission

https://www.youtube.com/watch?v=HdSO4cvzjPc

## Author

**Ayush Rao**

[GitHub Profile](https://github.com/ayushrao2612)