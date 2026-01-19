# TaskSocial Database Structure

This document describes the Firebase Firestore database structure for the TaskSocial application.

## Collections Overview

The database uses Firebase Firestore with the following collections:

1. **user_profiles** - User profile information and preferences
2. **tasks** - Calendar tasks/todos
3. **calendar_events** - Calendar events (meetings, appointments)
4. **pomodoro_sessions** - Pomodoro timer sessions
5. **pomodoro_settings** - User Pomodoro timer settings
6. **pomodoro_daily_stats** - Daily Pomodoro statistics
7. **ai_suggestions** - AI-generated suggestions
8. **daily_productivity** - Daily productivity metrics
9. **productivity_insights** - Generated productivity insights

## Collection Details

### 1. user_profiles
**Collection Path:** `user_profiles/{userId}`

**Document Structure:**
```kotlin
{
  userId: String (document ID)
  name: String
  email: String
  phone: String
  profilePictureUrl: String?
  bio: String
  academicDetails: {
    college: String
    branch: String
    semester: String
    rollNumber: String
    graduationYear: String
  }?
  productivityStats: {
    tasksCompleted: Int
    studyHoursTracked: Double
    currentStreak: Int
    longestStreak: Int
    productivityScore: Int
    weeklyTasksCompleted: Int
    weeklyTasksTotal: Int
    pomodoroSessionsCompleted: Int
    averageFocusTime: Double
  }
  achievements: Array<{
    id: String
    title: String
    description: String
    iconName: String
    unlockedAt: String?
    isUnlocked: Boolean
    category: String (AchievementCategory enum)
  }>
  preferences: {
    isDarkMode: Boolean
    notificationsEnabled: Boolean
    taskReminders: Boolean
    studyReminders: Boolean
    pomodoroReminders: Boolean
    weeklyReports: Boolean
  }
  createdAt: String (ISO LocalDateTime)
  updatedAt: String (ISO LocalDateTime)
}
```

### 2. tasks
**Collection Path:** `tasks/{taskId}`

**Indexes Required:**
- userId (ascending) + dueDate (ascending)
- userId (ascending) + status (ascending)

**Document Structure:**
```kotlin
{
  id: String (document ID)
  userId: String
  title: String
  description: String
  category: String (TaskCategory enum: STUDY, WORK, PERSONAL, GYM, HEALTH, SOCIAL, SHOPPING, OTHER)
  priority: String (TaskPriority enum: LOW, MEDIUM, HIGH)
  status: String (TaskStatus enum: PENDING, COMPLETED, OVERDUE, IN_PROGRESS)
  dueDate: String (ISO LocalDate)
  dueTime: String? (ISO LocalTime)
  reminderTime: String? (ISO LocalDateTime)
  estimatedDuration: Int? (minutes)
  isAllDay: Boolean
  createdAt: String (ISO LocalDateTime)
  completedAt: String? (ISO LocalDateTime)
  updatedAt: String (ISO LocalDateTime)
  tags: Array<String>
}
```

### 3. calendar_events
**Collection Path:** `calendar_events/{eventId}`

**Indexes Required:**
- userId (ascending) + startDateTime (ascending)
- userId (ascending) + endDateTime (ascending)

**Document Structure:**
```kotlin
{
  id: String (document ID)
  userId: String
  title: String
  description: String
  startDateTime: String (ISO LocalDateTime)
  endDateTime: String (ISO LocalDateTime)
  category: String (TaskCategory enum)
  isAllDay: Boolean
  location: String
  attendees: Array<String>
  reminderMinutes: Int
  createdAt: String (ISO LocalDateTime)
  updatedAt: String (ISO LocalDateTime)
}
```

### 4. pomodoro_sessions
**Collection Path:** `pomodoro_sessions/{sessionId}`

**Indexes Required:**
- userId (ascending) + completedAt (descending)
- userId (ascending) + completedAt (ascending) + mode (ascending)

**Document Structure:**
```kotlin
{
  id: String (document ID)
  userId: String
  mode: String (PomodoroMode enum: FOCUS, SHORT_BREAK, LONG_BREAK)
  duration: Int (minutes)
  completedAt: String (ISO formatted date/time string)
  createdAt: String (ISO LocalDateTime)
}
```

### 5. pomodoro_settings
**Collection Path:** `pomodoro_settings/{userId}`

**Document Structure:**
```kotlin
{
  userId: String (document ID)
  soundEnabled: Boolean
  notificationsEnabled: Boolean
  autoStartNext: Boolean
  focusDuration: Int (minutes)
  shortBreakDuration: Int (minutes)
  longBreakDuration: Int (minutes)
  sessionsUntilLongBreak: Int
  updatedAt: String (ISO LocalDateTime)
}
```

### 6. pomodoro_daily_stats
**Collection Path:** `pomodoro_daily_stats/{userId}_{date}`

**Indexes Required:**
- userId (ascending) + date (ascending)

**Document Structure:**
```kotlin
{
  id: String (document ID: "{userId}_{date}")
  userId: String
  date: String (ISO LocalDate)
  sessionsCompleted: Int
  focusTimeMinutes: Int
  breakTimeMinutes: Int
  createdAt: String (ISO LocalDateTime)
  updatedAt: String (ISO LocalDateTime)
}
```

### 7. ai_suggestions
**Collection Path:** `ai_suggestions/{suggestionId}`

**Indexes Required:**
- userId (ascending) + createdAt (descending)
- userId (ascending) + isRead (ascending) + createdAt (descending)
- userId (ascending) + type (ascending)

