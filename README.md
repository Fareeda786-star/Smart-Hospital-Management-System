
# 🏥 Smart Hospital Management System

<p align="center">
  <strong>A JavaFX-Based Desktop Application for Smart Hospital Administration</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Language-Java-orange?style=for-the-badge&logo=openjdk" />
  <img src="https://img.shields.io/badge/GUI-JavaFX-blue?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Storage-CSV-green?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Project-Academic-purple?style=for-the-badge" />
</p>

<p align="center">
  <a href="https://github.com/Fareeda786-star/Smart-Hospital-Management-System">
    View Repository
  </a>
</p>

---

## 📌 About The Project

The **Smart Hospital Management System** is a desktop-based application developed using Java and JavaFX to simplify and digitize essential hospital administration activities.

The application provides a centralized platform where administrators can manage patient records, doctor information, appointments, billing details and hospital reports through an interactive graphical user interface.

It combines Object-Oriented Programming, JavaFX event handling, data binding and Java File Handling to deliver an organized and efficient hospital management solution.

Unlike database-dependent systems, this application uses CSV files for persistent local data storage, eliminating the need for an external database server.

## 🎯 Project Objectives

- Digitize routine hospital administration activities.
- Maintain organized patient and doctor records.
- Simplify appointment scheduling and tracking.
- Monitor billing details and payment status.
- Provide real-time hospital statistics through a dashboard.
- Generate summarized hospital reports.
- Demonstrate practical Java and JavaFX application development.

## ✨ Key Features

| Feature | Description |
|---|---|
| 🔐 Administrator Login | Login interface with credential validation. |
| 📊 Interactive Dashboard | Live statistics, bar charts and appointment status pie charts. |
| 🧑‍⚕️ Patient Management | Add, search, edit and delete patient records. |
| 👨‍⚕️ Doctor Management | Maintain doctor profiles, specializations and departments. |
| 📅 Appointment Management | Schedule and manage patient appointments. |
| 💳 Billing Management | Track bills, amounts and payment status. |
| 🔍 Live Search | Filter records instantly across table columns. |
| 📈 Reports & Analytics | Generate hospital summary reports. |
| 💾 Persistent Storage | Automatically save records in CSV files. |
| ✅ Input Validation | Validate user inputs and prevent invalid entries. |

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| JavaFX | Graphical User Interface |
| Java Collections | Data management |
| Java File Handling | Reading and writing files |
| CSV | Local data persistence |
| java.nio.file | File operations |
| CSS / JavaFX Styling | Application interface styling |
| Visual Studio Code | Development environment |

## 🏗️ Application Modules

### 1. Administrator Login
Provides an administrator sign-in interface with credential validation and error messages.

### 2. Dashboard
Displays important hospital statistics through:
- Total patients
- Medical staff count
- Appointment count
- Paid revenue
- Bar chart of module records
- Pie chart of appointment status

Dashboard statistics are recalculated after data changes.

### 3. Patient Management
Allows administrators to register patients, search records, edit information and delete selected records.

### 4. Doctor Management
Maintains doctor information, including:
- Doctor ID
- Full name
- Specialization
- Department
- Phone number

### 5. Appointment Management
Manages appointment details such as patient, doctor, date, time and appointment status.

### 6. Billing Management
Maintains billing records, payment status and amounts in INR. Only paid bills contribute to total revenue.

### 7. Reports & Analytics
Generates a summary containing patient, doctor, appointment and billing statistics, including paid revenue.

## 📂 Project Structure

```text
Smart-Hospital-Management-System/
│
├── hospital_data/
│   ├── patients.csv
│   ├── doctors.csv
│   ├── appointments.csv
│   └── bills.csv
│
├── Main.java
│
├── Smart_Hospital_Management_System_Documentation.pdf
│
├── Smart_Hospital_Management_System_Presentation.pdf
│
├── .gitignore
│
└── README.md
```

## ⚙️ Data Storage

The application uses CSV (Comma-Separated Values) files for storing hospital records locally.

Four separate data files are maintained:

- `patients.csv`
- `doctors.csv`
- `appointments.csv`
- `bills.csv`

### Data Management Highlights

- Records are loaded when the application starts.
- New records are saved automatically.
- Editing and deleting records update the corresponding CSV file.
- UTF-8 encoding is used for file operations.
- CSV values are escaped to support special characters.

No external database installation is required.

## 🚀 Installation & Execution

### Prerequisites

Before running the application, make sure you have:

- Java Development Kit (JDK)
- JavaFX SDK
- Visual Studio Code or another Java IDE
- JavaFX libraries configured in your environment

### Steps to Run

**1. Clone the repository**

```bash
git clone https://github.com/Fareeda786-star/Smart-Hospital-Management-System.git
```

**2. Navigate to the project directory**

```bash
cd Smart-Hospital-Management-System
```

**3. Configure JavaFX**

Download and configure the JavaFX SDK and add the required JavaFX libraries to your development environment.

**4. Run the application**

Open the project in your IDE and run `Main.java` with the JavaFX configuration.

Keep the `hospital_data` directory in the project folder so the application can access its stored records.

## 🧪 Testing

The project includes functional testing covering the major application modules.

Testing areas include:

- Administrator login validation
- Patient record management
- Doctor record management
- Appointment management
- Billing and payment status
- Dashboard statistics
- CSV data persistence
- Search and filtering
- Report generation
- Input validation

**Testing Summary:** The project presentation documents 18 test cases, with all reported functional tests passing.

## 📄 Project Resources

| Resource | Description |
|---|---|
| 📘 [Project Documentation](Smart_Hospital_Management_System_Documentation.pdf) | Detailed project documentation |
| 📊 [Project Presentation](Smart_Hospital_Management_System_Presentation.pdf) | Project presentation and application walkthrough |
| 💻 [Source Code](https://github.com/Fareeda786-star/Smart-Hospital-Management-System) | Complete Java source code |

## 🌟 Learning Outcomes

Through this project, the following concepts were practically implemented:

- Object-Oriented Programming principles
- JavaFX GUI development
- Event-driven programming
- Java Collections and data binding
- File handling and CSV operations
- CRUD operations
- Input validation and exception handling
- Data visualization using charts
- Software testing and documentation

## 👩‍💻 Author

**Shaik Fareeda**

Computer Science and Engineering Student

GitHub: [@Fareeda786-star](https://github.com/Fareeda786-star)

## 🔗 Project Repository

[Smart Hospital Management System](https://github.com/Fareeda786-star/Smart-Hospital-Management-System)

---

<p align="center">
  <strong>Smart Hospital Management System</strong>
  <br/>
  <em>Making Hospital Administration Simpler Through Technology.</em>
</p>
