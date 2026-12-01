# 🔍 TraceIT — Lost & Found Management System

A desktop application that helps a campus community report **lost** and **found** items and automatically **matches** them. Built with **Java 17 + JavaFX** and **MySQL**, following a layered architecture (UI → Service → DAO → Model).

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-17-007396)
![MySQL](https://img.shields.io/badge/MySQL-JDBC-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven&logoColor=white)

## ✨ Features
- **Authentication** — register, log in, and reset a forgotten password via a token
- **Report lost items** and **report found items** with category, description, location and date (with validation)
- **Automatic matching** — every new report is compared against existing ones to suggest matches
- **Search** across reported items
- **Matches screen** to review suggested lost ↔ found pairs
- **Admin panel** for managing the system
- Item categories: Electronics, Clothing, Bags & Wallets, Books & Stationery, Keys, ID / Cards, Jewellery, Sports Equipment, Other

## 🏗️ Architecture
```
src/main/java/SparkAI/
├── ui/        JavaFX screens (Login, Register, Dashboard, Report*, Search, Matches, Admin…)
├── service/   AuthService, ItemService (business logic + auto-matching)
├── dao/       JDBC data access (User, LostItem, FoundItem, ItemMatch, PasswordResetToken)
├── model/     Domain classes
├── util/      Password hashing, session, token, validation helpers
└── config/    Database configuration
```

## 🛠️ Getting Started

**Requirements:** JDK 17+, Maven (or the included `mvnw`), MySQL 8+

1. Create a MySQL database named `SparkAI`.
2. Set your credentials in `src/main/java/SparkAI/config/DatabaseConfig.java`
   (URL, username, password).
3. Run the app:

```bash
./mvnw clean javafx:run
```

## 🧰 Tech stack
Java · JavaFX · FXML/CSS · MySQL · JDBC · Maven · ControlsFX

## 👤 Author
**Shahzaib Khan** — Computer Science student · [GitHub](https://github.com/M-shahzaib-khan)
