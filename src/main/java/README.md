# Appointment Booking System

## 📌 Description
Console-based appointment booking system using Java OOP, JDBC, File I/O, and Multithreading.

## 🚀 Features
- View services
- Book appointment
- Prevent time conflict
- Update appointment status (Admin)
- Backup data to file (Serialization)
- Multi-thread booking simulation
- Synchronization to prevent race condition

## 🛠 Technologies
- Java
- JDBC (SQL Server)
- Multithreading
- File I/O (Serialization)

## ▶️ How to run

1. Setup SQL Server database
2. Update DBConnection config
3. Run Main.java

## 🗄 Database Structure

### Table: services
- id (int)
- name (varchar)
- description (varchar)
- duration (int)
- price (double)

### Table: appointments
- id (int)
- customer_name (varchar)
- email (varchar)
- appointment_time (datetime)
- status (varchar)
- service_id (int)

## ⚠️ Note
- Only PENDING appointments can be updated
- System prevents overlapping bookings
- Multi-thread test demonstrates race condition handling

## 📸 Screenshot
(Add your screenshots here if needed)