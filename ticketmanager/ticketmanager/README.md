# 🎫 TicketManager

**TicketManager** is a robust, full-stack web application designed to streamline corporate support processes. It provides a centralized platform for tracking incidents, managing tasks, and ensuring service quality through Service Level Agreement (SLA) monitoring.

Built with performance and scalability in mind, the application leverages **Java 21** and the **Spring Boot** ecosystem, featuring a responsive UI rendered with **Thymeleaf** and **Bootstrap 5**.

---

## 🚀 Key Features

### 📋 Comprehensive Ticket Management

* **Full Lifecycle:** Create, update, resolve, and close tickets with a defined status workflow (`OPEN` → `IN_PROGRESS` → `RESOLVED` → `CLOSED`).
* **Prioritization:** Categorize issues by priority (Low, Medium, High, Urgent).
* **Attachments:** Upload and manage relevant files/documents for each ticket.

### ⏱️ SLA Monitoring (Service Level Agreement)

* **Visual Countdowns:** Real-time visual indicators for deadlines.
* **Status Badges:** Automatic tagging of tickets as `SLA MET` or `SLA BREACHED` based on time elapsed.

### 🔍 Advanced Productivity Tools

* **Smart Filtering:** Filter by status, priority, assignee, or keyword.
* **Saved Views:** Save complex filter configurations (e.g., "My High Priority Tickets") for one-click access later.
* **Global Search:** Deep search capabilities that index both ticket titles and comment threads.

### 🛡️ Security & Roles

* **Role-Based Access Control (RBAC):**
  * **ADMIN:** Full control, dashboard access, user management, and data export.
  * **AGENT:** Can manage tickets and change statuses.
  * **END_USER:** Can create tickets and track their own requests.
* **Secure Authentication:** Powered by Spring Security with password reset functionality via secure tokens.

### 📊 Analytics & Auditing

* **Audit Logs:** Automatic, immutable recording of every critical action (status changes, edits, assignments) for full traceability.
* **Admin Dashboard:** Visual statistics on ticket distribution, team performance, and SLA compliance.
* **Data Export:** One-click CSV export for external reporting.

### 🎨 User Experience

* **Responsive Design:** Fully functional on desktop and mobile devices.
* **Dark/Light Mode:** Integrated theme switcher for user preference.
* **Collaboration:** Comment sections for every ticket to facilitate communication between agents and users.

---

## 🛠️ Tech Stack

**Backend**

* **Language:** Java 21
* **Framework:** Spring Boot 3.x
* **Security:** Spring Security
* **Data:** Spring Data JPA, Hibernate
* **Database:** PostgreSQL
* **Migration:** Flyway

**Frontend**

* **Template Engine:** Thymeleaf
* **Styling:** Bootstrap 5, custom CSS
* **Icons:** Bootstrap Icons / Font Awesome

---

## 📸 Screenshots

*(Add your screenshots here. You can use the images from your presentation, crop them, and upload them to a folder named `screenshots` in your repo.)*

| Dashboard Overview | Ticket Details & Comments |
|:---:|:---:|
| ![Dashboard](path/to/dashboard.png) | ![Ticket Details](path/to/details.png) |

| SLA Monitoring | Dark Mode |
|:---:|:---:|
| ![SLA](path/to/sla.png) | ![Dark Mode](path/to/darkmode.png) |

---

## ⚙️ Installation & Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/TicketManager.git
   cd TicketManager
   ```
2. **Configure the database**
   * Ensure **PostgreSQL** is installed and running.
   * Create a database named `ticketmanager_db` (or reuse your own name).
   * Update `src/main/resources/application.yml` with your credentials:
     ```yaml
     spring:
       datasource:
         url: jdbc:postgresql://localhost:5432/ticketmanager_db
         username: your_username
         password: your_password
     ```
3. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```
4. **Access the app**
   * Navigate to `http://localhost:8080`
   * Default demo credentials (check `DataInitializer.java` / your seed data):
     * User: `admin@tm.local`
     * Pass: `password`

---

## 🤝 Contributing

Contributions, issues, and feature requests are welcome!

---

## 📄 License

[MIT](https://choosealicense.com/licenses/mit/)


