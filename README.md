# Media Notes App 📸📝

An Android application developed for **Assignment 2** that allows users to create rich media notes containing text and images. The app features robust hardware integration, utilizing the Camera, Photo Gallery, Accelerometer (Motion Sensor), and Background WorkManager APIs.

**Developer:** Jai Chandru Bhatia  
**Institute:** Vivekanand Education Society Institute of Technology (VESIT)  
**Roll Number:** 5  

---

## 🚀 Key Features

* **Rich Media Integration:** Users can capture a new photo via the Camera or select an existing image from the Gallery. Images are safely copied to internal storage to prevent path-breaking.
* **Smart UI:** Features a DatePicker calendar dialog and a dynamic Priority dropdown spinner (Low, Medium, High).
* **Sensor-Driven Actions:** Integrates the device Accelerometer. Physically shaking the phone triggers an "Etch-a-Sketch" clear function, accompanied by a "Device motion detected" alert.
* **Persistent Storage:** Data is saved using SQLite, displaying notes via a modern `RecyclerView` with dynamic color-coded priority tags.
* **Background Reminders:** Uses AndroidX `WorkManager` to push system notifications even when the app is minimized.

---

## 🧮 Assignment Personalization Rules Applied

This application was dynamically built based on the mathematical constraints for **Roll Number 5**:

* **Database Name:** `NotesDB_5`
* **Table Name:** `notes_5`
* **Extra Database Field:** Calculated via `Roll No % 4` (5 % 4 = 1). Result: **`priority`**.
* **Notification Message:** Calculated via `Roll No % 3` (5 % 3 = 2). Result: **"Check your notes and stay prepared"**.

---

## 🛠️ Tech Stack

* **Language:** Java
* **UI Layout:** XML (CardView, RecyclerView, Spinner, DatePickerDialog)
* **Database:** SQLite (`SQLiteOpenHelper`)
* **Background Processing:** AndroidX WorkManager
* **Hardware APIs:** * Camera (`android.hardware.camera`)
  * MediaStore (Photo Gallery)
  * SensorManager (Accelerometer)

---

## 📸 Project Screenshots

*(Replace these placeholders with your actual Google Doc images)*
1. `[Clean UI Dashboard]`
2. `[Camera/Media Permission Request]`
3. `[Filled Data Form & Image Preview]`
4. `[Save Success Toast Confirmation]`
5. `[Accelerometer Shake / Form Clear]`
6. `[View Saved Notes RecyclerView]`
7. `[Background System Notification]`
