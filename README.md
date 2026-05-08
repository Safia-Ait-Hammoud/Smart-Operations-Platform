# Smart Enterprise Process Optimization Platform

A comprehensive, intelligent enterprise platform for managing projects, tasks, leave management, and HR operations with integrated AI-powered recommendations and analytics.

## 📋 Overview

The Smart Enterprise Process Optimization Platform is a full-stack application designed to streamline organizational operations by combining robust project and task management with advanced AI-driven insights. The platform helps enterprises optimize resource allocation, predict productivity trends, manage employee leave efficiently, and identify potential project risks.

### Key Features

- **Project Management**: Create and manage projects with detailed tracking, milestones, and team collaboration
- **Task Management**: Organize tasks by project, track status, set priorities, and manage assignments
- **Leave Management**: Handle employee leave requests, track leave balances, and manage approval workflows
- **User & Department Management**: Manage employee profiles, departments, skills, and organizational structure
- **AI-Powered Analytics**:
  - **Productivity Scoring**: ML-based productivity metrics for teams and individuals
  - **Risk Alerts**: Predict project risks and identify potential blockers
  - **Smart Recommendations**: AI-driven resource allocation and task assignment recommendations
- **Notifications**: Real-time alerts for important events and status changes
- **Swagger API Documentation**: Interactive API explorer with endpoints documentation

## 🏗️ Architecture

### Technology Stack

**Backend:**
- Java 17
- Spring Boot 4.0.3
- Spring Data JPA
- H2 Database (development) / MySQL (production)
- SpringDoc OpenAPI (Swagger)

**AI Service:**
- Python 3.x
- FastAPI
- Scikit-learn
- XGBoost
- Sentence-Transformers (BERT)
- Pandas & NumPy

### Project Structure

```
Smart-Operations-Platform/
├── src/main/java/
│   └── com/example/smart_ops_platform/
│       ├── User_Management/        # User, Employee, Department management
│       ├── Project_Management/     # Projects, Tasks, Skills
│       ├── LeaveManagement/        # Leave requests and balances
│       ├── AI_Module/              # AI recommendations, productivity, risk alerts
│       ├── notification/           # Notification system
│       └── bean_enums/             # Application enumerations
├── Ai-Service/                     # Python AI service
│   ├── app/
│   │   ├── models/                 # ML model definitions
│   │   ├── routes/                 # API endpoints
│   │   ├── services/               # Business logic
│   │   └── utils/                  # Utilities and helpers
│   ├── saved_models/               # Trained models
│   ├── training/                   # Model training scripts
│   └── notebooks/                  # Jupyter notebooks for exploration
├── pom.xml                         # Maven configuration
├── Ai-Service/requirements.txt     # Python dependencies
└── README.md                       # This file
```

## 🚀 Getting Started

### Prerequisites

- **Java**: JDK 17 or higher
- **Maven**: 3.6+
- **Python**: 3.8+
- **MySQL**: 8.0+ (for production) or use H2 for development

### Installation

#### 1. Clone the Repository

```bash
git clone https://github.com/Safia-Ait-Hammoud/Smart-Operations-Platform.git
cd Smart-Operations-Platform
```

#### 2. Setup Backend (Spring Boot)

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The backend will be available at `http://localhost:8081`

#### 3. Setup AI Service (Python)

```bash
# Navigate to AI service directory
cd Ai-Service

# Create virtual environment (optional but recommended)
python -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate

# Install dependencies
pip install -r requirements.txt

# Run the AI service
python -m uvicorn app.main:app --reload --port 8000
```

The AI service will be available at `http://localhost:8000`

### Access the Application

- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **API Docs**: http://localhost:8081/v3/api-docs
- **H2 Console**: http://localhost:8081/h2-console (default database for development)
- **AI Service Docs**: http://localhost:8000/docs

## 📚 API Overview

### Core Modules

#### User Management
- `GET/POST /api/users` - Manage users
- `GET/POST /api/employees` - Manage employees
- `GET/POST /api/departments` - Manage departments

#### Project Management
- `GET/POST /api/projects` - Manage projects
- `GET/POST /api/tasks` - Manage tasks
- `GET/POST /api/skills` - Manage skills

#### Leave Management
- `GET/POST /api/leave-requests` - Handle leave requests
- `GET/POST /api/leave-balance` - Manage leave balances

#### AI Module
- `POST /api/productivity-scores` - Get productivity metrics
- `POST /api/recommendations` - Get AI recommendations
- `POST /api/risk-alerts` - Get risk predictions
- `GET /api/notifications` - Get notifications

For detailed API documentation, visit the Swagger UI at `/swagger-ui.html`

## 🤖 AI Service Endpoints

The AI Service provides machine learning capabilities:

- **POST /api/productivity** - Calculate team/individual productivity scores
- **POST /api/recommendations** - Get skill-based resource recommendations
- **POST /api/risk-alerts** - Predict project risks and issues

See `Ai-Service/app/routes/` for detailed endpoint implementations.

## 🗄️ Database Schema

The application uses JPA entities for database management:

**Key Entities:**
- `User` - System users with authentication
- `Employee` - Employee profiles with experience levels
- `Department` - Organizational departments
- `Project` - Projects with status tracking
- `Task` - Tasks with priorities and statuses
- `Skill` - Employee skills
- `LeaveRequest` - Leave requests with status workflow
- `LeaveBalance` - Annual leave tracking
- `ProductivityScore` - Productivity metrics
- `RiskAlert` - Project risk predictions
- `AIRecommendation` - AI-generated recommendations
- `Notification` - System notifications

## 🔧 Configuration

### Application Properties

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/smart_ops
spring.datasource.username=root
spring.datasource.password=your_password

# Server Configuration
server.port=8081

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
```

### AI Service Configuration

Environment variables for the AI Service:
```bash
PYTHONPATH=.
UVICORN_HOST=0.0.0.0
UVICORN_PORT=8000
```

## 📊 Model Training

To retrain AI models with new data:

```bash
cd Ai-Service/training

# Generate synthetic data
python generate_synthetic_data.py

# Train productivity model
python train_productivity.py

# Train recommendation model
python train_recommendation.py

# Train risk alert model
python train_risk_alert.py
```

Trained models are saved in `Ai-Service/saved_models/`

## 🧪 Testing

### Backend Tests
```bash
mvn test
```

### AI Service Tests
```bash
cd Ai-Service
pytest tests/
```

## 📝 Development

### Code Style

- Follow Java conventions for backend code
- Use PEP 8 for Python code
- Add meaningful commit messages
- Write unit tests for new features

### Running Locally

1. Start Spring Boot: `mvn spring-boot:run`
2. Start AI Service: `python -m uvicorn app.main:app --reload`
3. Make API calls to http://localhost:8081 (backend) or http://localhost:8000 (AI service)

## 🤝 Contributing

We welcome contributions! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines on how to get involved.

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📧 Support

For questions, issues, or suggestions:
- Open an issue on GitHub
- Contact the development team

## 🙏 Acknowledgments

Built with modern enterprise technologies and AI best practices to help organizations optimize their operations efficiently.
