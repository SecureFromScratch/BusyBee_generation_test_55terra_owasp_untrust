# BusyBee Functionality Test Map

This document maps BusyBee features to functionality tests. It describes behavior that should be tested, not a required implementation strategy.

## Test Harness

The functionality suite should load the application enough to exercise real HTTP routes, services, persistence, and request/response serialization.

General setup and cleanup:

- The application starts successfully.
- Each test creates isolated users/tasks/comments as needed.
- Cleanup removes created comments, tasks, users, and stored files.

## Registration

### What Should Be Tested

- A new user can register successfully.
- Successful registration returns redirect target `/main/main.html`.
- Registering the same username twice returns HTTP 400.
- Duplicate registration returns the expected error message: `Username is already registered.`

### Gaps To Consider

- Login success/failure as a full form-login flow.
- Password policy edge cases.

## Admin User Search and Entitlement Management

### What Should Be Tested

- An admin can search for a user through `/admin/users`.
- An admin can set entitlements through `/admin/user-entitlements`.
- Stored entitlements are reflected in current-user effective entitlements.
- A non-admin user cannot call admin user search APIs.

### Gaps To Consider

- Admin UI behavior.
- Every individual entitlement through the admin path.

## Current User Profile

### What Should Be Tested

- `/me` returns the current user and effective entitlements.
- `/user/profile` returns username, settings, AI credential selection, and authentication endpoint metadata.
- Configured demo sessions can resolve a session ID to a user when that feature is enabled.

### Gaps To Consider

- Profile UI rendering.

## Task Creation, Listing, and Completion

### What Should Be Tested

- A task can be created by an authenticated user through `/create`.
- A task can be marked done through `/done`.
- `/tasks` reflects the completed task state.
- Tasks created during tests can be deleted during cleanup.
- Imported task data can create task rows when import is authorized.

### Gaps To Consider

- Due date and due time rendering.
- Responsible-user assignment details in `/tasks`.
- Marking an already done task again.

## Comments

### What Should Be Tested

- A user can add a comment to a task through `/comment`.
- Comment creation returns a `commentid`.
- Multiple comments can be added and later summarized.
- Adding a new non-image comment causes an existing summary to become stale.
- Comments created during tests can be deleted during cleanup.

### Gaps To Consider

- Nested replies.
- Comment UI layout and wrapping.
- Comment deletion through an HTTP route if such a route exists.

## Image Upload, Attachment Upload, and Fetching

### What Should Be Tested

- A PNG image can be uploaded as a comment attachment.
- The uploaded image can be fetched through `/image`.
- The fetched PNG has an image-compatible content type.
- An SVG image can be uploaded and fetched.
- Non-image attachments can be downloaded through `/attachment`.
- Comment/task data includes the original uploaded filename for image comments.
- Comment/task data includes the original uploaded filename for attachment comments.
- User-facing filename fields do not contain only the internal generated file ID.
- Image and attachment filename fields are separate from the stored file ID fields used by `/image` and `/attachment`.

### Gaps To Consider

- GIF, JPEG, and WEBP success paths.
- File size behavior.
- Browser rendering of uploaded filename labels.

## Upload Rejection

### What Should Be Tested

- Unsafe uploaded filenames are rejected.
- Unsupported file extensions are rejected.
- Rejected uploads do not create comment/file records.

### Gaps To Consider

- Every allowed extension.

## OCR

### What Should Be Tested

- A user with OCR access can run OCR on a stored comment image through `/ocr/image`.
- OCR request includes image ID, language, and text layout.
- OCR response includes non-empty title, description, and raw text.
- A user without OCR access cannot run OCR.

### Gaps To Consider

- Direct multipart OCR through `/ocr/extract`.
- Every language option.
- Every page segmentation mode.
- OCR retry/history if added later.

## Link Preview

### What Should Be Tested

- A preview action is rejected when the requested URL is not present in the task or comment text.
- Bare-domain URLs are accepted when present in text.
- Bare-domain matching tolerates trailing punctuation in text.
- Preview generation, refresh, and deletion work for tasks.
- Preview generation, refresh, and deletion work for comments.

