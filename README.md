# SmartOps Platform

**An enterprise-grade HR & Project Management Suite powered by AI-driven insights**

SmartOps is a full-stack workforce management platform that unifies employee administration, project tracking, and leave management into a single system — enhanced with a dedicated machine learning microservice for intelligent automation. Built with a modular, role-based architecture (Admin / Manager / Employee), it demonstrates enterprise software patterns end-to-end: from domain-driven backend design to a modern SPA frontend to a decoupled AI service.

## 🏗️ Architecture

SmartOps follows a **3-tier microservice architecture**:

```
┌─────────────────┐      ┌──────────────────┐      ┌────────────────────┐
│  Angular SPA     │◄────►│  Spring Boot API  │◄────►│  FastAPI AI Service │
│  (TypeScript)     │      │  (Java)           │      │  (Python)           │
└─────────────────┘      └──────────────────┘      └────────────────────┘
```

### Backend — Spring Boot

Organized by business domain rather than technical layer, following clean modular boundaries:

| Module | Responsibility |
|---|---|
| `User_Management` | Authentication, roles, and user lifecycle |
| `Project_Management` | Project creation, task assignment, tracking |
| `LeaveManagement` | Leave requests, approval workflows, balances |
| `AI_Module` | Bridge layer to the FastAPI ML service |
| `notification` | Event-driven alerts (email / in-app) |
| `bean_enums` | Shared domain enums across modules |
| `config` | Security, CORS, and application configuration |

### Frontend — Angular

Role-based module structure enabling clean separation of concerns per user type:

- **`admin/`** — System-wide administration dashboard
- **`manager/` & `manager-employees/`** — Team oversight, approvals, reporting
- **`employee/`** — Self-service portal (leave requests, tasks, profile)
- **`projects/` & `tasks/`** — Project/task boards and collaboration
- **`login/` & `unauthorized/`** — Auth flows and access control
- **`shared/`** — Reusable components, services, and guards

### AI Service — FastAPI (Python)

A standalone microservice exposing three ML-powered models, consumed by the Spring Boot backend via a dedicated internal client (`AI_Module`). Keeping AI logic decoupled allows it to be scaled, retrained, and deployed independently of the core application.

| Model | Purpose |
|---|---|
| 🚨 **Risk Alert Model** | Flags employees/projects at risk (e.g., burnout signals, delayed tasks, abnormal leave patterns) so managers can intervene proactively |
| 🧩 **Task Assignment Model** | Recommends the best-fit employee for a given task based on skills, workload, and historical performance |
| 📈 **Productivity Model** | Analyzes work patterns and outputs to score and forecast team/individual productivity trends |

## ⚙️ Tech Stack

- **Backend:** Java, Spring Boot, Spring Security, Spring Data JPA
- **Frontend:** Angular, TypeScript, RxJS
- **AI/ML:** Python, FastAPI, scikit-learn / ML models
- **Architecture:** Modular monolith (backend) + microservice (AI), role-based access control (RBAC)

## ✨ Highlights

- Clean domain-driven module separation on the backend
- Role-based frontend architecture (Admin / Manager / Employee) with route guards
- Three independent AI models (Risk Alert, Task Assignment, Productivity) integrated as a swappable service
- Real-world enterprise features: approval workflows, notifications, project/task tracking

## 🚀 Getting Started

```bash
# Backend (Spring Boot)
cd backend
mvn spring-boot:run

# Frontend (Angular)
cd frontend
npm install
ng serve

# AI Service (FastAPI)
cd ai-service
pip install -r requirements.txt
uvicorn main:app --reload
```

## 📄 License

This project is available for portfolio and demonstration purposes.
