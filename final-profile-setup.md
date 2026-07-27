# PrepPilot Profile Setup Flow Documentation

This document outlines the end-to-end flow of the Profile Setup process in PrepPilot, covering navigation, state management, and the integration of AI-assisted resume extraction.

## 1. Entry Point: Session Management
The app's entry logic is handled in `PrepPilotApp.kt` using `SessionViewModel`.

- **Splash State**: On startup, `SessionViewModel` synchronously checks `authRepository.isUserLoggedIn()`. 
- **Navigation Logic**:
    - **Not Logged In**: Navigates to `Onboarding`.
    - **Logged In but Incomplete Profile**: Navigates to `ProfileSetupGraph`.
    - **Logged In and Complete Profile**: Navigates directly to `Dashboard`.

## 2. Profile Setup Graph Flow
The profile setup is a multi-step process managed by a single shared `ProfileSetupViewModel` (scoped to the navigation graph).

### Step 1: Selection Screen (`ProfileSetupScreen`)
- **Purpose**: Let users choose between uploading a resume for AI analysis or entering details manually.
- **AI Path**: User selects a PDF/Docx. Gemini analyzes the file and navigates to Step 2 with pre-filled data.
- **Manual Path**: User skips analysis and goes directly to Step 2.

### Step 2: Basic Information (`ManualBasicInfoScreen`)
- **Fields**: Full Name, Branch, Graduation Year, Highest Qualification.
- **Features**: Avatar selection (Gallery or Presets).
- **Validation**: Name length and character checks; all fields required.

### Step 3: Skills Selection (`ManualSkillsScreen`)
- **Fields**: Technical Skills, Soft Skills, and Custom Skills.
- **Features**: Multi-select chips for common skills + text input for custom skills.
- **Smart Merge**: If resume was analyzed, AI-extracted skills are merged with manual selections.
- **Validation**: Minimum of 3 skills required.

### Step 4: Target Role (`ManualTargetRoleScreen`)
- **Fields**: Target Job Role, Preferred Domain (Optional), Preferred Companies.
- **Features**: Dropdown for roles, multi-select for companies.
- **Validation**: Target Role is required.

### Step 5: Resume & Work Details (`ManualResumeDetailsScreen`)
- **Fields**: Resume Text (Raw Summary), Projects, and Work Experiences.
- **Features**: 
    - AI pre-fills this section if a resume was uploaded.
    - Manual "Add Project/Experience" form.
- **Smart Merge**: Prevents duplicate projects based on Title + Organization matching.
- **Validation**: Either a resume file or raw resume text must be present.

### Step 6: Review & Confirm (`ReviewConfirmationScreen`)
- **Purpose**: Final summary of all data before persistence.
- **Features**: "Edit" buttons for each section to jump back to specific steps.
- **Persistence**: Clicking "Finish" triggers `saveProfile()`.

## 3. Technical Implementation Details

### State Management
- **ViewModel**: `ProfileSetupViewModel` holds a `ProfileSetupUiState` which contains a `ProfileSetupFormState`.
- **Mapping**: `ProfileSetupMapper.kt` handles conversion between the `FormState` and the `UserProfile` domain model.

### AI Integration
- **Model**: `gemini-1.5-flash` (or newer) configured for **JSON Structured Output**.
- **Prompting**: `GeminiResumeExtractionPrompt` provides a strict schema to ensure the response maps perfectly to our Kotlin data classes.

### Data Persistence
- **Repository**: `FirebaseProfileRepository` saves the finalized `UserProfile` to the `profiles` collection in Firestore.
- **Completion Flag**: Sets `isProfileCompleted = true`, which tells the `SessionViewModel` to navigate to the Dashboard on future app starts.

## 4. Edge Case Handling
- **Startup Flicker**: Fixed by initializing `SessionViewModel` state with a synchronous login check.
- **Autofill Polish**: Background highlights for autofilled emails are set to `Transparent` for better UI consistency.
- **Input Sanitization**: Email and name fields are automatically trimmed of trailing spaces during authentication.
