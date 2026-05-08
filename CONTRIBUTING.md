# Contributing to Smart Enterprise Process Optimization Platform

Thank you for your interest in contributing to the Smart Enterprise Process Optimization Platform! This document provides guidelines and instructions for contributing code, documentation, and improvements.

## 📋 Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Process](#development-process)
- [Coding Standards](#coding-standards)
- [Commit Guidelines](#commit-guidelines)
- [Pull Request Process](#pull-request-process)
- [Testing](#testing)
- [Documentation](#documentation)
- [Reporting Issues](#reporting-issues)

## 📖 Code of Conduct

### Our Commitment

We are committed to providing a welcoming and inclusive environment for all contributors. We expect all participants to:

- Treat each other with respect and professionalism
- Be inclusive and welcoming to people of all backgrounds
- Report concerns privately and constructively
- Focus on code quality and collaborative problem-solving

### Unacceptable Behavior

The following behaviors are unacceptable:
- Harassment or discrimination of any kind
- Offensive comments or language
- Personal attacks
- Unwelcome sexual attention
- Intimidation or threats

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Python 3.8+
- Git
- A GitHub account

### Fork and Clone

1. **Fork the repository** on GitHub
2. **Clone your fork** locally:
   ```bash
   git clone https://github.com/YOUR-USERNAME/Smart-Operations-Platform.git
   cd Smart-Operations-Platform
   ```
3. **Add upstream remote** to sync with main repository:
   ```bash
   git remote add upstream https://github.com/Safia-Ait-Hammoud/Smart-Operations-Platform.git
   ```

### Create a Development Branch

```bash
# Update your fork first
git fetch upstream
git checkout main
git merge upstream/main

# Create a new branch for your feature/fix
git checkout -b feature/your-feature-name
# or
git checkout -b fix/your-bug-fix
```

**Branch naming conventions:**
- `feature/description` - for new features
- `fix/description` - for bug fixes
- `docs/description` - for documentation
- `refactor/description` - for code refactoring
- `test/description` - for test additions

## 💻 Development Process

### Setting Up Your Environment

1. **Install dependencies:**
   ```bash
   # Backend
   mvn clean install

   # AI Service
   cd Ai-Service
   python -m venv venv
   source venv/bin/activate  # On Windows: venv\Scripts\activate
   pip install -r requirements.txt
   ```

2. **Configure local database:**
   - Edit `src/main/resources/application.properties`
   - Use H2 for development or configure MySQL

3. **Run the applications:**
   ```bash
   # Terminal 1 - Backend
   mvn spring-boot:run

   # Terminal 2 - AI Service
   cd Ai-Service
   python -m uvicorn app.main:app --reload
   ```

### File Structure Guidelines

When adding new features:

**For Java backend:**
```
src/main/java/com/example/smart_ops_platform/ModuleName/
├── bean/           # Entity classes
├── controller/     # REST controllers
│   ├── dto/       # Data transfer objects
│   ├── converter/  # Entity-DTO converters
│   └── facade/     # Controller facade
├── service/        # Business logic
│   ├── facade/     # Service interfaces
│   └── impl/       # Service implementations
└── repository/     # Data access layer
```

**For Python AI service:**
```
Ai-Service/app/
├── models/         # ML model definitions
├── routes/         # API endpoints
├── services/       # Business logic
├── schemas/        # Pydantic schemas
└── utils/          # Helper utilities
```

## 🎯 Coding Standards

### Java Code Style

- **Naming conventions:**
  - Classes: PascalCase (e.g., `ProjectController`)
  - Methods/variables: camelCase (e.g., `getUserById`)
  - Constants: UPPER_SNAKE_CASE (e.g., `MAX_RETRIES`)

- **Formatting:**
  - Use 4 spaces for indentation
  - Max line length: 120 characters
  - Add meaningful Javadoc comments for public methods

- **Example:**
  ```java
  /**
   * Retrieves a project by its ID
   * @param projectId the project identifier
   * @return the project if found, null otherwise
   * @throws ProjectNotFoundException if project doesn't exist
   */
  public ProjectDto getProjectById(Long projectId) {
      // Implementation
  }
  ```

### Python Code Style

- **Follow PEP 8:**
  - Use 4 spaces for indentation
  - Max line length: 100 characters
  - Name functions/variables in snake_case

- **Type hints:**
  ```python
  from typing import List, Optional
  
  def calculate_productivity(
      employee_id: int,
      start_date: str,
      end_date: str
  ) -> Optional[ProductivityScore]:
      """Calculate productivity score for an employee."""
  ```

- **Docstrings:**
  ```python
  def train_model(data: pd.DataFrame) -> Model:
      """
      Train the productivity model.
      
      Args:
          data: Training dataset with features
          
      Returns:
          Trained model instance
      """
  ```

### General Guidelines

- **Keep it simple:** Write clean, readable code
- **DRY principle:** Don't repeat yourself - extract reusable components
- **SOLID principles:** Follow single responsibility and dependency injection
- **Error handling:** Include proper exception handling and meaningful error messages
- **Comments:** Comment "why", not "what" - code should be self-documenting

## 📝 Commit Guidelines

### Commit Message Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types

- `feat:` A new feature
- `fix:` A bug fix
- `docs:` Documentation only changes
- `style:` Changes that don't affect code logic (formatting, whitespace)
- `refactor:` Code change that neither fixes a bug nor adds a feature
- `perf:` Code change that improves performance
- `test:` Adding or updating tests
- `chore:` Changes to build process, dependencies, etc.

### Examples

```
feat(project-management): add project status filtering

- Add filter by status parameter to project listing
- Implement status enum validation
- Add unit tests for filter functionality

Closes #123
```

```
fix(ai-service): resolve productivity model prediction error

The model was throwing an error when processing empty datasets.
Added validation to handle empty input gracefully.

Fixes #456
```

### Best Practices

- Write in imperative mood ("add feature" not "added feature")
- Don't capitalize the subject line
- Don't end the subject line with a period
- Limit the subject line to 50 characters
- Separate subject from body with a blank line
- Reference issues in the footer (e.g., "Closes #123")

## 🔄 Pull Request Process

### Before Submitting

1. **Update your branch:**
   ```bash
   git fetch upstream
   git rebase upstream/main
   ```

2. **Run tests locally:**
   ```bash
   mvn test                    # Backend tests
   cd Ai-Service && pytest    # AI Service tests
   ```

3. **Check code quality:**
   - No console errors or warnings
   - All tests passing
   - Code follows style guidelines

### Submitting a Pull Request

1. **Push your changes:**
   ```bash
   git push origin feature/your-feature-name
   ```

2. **Create Pull Request on GitHub:**
   - Go to your fork on GitHub
   - Click "New Pull Request"
   - Provide a clear, descriptive title
   - Fill out the PR template

3. **PR Description Template:**
   ```markdown
   ## Description
   Brief description of changes
   
   ## Type of Change
   - [ ] Bug fix
   - [ ] New feature
   - [ ] Breaking change
   
   ## How Has This Been Tested?
   Describe the testing you've done
   
   ## Screenshots (if applicable)
   
   ## Checklist
   - [ ] Code follows style guidelines
   - [ ] Comments added for complex logic
   - [ ] Tests added/updated
   - [ ] Documentation updated
   - [ ] No breaking changes
   ```

### PR Review Process

- Expect feedback from maintainers
- Address review comments promptly
- Mark conversations as resolved after addressing them
- Keep PRs focused on a single feature/fix
- Aim for PRs with < 400 lines of changes when possible

## 🧪 Testing

### Backend Testing

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ProjectControllerTest

# Run with coverage
mvn test jacoco:report
```

### AI Service Testing

```bash
cd Ai-Service

# Run all tests
pytest

# Run with coverage
pytest --cov=app tests/

# Run specific test
pytest tests/test_productivity.py
```

### Writing Tests

**Java - JUnit 5 Example:**
```java
@SpringBootTest
class ProjectServiceTest {
    
    @Mock
    private ProjectRepository repository;
    
    @InjectMocks
    private ProjectService service;
    
    @Test
    void testGetProjectById_Success() {
        // Arrange
        Project project = new Project();
        when(repository.findById(1L)).thenReturn(Optional.of(project));
        
        // Act
        ProjectDto result = service.getProjectById(1L);
        
        // Assert
        assertNotNull(result);
    }
}
```

**Python - Pytest Example:**
```python
def test_productivity_calculation():
    """Test productivity score calculation."""
    # Arrange
    employee_data = {
        "completed_tasks": 10,
        "on_time_delivery": 0.95
    }
    
    # Act
    score = calculate_productivity(employee_data)
    
    # Assert
    assert score >= 0 and score <= 100
    assert score > 85  # High productivity
```

### Coverage Requirements

- Aim for > 80% code coverage for new features
- Cover both happy path and edge cases
- Include integration tests for critical flows

## 📚 Documentation

### Code Documentation

1. **Javadoc for Java:**
   ```java
   /**
    * Comprehensive description of the method.
    * 
    * @param param1 description of param1
    * @param param2 description of param2
    * @return description of return value
    * @throws CustomException if certain conditions occur
    */
   public ReturnType methodName(ParamType param1, ParamType param2) {
   }
   ```

2. **Docstrings for Python:**
   ```python
   def function_name(param1: Type1, param2: Type2) -> ReturnType:
       """
       One-line summary of function purpose.
       
       More detailed description if needed.
       
       Args:
           param1: Description of param1
           param2: Description of param2
           
       Returns:
           Description of return value
           
       Raises:
           CustomException: When certain conditions occur
       """
   ```

### README and Guides

- Update README.md if adding new features or changing setup
- Create documentation files for complex features in `docs/` directory
- Include usage examples and code snippets
- Document environment variables and configuration options

## 🐛 Reporting Issues

### Before Creating an Issue

1. Check existing issues to avoid duplicates
2. Check the documentation and README
3. Try to isolate the problem

### Issue Template

**Title:** Clear, descriptive title

**Description:**
```markdown
## Description
Brief description of the issue

## Steps to Reproduce
1. Step 1
2. Step 2
3. Step 3

## Expected Behavior
What should happen

## Actual Behavior
What actually happens

## Environment
- OS: [e.g., Ubuntu 20.04]
- Java Version: [e.g., 17]
- Python Version: [e.g., 3.10]
- Spring Boot Version: [from pom.xml]

## Additional Context
Any additional information, logs, or screenshots
```

## 📊 Project Modules

When contributing to specific modules, ensure compatibility:

| Module | Owner | Technology |
|--------|-------|-----------|
| User Management | Backend Team | Java/Spring |
| Project Management | Backend Team | Java/Spring |
| Leave Management | Backend Team | Java/Spring |
| AI Module | AI Team | Python/FastAPI |
| Notifications | Backend Team | Java/Spring |

## 🎓 Learning Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [FastAPI Documentation](https://fastapi.tiangolo.com/)
- [JPA & Hibernate Guide](https://hibernate.org/orm/documentation/)
- [Scikit-learn Documentation](https://scikit-learn.org/)
- [Git Documentation](https://git-scm.com/doc)

## ❓ Questions?

- Ask in GitHub issues with `question` label
- Check existing discussions
- Contact the maintainers

## 🙏 Thank You!

Your contributions help make this platform better for everyone. We appreciate your time and effort!

---

**Last Updated:** May 2026
