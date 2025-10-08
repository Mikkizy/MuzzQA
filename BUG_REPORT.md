# Muzz Dating App - Bug Report

**Tested By:** Miracle Ukaka

**Date:** 2025-10-08

**App Version:** Version 1.0.0

**Test Environment:** Samsung Galaxy A54 (Android 15)

---

## BUG-001: Login Button Enabled with Empty Credentials

**Severity:** Medium

**Priority:** P2

**Status:** Open

### Description
The login button remains enabled when both username and password fields are empty, allowing users to submit an empty form.

### Steps to Reproduce
1. Launch the Muzz app
2. Observe the login screen
3. Do NOT enter any credentials
4. Observe the login button state

### Expected Behavior
- Login button should be **disabled** when credentials are empty
- OR validation error should appear when clicking with empty fields

### Actual Behavior
- Login button is **enabled** even with empty fields
- User can click login with no input

### Impact
- Poor user experience
- Unnecessary API calls with empty credentials
- No client-side validation

### Test Case Reference
- **Test ID:** TC-LOGIN-005
- **File:** `LoginFlowTest.kt` - `test005_loginWithEmptyCredentials_ExpectValidation()`

### Suggested Fix
Add input validation:
```kotlin
val isLoginEnabled = username.isNotBlank() && password.isNotBlank()

Button(
    onClick = { ... },
    enabled = isLoginEnabled,
    ...
)
```

### Screenshots

<img src="screenshots/Screenshot_20251007_175535_Muzz.jpg" width="200" alt="Screenshot showing enabled login button with empty fields">


## BUG-002: Missing Test Tags on UI Elements

**Severity:** High (for testing)

**Priority:** P1

**Status:** Fixed in submitted solution

### Description
Several UI elements lack test tags (`testTag()` modifier), making automated testing difficult and violating accessibility best practices.

### Missing Test Tags
- `username_field` on username input
- `password_field` on password input
- `login_button` on login button
- `username_error` on username error indicator
- `password_error` on password error indicator
- Error state components in ProfilesScreen

### Impact
- Cannot write reliable automated tests
- Fails locale-independent testing requirement
- Poor accessibility support

### Test Case Reference
- All automated tests depend on these tags

### Status
**FIXED** - Added all necessary test tags in submitted solution

---

## BUG-003: Error Indicators Not Visually Clear

**Severity:** Medium

**Priority:** P2

**Status:** Open

### Description
When login fails, error indicators by username/password fields are not clearly visible or may not appear at all.

### Steps to Reproduce
1. Enter wrong username: "wronguser"
2. Enter correct password: "password"
3. Click Login
4. Observe error indication

### Expected Behavior
- Clear visual indicator (red border, icon, or marker) appears next to the incorrect field
- Error persists until user corrects input

### Actual Behavior
- Error indication may be missing or not prominent
- Only error message text displayed at bottom

### Test Case Reference
- **Test ID:** TC-LOGIN-002a, TC-LOGIN-002b

### Suggested Fix
Add prominent error indicators:
```kotlin
// Add visual error markers
if (usernameError) {
    Text(
        text = "✗",
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.testTag("username_error")
    )
}
```

---

## BUG-004: Error Message Doesn't Clear on Field Edit

#### Severity: Low (Minor UX Issue)
#### Priority: P3 (Future enhancement)
#### Status: Open

**Description:**
After a failed login attempt, the error message remains visible even when the user starts editing the fields to retry.

**Steps to Reproduce:**
1. Launch app
2. Enter wrong credentials
3. Click Login (error appears)
4. Start typing in username field
5. Observe error message

**Expected Behavior:**
Error message should disappear as soon as user starts editing either field, providing immediate feedback that they can retry.

**Actual Behavior:**
Error message persists until successful login or app restart.

**Impact:**
- Slightly confusing UX
- Error from previous attempt visible during new attempt
- Minor visual clutter

**Screenshots:**

<img src="screenshots/Screenshot_20251008_172350_Muzz.jpg" width="200" alt="Screenshot showing persistent error while editing">

**Proposed Fix:**
Add side effect to clear error on text change:
```kotlin
OutlinedTextField(
    value = username,
    onValueChange = {
        username = it
        errorMessage = null // ADD THIS
    },
    ...
)
```

**Code Location:**
`LoginScreen.kt`, Lines 104-105, 111-112

**Test Case:**
`LoginFlowTest.kt` - `errorMessage_IsCleared_WhenUserEditsField()`
Currently ignored with `@Ignore("BUG-004")`

---

## BUG-005: Session Persistence Is Not Completely Implemented

**Severity:** High

**Priority:** P1

**Status:** Open

### Description
Scenario 4 from “As a user I want to log in to the app” requirements states: "User opens app next time (when previously logged in), user is taken straight to the discover screen." This is not implemented completely. However, it only works on activity recreation, not when the application is completely killed. Hence, the test passes but still counts as a bug from manual testing, if application is completely terminated.

### Steps to Reproduce
1. Login with valid credentials
2. Reach profiles screen
3. Close app completely (kill process)
4. Reopen app

### Expected Behavior
- User should go **directly to profiles screen** (skip login)
- Session should persist across app restarts

### Actual Behavior
- User still sees login screen again.

### Test Case Reference
- **Test ID:** TC-LOGIN-004
- **File:** `LoginFlowTest.kt` - `test004_userStaysLoggedInOnSubsequentLaunch()`

### Implementation Required
Add session management:
- Save login state in SharedPreferences or DataStore
- Check login state in MainActivity onCreate
- Navigate accordingly

---

## BUG-006: Network Error Handling May Be Missing

**Severity:** High

**Priority:** P1

**Status:** Open

### Description
Scenario 2 from requirements states profiles should show error with retry button when there's no internet. This is not fully implemented.

### Steps to Reproduce
1. Login successfully
2. Disable WiFi and mobile data
3. Kill and restart app
4. Observe behavior

### Expected Behavior
- Error message: "Failed to load profiles"
- Retry button displayed
- Graceful error handling

### Actual Behavior
- Shows profile with blank image.
- Retry button missing

### Test Case Reference
- **Test ID:** TC-PROFILES-002
- **File:** `ProfilesFlowTest.kt` - `test002_profilesFailToLoadWithoutInternet()`

---

## Summary

| Bug ID | Severity | Priority | Status | Test Coverage |
|--------|----------|----------|--------|---------------|
| BUG-001 | Medium   | P2       | Open   | ✅ Automated |
| BUG-002 | High     | P1       | Fixed  | ✅ Automated |
| BUG-003 | Medium   | P2       | Open   | ✅ Automated |
| BUG-004 | Low      | P3       | Open   | ✅ Automated |
| BUG-005 | Medium   | P1       | Open   | ✅ Automated |
| BUG-006 | High     | P2       | Open   | ✅ Automated |

**Total Bugs Found:** 6

**Automated Test Coverage:** 100%

**Manual Verification Required:** 3 bugs