**Document Structure:**
```kotlin
{
  id: String (document ID)
  userId: String
  type: String (AISuggestionType enum: SCHEDULE_TASK, RESCHEDULE_CONFLICT, BREAK_REMINDER, PRODUCTIVITY_TIP)
  title: String
  description: String
  suggestedTime: String? (ISO LocalDateTime)
  taskId: String?
  priority: String (TaskPriority enum)
  isRead: Boolean
  isAccepted: Boolean
  createdAt: String (ISO LocalDateTime)
  updatedAt: String (ISO LocalDateTime)
}
```

### 8. daily_productivity
**Collection Path:** `daily_productivity/{userId}_{date}`

**Indexes Required:**
- userId (ascending) + date (ascending)

**Document Structure:**
```kotlin
{
  id: String (document ID: "{userId}_{date}")
  userId: String
  date: String (ISO LocalDate)
  tasksCompleted: Int
  tasksTotal: Int
  focusTimeMinutes: Int
  productivityScore: Float (0.0 to 1.0)
  streak: Int
  createdAt: String (ISO LocalDateTime)
  updatedAt: String (ISO LocalDateTime)
}
```

### 9. productivity_insights
**Collection Path:** `productivity_insights/{insightId}`

**Indexes Required:**
- userId (ascending) + generatedAt (descending)
- userId (ascending) + type (ascending)

**Document Structure:**
```kotlin
{
  id: String (document ID)
  userId: String
  title: String
  description: String
  type: String (InsightType enum: PRODUCTIVITY_PATTERN, BEST_TIME, CATEGORY_ANALYSIS, STREAK_INFO, COMPLETION_RATE)
  value: String
  trend: String (TrendDirection enum: UP, DOWN, STABLE)
  generatedAt: String (ISO LocalDateTime)
  createdAt: String (ISO LocalDateTime)
}
```

## Repository Classes

All database operations are handled through repository classes:

- **UserProfileRepository** - Manages user profiles, preferences, and achievements
- **TaskRepository** - Manages calendar tasks (in `features/task_panel/data/repository`)
- **CalendarEventRepository** - Manages calendar events
- **PomodoroRepository** - Manages Pomodoro sessions, settings, and daily stats
- **AISuggestionRepository** - Manages AI suggestions
- **ProductivityRepository** - Manages daily productivity data and insights

## Security Rules (Firestore)

It is recommended to set up Firestore security rules to ensure users can only access their own data:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Helper function to check if user is authenticated
    function isAuthenticated() {
      return request.auth != null;
    }
    
    // Helper function to check if user owns the document
    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }
    
    // User profiles
    match /user_profiles/{userId} {
      allow read, write: if isOwner(userId);
    }
    
    // Tasks
    match /tasks/{taskId} {
      allow read, write: if isAuthenticated() && resource.data.userId == request.auth.uid;
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid;
    }
    
    // Calendar events
    match /calendar_events/{eventId} {
      allow read, write: if isAuthenticated() && resource.data.userId == request.auth.uid;
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid;
    }
    
    // Pomodoro sessions
    match /pomodoro_sessions/{sessionId} {
      allow read, write: if isAuthenticated() && resource.data.userId == request.auth.uid;
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid;
    }
    
    // Pomodoro settings
    match /pomodoro_settings/{userId} {
      allow read, write: if isOwner(userId);
    }
    
    // Pomodoro daily stats
    match /pomodoro_daily_stats/{statsId} {
      allow read, write: if isAuthenticated() && resource.data.userId == request.auth.uid;
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid;
    }
    
    // AI suggestions
    match /ai_suggestions/{suggestionId} {
      allow read, write: if isAuthenticated() && resource.data.userId == request.auth.uid;
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid;
    }
    
    // Daily productivity
    match /daily_productivity/{productivityId} {
      allow read, write: if isAuthenticated() && resource.data.userId == request.auth.uid;
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid;
    }
    
    // Productivity insights
    match /productivity_insights/{insightId} {
      allow read, write: if isAuthenticated() && resource.data.userId == request.auth.uid;
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid;
    }
  }
}
```

## Date/Time Format

All date and time fields use ISO 8601 format:
- **Dates**: `yyyy-MM-dd` (e.g., "2024-01-15")
- **Times**: `HH:mm:ss` (e.g., "14:30:00")
- **DateTimes**: `yyyy-MM-dd'T'HH:mm:ss` (e.g., "2024-01-15T14:30:00")

## Indexes

Create the following composite indexes in Firebase Console:

1. `tasks`: `userId` (Ascending) + `dueDate` (Ascending)
2. `tasks`: `userId` (Ascending) + `status` (Ascending)
3. `calendar_events`: `userId` (Ascending) + `startDateTime` (Ascending)
4. `calendar_events`: `userId` (Ascending) + `endDateTime` (Ascending)
5. `pomodoro_sessions`: `userId` (Ascending) + `completedAt` (Descending)
6. `pomodoro_daily_stats`: `userId` (Ascending) + `date` (Ascending)
7. `ai_suggestions`: `userId` (Ascending) + `createdAt` (Descending)
8. `ai_suggestions`: `userId` (Ascending) + `isRead` (Ascending) + `createdAt` (Descending)
9. `daily_productivity`: `userId` (Ascending) + `date` (Ascending)
10. `productivity_insights`: `userId` (Ascending) + `generatedAt` (Descending)

## Usage Example

```kotlin
// Get userId from Firebase Auth
val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

// Initialize repositories
val taskRepository = TaskRepository()
val pomodoroRepository = PomodoroRepository()
val userProfileRepository = UserProfileRepository()

// Get user's tasks
val tasks = taskRepository.getTasks(userId)

// Add a new task
val newTask = CalendarTask(...)
taskRepository.addTask(newTask, userId)

// Get Pomodoro sessions for today
val todaySessions = pomodoroRepository.getSessionsByDate(userId, LocalDate.now())

// Get user profile
val profile = userProfileRepository.getUserProfile(userId)
```
