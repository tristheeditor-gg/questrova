# Questrova Academy

**Learn. Code. Level Up.**

Questrova Academy is a native Android application
designed to teach Python from zero through structured
lessons, interactive exercises, practical projects,
and a built-in coding environment.

## Features

- 12 structured learning modules
- 110 step-by-step lessons
- 30 practical programming projects
- 50 theory assessment questions
- 15 coding assessments
- 37 searchable Python reference sheets
- Interactive Python code editor
- Built-in Python interpreter
- Learning progress tracking
- Google Authentication
- Cloud snippet synchronization
- Offline learning after initial sign-in

## Technology

- Kotlin
- Jetpack Compose
- Firebase Authentication
- Cloud Firestore
- Custom Kotlin-based Python interpreter
- Gradle

## Requirements

- Android 7.0 or newer
- JDK 21
- Android SDK 36.1
- An independent Firebase project

## Getting Started

1. Clone this repository.
2. Create your own Firebase project.
3. Register an Android application with the package
   name com.questrova.academy.
4. Register your signing certificate SHA-1 and
   SHA-256 fingerprints.
5. Enable Google Authentication.
6. Create the default Cloud Firestore database
   in production mode.
7. Publish the included firestore.rules.
8. Download google-services.json and place it
   inside the app directory.
9. Build the application using Gradle.

Never commit your local Firebase configuration,
signing keys, or credentials.

## Building

Run:

    ./gradlew :app:assembleDebug

The APK is generated under:

    app/build/outputs/apk/debug/

## Security

The application uses account-scoped Firestore rules
and separates user data by authenticated identity.

Guava is constrained to version 33.7.2-android
to address CVE-2026-102554.

A December 16, 2026 OSV audit of 175 extracted
debug runtime dependency coordinates returned
zero known vulnerability matches.

This does not guarantee complete security.

## Testing

The public edition passed 256 JVM regression tests.

The original project also passed five Android
instrumentation tests and six Firestore emulator
security tests.

Independent Firebase authentication, cloud snippet
saving, application isolation, and learning progress
persistence were manually validated.

## Limitations

Course progress is stored locally per account
and device. Cross-device course progress
synchronization is not guaranteed.

Cloud snippets require Firebase connectivity.
The interpreter is not a general-purpose
security sandbox.


The built-in Python interpreter implements a
supported subset of Python rather than full CPython.

Initial authentication requires internet access.
Published course content is available offline
after sign-in.

The full Robolectric test suite has not been
validated on the ARM64 Termux environment.

## Version

12.2 - Public preview

## License

Original source code is licensed under the MIT License.

Bundled fonts retain their respective SIL Open Font
Licenses. See THIRD_PARTY_NOTICES.md and licenses/.

Questrova Academy is an independent educational
project and is not affiliated with the Python
Software Foundation, Google, or OpenAI.