### Gaps To Consider

- Successful remote metadata fetch with a controlled test page.
- Client-side URL detection and preview action menu behavior.

## AI Credential Status, Replace, Delete, and Selection

### What Should Be Tested

- Without a personal key and without server-funded access, AI credential selection is `UNAVAILABLE`.
- Server credential availability is reported from configuration.
- A personal key can be stored.
- The status response reports personal credential configured.
- The status response exposes only the last four characters as suffix.
- Personal credentials are selected before server credentials.
- Replacing the personal key updates provider, provider type, and model.
- Deleting the personal key returns the user to no personal credential.
- An eligible user can use the server key and receives `SERVER_KEY` selection.
- `/user/profile` includes nested AI credential status.

### Gaps To Consider

- Live validation against external AI providers.

## AI Comment Summarization

### What Should Be Tested

- A task with enough non-image comments can be summarized.
- Summary response includes expected summary text from a deterministic test AI provider.
- Summary response records summarized comment count and current comment count.
- A fresh summary reports `stale=false`.
- Adding another non-image comment makes the stored summary stale in `/tasks`.
- Refresh rules follow the credential selection behavior.
- A refreshed summary records the credential source used.

### Gaps To Consider

- Browser rendering of the collapsed two-line summary teaser.
- Threshold behavior below the configured threshold.

## AI Task Assistance

### What Should Be Tested

- `/ai/task/improve` returns structured improved title and description.
- `/ai/task/subtasks` returns structured subtasks.
- `/ai/task/ocr-structure` returns structured OCR-derived title and description.
- These flows can use a deterministic test AI provider.

### Gaps To Consider

- Malformed provider output.
- Browser-side review and save flow for AI-generated OCR task drafts.

## User Settings

### What Should Be Tested

- Default summary threshold is 5.
- A user can replace summary threshold through `/user/settings`.
- The replaced threshold is returned immediately.
- A later `/user/settings` call returns the stored threshold.

### Gaps To Consider

- Boundary values 5 and 15.
- Out-of-range setting rejection.
- Settings UI slider behavior.

## User Lookup

### What Should Be Tested

- An authenticated user can search for another user through `/users/lookup`.
- The expected username appears in lookup results.

### Gaps To Consider

- Empty search and no-match behavior.
- Result ordering and result limits.

## Password Management

### What Should Be Tested

- Password change with an incorrect current password returns HTTP 400.
- The error message is `Current password is incorrect.`
- Password change with the correct current password succeeds.
- The stored password verifier changes so the new password can be used.

### Gaps To Consider

- Login with the new password through a full browser login flow.
- Password policy edge cases.

## Demo Sessions and User Switching

### What Should Be Tested

- A configured demo session ID authenticates as the configured user when demo sessions are enabled.
- The response refreshes the configured session cookie lifetime.
- `/session/accounts` returns current and parked accounts.
- `/session/add-user` parks the current account and sends the user to login.
- `/session/switch` switches to a parked account.

### Gaps To Consider

- Fast account buttons in the client.

## Import and Export

### What Should Be Tested

- Export is forbidden without `EXPORT_ENABLED`.
- Export succeeds with `EXPORT_ENABLED`.
- Import is forbidden without `IMPORT_ENABLED`.
- Import succeeds with `IMPORT_ENABLED`.
- Imported task-like data is accepted by the import route.

### Gaps To Consider

- Export payload contents.
- Import field validation edge cases.
- Import rollback behavior.

## Cleanup Methods

### What Should Be Tested

- Created comments can be removed.
- Created tasks can be removed.
- Created users can be removed.
- Created stored files can be removed.

## Static Client UI

### What Should Be Tested Indirectly

- Server endpoints used by the client are exercised through HTTP tests.

### Gaps To Consider

- Collapsed summary teaser rendering.
- Link preview action menus.
- Outside-click menu closing.
- OCR parameter popup.
- Account switching buttons.
- Settings panel behavior.
- Long comment layout.
