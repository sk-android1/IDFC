# IDFC Android Application - Development Guidelines & Architecture Documentation

## Table of Contents
1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [Tech Stack](#tech-stack)
4. [Modules & Components](#modules--components)
5. [UI Layer](#ui-layer)
6. [Data Layer](#data-layer)
7. [Navigation Flow](#navigation-flow)
8. [Build & Configuration](#build--configuration)
9. [Issues & Improvements](#issues--improvements)
10. [Agent Guidelines](#agent-guidelines)

---

## Project Overview

### Application Purpose
The IDFC application is a field agent management and lead processing system designed to handle financial services operations. It supports multiple company types (Relipay, Vidcom) and manages various job types including lead management, KYC processing, bank delivery tracking, and document verification.

### Key Features
- **User Management**: Agent and retailer onboarding with PAN/Aadhaar verification
- **Lead Processing**: Job assignment, tracking, and status management
- **KYC Processing**: Aadhaar verification, photo matching, and document uploads
- **Delivery Tracking**: Real-time location tracking using GPS
- **Barcode/QR Scanning**: Integration with barcode scanning capabilities
- **Multi-Company Support**: Dynamic theming and branding based on company type (Relipay/Vidcom)
- **Multi-Module Architecture**: Modularized app and idfcmodule library

### Target Users
- Field agents
- Retailers
- ASM (Area Sales Managers)
- Admin users for approval workflows

---

## Architecture

### Architecture Pattern
**MVP (Model-View-Presenter) with elements of MVC**

The application follows a component-based architecture with clear separation of concerns:
- **Activities** serve as containers and entry points
- **Fragments** handle UI presentation and user interactions
- **Adapters** manage list/recycler view data binding
- **Models** represent data entities
- **Web Services** handle API communication
- **Utils** provide helper functions for common operations

### Package Structure

```
com.service.idfc/                      # Main Application Module
├── MainActivity.java                  # Entry point activity
└── UserModel.java                     # User data model

com.service.idfcmodule/                # Feature Library Module
├── IdfcMainActivity.java              # Main dashboard container
├── adaptors/                          # RecyclerView adapters
│   ├── BankListAdapter.java
│   ├── LeadListAdapter.java
│   ├── UserListAdaptor.java
│   └── DeliveryBranchListAdapter.java
├── fragments/                         # Fragment-based screens
│   ├── DashboardFragment.java
│   ├── AsmRetAssignFragment.java
│   └── AsmRetAssignListFragment.java
├── lead/                              # Lead & job management
│   ├── LeadListFragment.java
│   ├── BankListFragment.java
│   ├── DeliveryTrackingFragment.java
│   ├── CaseEnquiryFragment.java
│   ├── MyScannerNew.java
│   └── [13+ lead-related fragments]
├── models/                            # Data models
│   ├── LeadModel.java
│   ├── UserModel.java
│   ├── BankModel.java
│   ├── LeadModel.java
│   └── ChequeDetailsModel.java
├── retailerkyc/                       # KYC processing flow
│   ├── AadharFragment.java
│   ├── PhotoUploadFragment.java
│   ├── UploadDocumentFragment.java
│   └── ApplicationApprovedFragment.java
├── myinterface/                       # Callback interfaces
│   ├── LeadItemClicked.java
│   ├── BankItemClicked.java
│   ├── BranchItemClicked.java
│   └── LocationListener.java
├── web_services/                      # Network communication
│   ├── RetrofitClient.java
│   └── WebServices.java
└── utils/                             # Helper utilities
    ├── GPSTracker.java
    ├── NetworkUtils.java
    ├── ReplaceFragmentUtils.java
    ├── PhotoUploadUtils.java
    ├── LocationHelper.java
    ├── MyConstantKey.java
    ├── UserListSingelton.java
    └── [10+ utility classes]
```

### Key Design Patterns Used

1. **Singleton Pattern**: `RetrofitClient`, `UserListSingelton`
2. **Observer Pattern**: Callback interfaces in `myinterface` package
3. **Adapter Pattern**: RecyclerView adapters for list management
4. **Fragment Manager Pattern**: Using `FragmentTransaction` for screen navigation
5. **Service Pattern**: `AddressFetcherService` for background operations

---

## Tech Stack

### Core Development
- **Language**: Java (8+)
- **Build System**: Gradle (8.5.1+)
- **IDE**: Android Studio

### Android SDK Versions
- **compileSdk**: 34
- **targetSdk**: 34
- **minSdk**: 21 (Android 5.0 - Lollipop)
- **Java Version**: 1.8

### Key Dependencies

#### Networking & JSON
- **Retrofit**: 2.9.0 - REST API client
- **Converter Gson**: 2.9.0 - JSON serialization/deserialization
- **Converter Scalars**: 2.9.0 - Scalar type handling
- **OkHttp Logging Interceptor**: 5.0.0-alpha.10 - HTTP request/response logging
- **Gson**: 2.8.6 - JSON parsing library

#### UI Framework
- **Android AppCompat**: 1.7.1 - Support for older Android versions
- **Material Design**: 1.12.0 - Material Design components
- **ConstraintLayout**: 2.1.4 - Responsive layout system
- **Android Activity**: 1.9.2 - Activity lifecycle support

#### Media & Imaging
- **Picasso**: 2.71828 - Image loading and caching
- **Glide**: 4.12.0 - Advanced image loading library
- **Android GIF Drawable**: 1.2.25 - GIF animation support
- **Barcode Scanner (ZXing)**: 1.9.8 - QR/Barcode scanning
- **Code Scanner**: 2.3.2 - Camera-based code scanning (JitPack)

#### Location Services
- **Google Play Services Location**: 21.3.0 - GPS and location services

#### Testing
- **JUnit**: 4.13.2
- **AndroidX Test JUnit**: 1.2.1
- **Espresso Core**: 3.6.1 - UI testing framework

### Repository Configuration
- Google Maven Repository
- Maven Central Repository
- JitPack Repository (for custom libraries)

---

## Modules & Components

### 1. Main Application Module (`app`)
**Purpose**: Entry point and user interface orchestration

#### Components:
- **MainActivity** (com.service.idfc.MainActivity)
  - Entry point activity for the application
  - Handles view binding and edge-to-edge display
  - Manages user list and navigation to idfcmodule features
  - Uses ActivityResultLauncher for inter-activity communication

- **UserModel** (com.service.idfc.UserModel)
  - POJO representing user data
  - Fields: name, username, phone, assignedStatus, pannumber, email

### 2. IDFC Module Library (`idfcmodule`)
**Purpose**: Core business logic and feature implementation

#### Main Container:
- **IdfcMainActivity** (com.service.idfcmodule.IdfcMainActivity)
  - Container activity for fragment-based navigation
  - Holds static global variables (comType, appType, retailerId, panNo, asmId, bankId, etc.)
  - Manages AlertDialog for error handling
  - Supports dynamic theming based on company type

#### Dashboard:
- **DashboardFragment** (com.service.idfcmodule.fragments.DashboardFragment)
  - Central hub for agent operations
  - Navigation to assignment, lead list, and other modules
  - Company-specific theming (Vidcom/Relipay)
  - Back press handling with callbacks

#### Assignment Management:
- **AsmRetAssignFragment** - ASM/Retailer assignment creation
- **AsmRetAssignListFragment** - Display assigned agents/retailers

#### Lead & Job Management:
- **LeadListFragment** - Primary interface for job listing and filtering
- **BankListFragment** - Bank selection for delivery jobs
- **DeliveryTrackingFragment** - GPS-based delivery progress tracking
- **PickupTrackingFragment** - Pickup location tracking
- **CaseEnquiryFragment** - Case investigation and remarks
- **DeliveryBranchListFragment** - Branch selection for deliveries

#### Barcode/QR Scanning:
- **MyScannerNew** (Activity) - New barcode scanner implementation
- **MyScanner** (Activity) - Legacy barcode scanner
- Uses ZXing and Code Scanner libraries

#### KYC & Document Processing:
- **AadharFragment** - Aadhaar verification flow
- **PhotoUploadFragment** - Selfie/Photo matching for verification
- **UploadDocumentFragment** - Document upload handling
- **ApplicationApprovedFragment** - Approval confirmation screen

#### Cheque Processing:
- **DeliveredChequeUploadFragmentNew2/New3** - Cheque delivery and upload
- **DeliveredDocumentUploadFragment** - Supporting document uploads

#### Cash Management:
- **CashCalculateFragment** - Cash amount calculation for deliveries

#### Other Lead Operations:
- **CloseSRFragment/CloseSrAcceptanceFragment** - Service request closure
- **DeliveryBranchListFragment** - Branch selection UI

### 3. Data Models
Located in `com.service.idfcmodule.models`:

- **UserModel**
  - name, username, phone, pannumber, email
  - status, adminApproval, active flags
  - isSwitchChecked boolean
  - Implements Serializable

- **LeadModel**
  - jobId, leadId, srNo (service request number)
  - jobType, jobSubType
  - pickUpAddress, dropAddress, delivery status
  - GPS coordinates (lat, longi)
  - Customer details, branch info, IFSC code
  - Amounts, timers, QR verification flags

- **BankModel**
  - Bank information for delivery operations

- **ChequeDetailsModel**
  - Cheque metadata for tracking

- **BranchListModel**
  - Branch information and metadata

- **DynamicAddViewModel**
  - Dynamic form field handling

- **BadRequestHandle**
  - Error response mapping

### 4. Web Services Layer

#### RetrofitClient (com.service.idfcmodule.web_services.RetrofitClient)
**Singleton pattern for Retrofit instance management**

```
- Base URL: https://projects.ciphersquare.in/dsb/api/  (UAT)
- Connection Timeout: 180 seconds
- Read Timeout: 180 seconds
- Interceptor: HttpLoggingInterceptor (BODY level)
- JSON Parser: Gson (lenient mode)
```

#### WebServices Interface (com.service.idfcmodule.web_services.WebServices)
**Retrofit API definitions** (~40+ endpoints)

**Key API Endpoints**:
- Assignment: `/asm/assign-agent`, `/asm/agent-list`
- Verification: `/retailer/verify-agent`, `/retailer/verify-aadhaar`
- Media Upload: `/retailer/photo-match`, `/retailer/address-proof/list`
- Remarks: `/retailer/remark-list`, `/retailer/reschedule/remark-list`
- Lead Operations: `/retailer/lead-list`, `/retailer/lead/status`
- Cheque Management: `/retailer/cheque-delivery`
- Case Details: `/retailer/case-enquiry`

### 5. Adapters (RecyclerView)

- **LeadListAdapter** - Displays jobs/leads with status, actions
- **BankListAdapter** - Bank selection list
- **UserListAdaptor** - User/agent listing
- **DeliveryBranchListAdapter** - Branch selection for delivery

### 6. Callback Interfaces (com.service.idfcmodule.myinterface)

- **LeadItemClicked** - Item click callbacks for leads
- **BankItemClicked** - Bank selection callbacks
- **BranchItemClicked** - Branch selection callbacks
- **LocationListener** - Custom location update listener

### 7. Utility Classes (com.service.idfcmodule.utils)

| Utility | Purpose |
|---------|---------|
| **GPSTracker** | GPS location tracking, location provider management |
| **LocationHelper** | Location geocoding and address resolution |
| **NetworkUtils** | Internet connectivity checks, Google Maps integration |
| **PhotoUploadUtils** | Camera intent handling, image file creation |
| **ReplaceFragmentUtils** | Fragment transaction management, backstack handling |
| **MyConstantKey** | Centralized constant definitions (keys, values) |
| **UserListSingelton** | Global user list storage |
| **AddressFetcherService** | Background service for address resolution |
| **BitmapUtils** | Image manipulation and compression |
| **ConverterUtils** | Data type conversions |
| **FileUtil** | File I/O operations |
| **MyProgressDialog** | Custom progress dialog |
| **MyErrorDialog** | Custom error dialog |
| **CancelRequest** | Request cancellation handling |
| **RescheduleLead** | Reschedule logic for jobs |

---

## UI Layer

### Layout Structure

#### Activity Layouts
- `activity_main.xml` - Main app entry point (app module)
- `activity_idfc_main.xml` - Container for fragment navigation (idfcmodule)

#### Fragment Layouts
- `fragment_dashboard.xml` - Dashboard hub
- `fragment_lead_list.xml` - Lead listing
- `fragment_bank_list.xml` - Bank selection
- `fragment_delivery_tracking.xml` - GPS tracking display
- `fragment_pickup_tracking.xml` - Pickup progress
- `fragment_aadhar.xml` - Aadhaar verification form
- `fragment_photo_upload.xml` - Photo capture and preview
- `fragment_upload_document.xml` - Document selection
- `fragment_case_enquiry.xml` - Case details form
- `fragment_cash_calculate.xml` - Amount input
- And more specialized screens...

#### Item Layouts
- `lead_list_item.xml` - Individual lead/job item in RecyclerView
- Bank, branch, user list item layouts

### View Components & Patterns

#### Data Binding
- Uses `androidx.databinding` for view-to-data binding
- Enabled in build.gradle: `viewBinding.enabled = true`
- Activity/Fragment classes use binding classes (e.g., `ActivityMainBinding`)

#### RecyclerView Usage
- **LinearLayoutManager** for vertical lists
- **Custom Adapters** for complex item layouts
- **Click listeners** via callback interfaces

#### Custom Views & Components
- Custom themed buttons (Relipay vs Vidcom)
- GPS tracking map integrations
- Camera-based scanning interfaces
- Form layouts with dynamic field support

#### Dialog Management
- AlertDialog for confirmations
- Custom ProgressDialog for loading states
- Custom ErrorDialog for error messages

#### Responsive Design
- ConstraintLayout for complex layouts
- Orientation handling (portrait locked in AndroidManifest)
- Edge-to-edge display support (EdgeToEdge API)

### Theming System

**Dynamic Company-Based Themes**:
```java
if (comType.equalsIgnoreCase("Vidcom")) {
    requireActivity().setTheme(R.style.vidcom);
} else {
    requireActivity().setTheme(R.style.relipay);
}
```

**Resources**:
- `values/colors.xml` - Color definitions
- `values/styles.xml` - Base styles
- `values/themes.xml` - Theme variations (Relipay/Vidcom)
- `values-night/` - Dark mode resources
- `drawable/` - Vector and raster drawables
- `font/` - Custom font families

---

## Data Layer

### Network Communication

#### Retrofit Implementation
```java
// Singleton pattern
RetrofitClient.getInstance().getApi()
  .saveAgentByAsm(asm_id, bank_id, agents)
  .enqueue(new Callback<JsonObject>() {
      @Override
      public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
          // Handle success
      }
      
      @Override
      public void onFailure(Call<JsonObject> call, Throwable t) {
          // Handle error
      }
  });
```

#### API Response Handling
- JSON responses mapped to JsonObject via Gson
- Error responses handled via BadRequestHandle model
- Timeout: 180 seconds for long-running operations
- Retry logic handled at adapter level

### Data Storage

#### Local Storage Mechanisms

1. **SharedPreferences**
   - User credentials and session data
   - Application settings and preferences
   - Configuration flags (comType, appType, etc.)

2. **File-Based Storage**
   - Photo captures: `context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)`
   - Documents: External storage with READ/WRITE permissions
   - File paths configuration: `xml/file_paths.xml` (FileProvider)

3. **In-Memory Storage**
   - **UserListSingelton** - Holds user list JSON string
   - Static variables in **IdfcMainActivity** for session context
   - RecyclerView adapter lists

### Data Models & Serialization

#### POJO Models (Serializable/Parcelable)
- Models implement `Serializable` for Bundle passing
- Gson handles JSON ↔ Object conversion
- No ORM (Room/SQLite) currently used

#### Error Handling Model
- **BadRequestHandle** - Maps API error responses

---

## Navigation Flow

### Fragment-Based Navigation

#### Primary Navigation Pattern
```
MainActivity 
    ↓
IdfcMainActivity (container)
    ↓
DashboardFragment (hub)
    ├→ AsmRetAssignFragment/ListFragment
    ├→ LeadListFragment
    │   ├→ BankListFragment
    │   ├→ DeliveryTrackingFragment
    │   ├→ CaseEnquiryFragment
    │   └→ Various lead processing fragments
    ├→ KYC Flow
    │   ├→ AadharFragment
    │   ├→ PhotoUploadFragment
    │   ├→ UploadDocumentFragment
    │   └→ ApplicationApprovedFragment
    └→ Scanning Activities (MyScannerNew, MyScanner)
```

#### Fragment Replacement Utility
```java
ReplaceFragmentUtils.replaceFragment(
    fragment, 
    bundle, 
    (AppCompatActivity) activity
);
// Adds to BackStack for proper navigation
```

#### Bundle Data Passing
Uses **MyConstantKey** constants for safe key-value pairs:
```java
bundle.putString(MyConstantKey.BANK_ID, bankId);
bundle.putString(MyConstantKey.LEAD_ID, leadId);
bundle.putString(MyConstantKey.LATITUDE, latitude);
```

#### Back Navigation
- Back press callbacks via `OnBackPressedCallback`
- BackStack management through FragmentManager
- Custom back press handling in fragments

#### Dynamic Navigation Based on Job Type
- **LeadListAdapter** determines next fragment based on `jobType` and `jobSubType`
- Maps job types to appropriate processing fragments
- Context-aware navigation (Relipay vs Vidcom flows)

#### Activity-to-Fragment Communication
- Intent extras for initial data passing
- SharedPreferences for session data
- Singleton for user list state

---

## Build & Configuration

### Gradle Configuration

#### Root build.gradle
```gradle
plugins {
    alias(libs.plugins.android.application)
}
// Uses version catalog (libs.versions.toml) for dependency management
```

#### Module build.gradle Files

**App Module**:
```gradle
android {
    namespace 'com.service.idfc'
    compileSdk 34
    minSdk 21
    targetSdk 34
    versionCode 101
    versionName "1.0.1"
}
```

**idfcmodule (Library)**:
```gradle
android {
    id "com.android.library"  // Library, not application
    namespace 'com.service.idfcmodule'
    compileSdk 34
    minSdk 21
}
```

#### Version Catalog (gradle/libs.versions.toml)
Centralized dependency management:
```toml
[versions]
agp = "8.5.1"
appcompat = "1.7.1"
retrofit = "2.9.0"
gson = "2.8.6"
...

[libraries]
retrofit = { module = "com.squareup.retrofit2:retrofit", version.ref = "retrofit" }
...

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
```

### ProGuard/R8 Configuration

#### App Module (app/proguard-rules.pro)
- Basic ProGuard rules (mostly defaults)
- Debug signing config enabled for release builds

#### idfcmodule (idfcmodule/proguard-rules.pro)
```properties
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.content.ContentProvider
-keep class com.service.idfcmodule.models.**{*;}    # Keep all models
-keep class com.service.idfcmodule.utils.**{*;}     # Keep all utilities

-dontpreverify
-dontoptimize
-repackageclasses 'com.service.idfc'
-allowaccessmodification
-optimizations !code/simplification/arithmetic,!field
-keepattributes *Annotation*
-useuniqueclassmembernames
-ignorewarnings
```

### Build Types

#### Debug Build
- Default configuration
- No minification (minifyEnabled = false)

#### Release Build
```gradle
buildTypes {
    release {
        minifyEnabled true  # Enable R8 in idfcmodule
        proguardFiles getDefaultProguardFile('proguard-android.txt'), 'proguard-rules.pro'
        signingConfig signingConfigs.debug  // Should be replaced with release signing config
    }
}
```

### AndroidManifest Configuration

#### App Module (app/src/main/AndroidManifest.xml)
- Main launcher activity: **MainActivity**
- FileProvider for file access (URI: com.service.idfc)
- Portrait orientation locked

#### idfcmodule (idfcmodule/src/main/AndroidManifest.xml)
- Multiple activities (IdfcMainActivity, MyScannerNew, MyScanner)
- Permissions for: INTERNET, CAMERA, GPS, FILE_STORAGE
- Services: AddressFetcherService
- FileProvider shared (URI: com.service.idfc)
- `android:usesCleartextTraffic="true"` (allowing HTTP in development)

### Permissions Declared

```xml
<!-- Network -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<!-- Storage -->
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />

<!-- Camera -->
<uses-permission android:name="android.permission.CAMERA" />
<uses-feature android:name="android.hardware.camera" android:required="true" />

<!-- Location -->
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
```

### File Provider Configuration
```xml
<provider android:name="androidx.core.content.FileProvider"
          android:authorities="com.service.idfc"
          android:exported="false"
          android:grantUriPermissions="true">
    <meta-data android:name="android.support.FILE_PROVIDER_PATHS"
               android:resource="@xml/file_paths" />
</provider>
```

### Gradle Properties
```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
android.enableJetifier=true
android.requestLegacyExternalStorage=true
```

---

## Issues & Improvements

### 🔴 Critical Issues

#### 1. **Cleartext Traffic Enabled (Security Risk)**
```xml
android:usesCleartextTraffic="true"  <!-- PRODUCTION RISK -->
```
**Impact**: Allows unencrypted HTTP communication  
**Fix**: Use HTTPS only in production; configure network_security_config.xml for selective cleartext domains

#### 2. **Hardcoded Base URL with Comments**
```java
private final String BASE_URL = "https://projects.ciphersquare.in/dsb/api/";  // UAT
// private final String BASE_URL = "https://dsb.relipay.in/api/";  // LIVE
```
**Impact**: Easy to switch environments by mistake  
**Fix**: Use BuildConfig or BuildVariants for environment-specific URLs

#### 3. **Hardcoded Credentials & Session Data**
```java
public static String comType = "", appType = "", retailerId = "", etc.
```
**Impact**: Static variables leak memory, not cleared on logout  
**Fix**: Use Context or ViewModel for lifecycle-aware data; implement proper session management

#### 4. **Debug Signing Config in Release Build**
```gradle
release {
    signingConfig signingConfigs.debug  // Should be release keystore
}
```
**Impact**: Production APK signed with debug key  
**Fix**: Create and configure release signing config

### 🟡 Major Issues

#### 5. **No Database Layer (Room/SQLite)**
**Impact**: Offline capabilities limited; data fetched on every app launch  
**Fix**: Implement Room for local caching; enable offline functionality

#### 6. **Singleton Anti-Pattern Overuse**
```java
UserListSingelton.userListStr  // Simple but rigid
```
**Impact**: Poor testability, memory leaks, tight coupling  
**Fix**: Use Dependency Injection (Dagger/Hilt), ViewModel, or singleton scope managers

#### 7. **No Proper Error Handling**
```java
// Catch-all handlers with generic Toast messages
} catch (Exception e) {
    e.printStackTrace();
}
```
**Impact**: Silent failures; difficult debugging; poor UX  
**Fix**: Implement custom exceptions, error callbacks, and user-friendly error messages

#### 8. **Large Fragment Classes (1000+ lines)**
**LeadListFragment**: 1394 lines - violates Single Responsibility Principle  
**Fix**: Extract logic into ViewModels, separate concerns (filtering, sorting, etc.)

#### 9. **No Lifecycle Management**
**Impact**: Memory leaks from long-running operations; improper resource cleanup  
**Fix**: Use ViewModel, LiveData, and proper lifecycle observers

#### 10. **Multiple Fragment Implementations for Similar Functionality**
- DeliveredChequeUploadFragmentNew, New2, New3
- DeliveredDocumentUploadFragment, New

**Impact**: Code duplication; maintenance burden  
**Fix**: Consolidate into single parameterized fragment; use factory pattern

### 🟠 Moderate Issues

#### 11. **No Architecture Enforcement**
- Models, Views, and Presentation logic mixed in fragments
- Network calls directly in adapters

**Fix**: Implement MVVM with LiveData/Flow; separate data layer

#### 12. **Limited Logging & Analytics**
- No structured logging
- No crash reporting (Crashlytics)

**Fix**: Integrate Timber for logging; Firebase Crashlytics for crash reporting

#### 13. **No Unit Testing**
- Only basic JUnit/Espresso dependencies declared
- No test coverage

**Fix**: Add unit tests for ViewModels, utilities, and network layer

#### 14. **Permission Handling** (Android 6.0+)
- Runtime permissions declared but not fully implemented
- Camera/Location permission requests may not be handled consistently

**Fix**: Use Permission abstraction library or ensure consistent runtime permission requests

#### 15. **No Version Control for Secrets**
- Base URLs and sensitive configs in source
- No .env or secure configuration management

**Fix**: Use BuildVariant secrets or secure configuration tools

### 🟢 Minor Issues & Improvements

#### 16. **Improve Code Organization**
- Move static variables from IdfcMainActivity to dedicated config/session manager
- Consolidate repeated adapter logic into base adapter class

#### 17. **Add Documentation**
- Add JavaDoc comments to public classes/methods
- Create architecture diagrams
- Document API endpoints

#### 18. **Optimize Dependencies**
- Remove unused libraries (Glide 4.12.0 seems unused; Picasso is primary)
- Consider single image loading library

#### 19. **Improve Fragment Backstack**
- Implement custom FragmentBackStack for better control
- Handle deep linking scenarios

#### 20. **Add Retry Logic**
- Network requests should have exponential backoff
- Implement Polly or similar pattern

---

## Agent Guidelines

### Coding Standards

#### Language & Version
- **Java Version**: 1.8 (use lambdas, streams, functional interfaces)
- **Android Min SDK**: 21 (API 5.0+) - compatibility considerations required
- **Code Style**: Google Java Style Guide

#### Naming Conventions

##### Class Names
```java
// Activities
public class MainActivity extends AppCompatActivity { }
public class IdfcMainActivity extends AppCompatActivity { }

// Fragments
public class DashboardFragment extends Fragment { }
public class LeadListFragment extends Fragment { }

// Adapters
public class LeadListAdapter extends RecyclerView.Adapter<LeadListAdapter.ViewHolder> { }

// Models (POJOs)
public class LeadModel { }
public class UserModel { }

// Utilities
public class NetworkUtils { }
public class GPSTracker extends Service { }

// Interfaces/Callbacks
public interface LeadItemClicked { }
```

##### Method Names
```java
// Getters/Setters
public String getLeadId() { }
public void setLeadId(String leadId) { }

// Actions
public void showErrorDialog(String message) { }
public void requestLocationUpdates() { }

// Queries/Checks
public boolean isNetworkAvailable() { }
public boolean canGetLocation() { }

// Lifecycle
public void onLocationChanged(Location location) { }
```

##### Variable Names
```java
// Private fields
private String userListStr;
private LocationManager locationManager;
private GPSTracker gpsTracker;

// Constants (UPPERCASE_WITH_UNDERSCORE)
public static final String BASE_URL = "https://...";
public static final int TIMEOUT_SECONDS = 180;
public static final String LEAD_ID = "leadId";

// Local variables (camelCase)
String bankId = "BANK001";
int timeout = 60;
List<LeadModel> leadList = new ArrayList<>();
```

### File Structure Rules

#### Project Layout
```
idfcmodule/src/main/
├── java/com/service/idfcmodule/
│   ├── [Activity/Fragment package].java
│   ├── adaptors/           # RecyclerView adapters
│   ├── fragments/          # Fragment implementations
│   ├── lead/               # Lead-specific fragments & activities
│   ├── models/             # Data models (POJOs)
│   ├── myinterface/        # Callback interfaces
│   ├── retailerkyc/        # KYC flow fragments
│   ├── utils/              # Utility classes & services
│   └── web_services/       # Retrofit API layer
└── res/
    ├── layout/             # XML layouts (fragment_*.xml, activity_*.xml, *_item.xml)
    ├── values/             # Strings, colors, styles, dimens
    ├── drawable/           # Vector & raster drawables
    ├── anim/               # Animation definitions
    ├── xml/                # Configuration (file_paths.xml, network_security_config.xml)
    └── mipmap-*/           # App icons
```

#### File Naming Conventions
```
Activities:          MainActivity.java
Fragments:          DashboardFragment.java
Adapters:           LeadListAdapter.java
Models:             LeadModel.java
Interfaces:         LeadItemClicked.java
Services:           AddressFetcherService.java
Utilities:          NetworkUtils.java

Layouts:
  - Activities:     activity_main.xml
  - Fragments:      fragment_dashboard.xml
  - List items:     lead_list_item.xml
  - Dialogs:        dialog_error.xml

Resources:
  - Strings:        strings.xml
  - Colors:         colors.xml
  - Styles:         styles.xml
  - Drawables:      drawable_name.xml
  - Animations:     slide_in_left.xml
```

### Best Practices for Development

#### 1. **Architecture & Design**
- Use Fragment over Activity for screen content
- Implement ViewModel for business logic and state management
- Separate concerns: Model (data), View (UI), Presenter (logic)
- Use interfaces for loose coupling and testability

#### 2. **Fragment & Activity Management**
```java
// ✅ Good: Using FragmentManager with transactions
FragmentManager fm = getSupportFragmentManager();
FragmentTransaction ft = fm.beginTransaction();
ft.replace(R.id.container, new DashboardFragment());
ft.addToBackStack(null);
ft.commit();

// ❌ Avoid: Mixing static instance references
```

#### 3. **Network Communication**
```java
// ✅ Good: Using Retrofit with proper error handling
RetrofitClient.getInstance().getApi().saveAgent(...)
    .enqueue(new Callback<JsonObject>() {
        @Override
        public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
            if (response.isSuccessful()) {
                // Handle success
                JsonObject result = response.body();
            } else {
                handleError(response.code());
            }
        }
        
        @Override
        public void onFailure(Call<JsonObject> call, Throwable t) {
            handleException(t);
        }
    });

// ❌ Avoid: Ignoring errors, using global exception handlers
```

#### 4. **Data Binding & View Management**
```java
// ✅ Good: Using ViewBinding
public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle saved) {
        binding = FragmentDashboardBinding.inflate(inflater);
        return binding.getRoot();
    }
}

// ❌ Avoid: findViewById() calls throughout code
```

#### 5. **Resource Management & Lifecycle**
```java
// ✅ Good: Proper lifecycle handling
@Override
public void onDestroyView() {
    super.onDestroyView();
    binding = null;  // Release binding
    // Cancel pending requests
    // Remove listeners
}

// ❌ Avoid: Keeping references after activity destruction
```

#### 6. **Constants & Configuration**
```java
// ✅ Good: Centralized constants
public class MyConstantKey {
    public static final String LEAD_ID = "leadId";
    public static final String BANK_ID = "bankId";
    public static final int TIMEOUT_SECONDS = 180;
}

// ❌ Avoid: Hardcoded strings scattered throughout code
```

#### 7. **Error Handling & User Feedback**
```java
// ✅ Good: Specific error handling with user feedback
try {
    Location location = getLocation();
    if (location == null) {
        showErrorDialog("Unable to get location. Please enable GPS.");
        return;
    }
} catch (SecurityException e) {
    showErrorDialog("Location permission denied.");
} catch (Exception e) {
    Log.e(TAG, "Unexpected error", e);
    showErrorDialog("An error occurred. Please try again.");
}

// ❌ Avoid: Silent failures or generic errors
```

#### 8. **Permissions Handling (Android 6.0+)**
```java
// ✅ Good: Runtime permission requests
if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        != PackageManager.PERMISSION_GRANTED) {
    ActivityCompat.requestPermissions(activity, 
        new String[]{Manifest.permission.CAMERA}, 
        CAMERA_PERMISSION_REQUEST_CODE);
} else {
    openCamera();
}

// ❌ Avoid: Assuming permissions are granted
```

#### 9. **String & Localization**
```java
// ✅ Good: Use string resources
String message = getString(R.string.error_network_unavailable);
Toast.makeText(context, message, Toast.LENGTH_SHORT).show();

// ❌ Avoid: Hardcoded English strings
Toast.makeText(context, "Network unavailable", Toast.LENGTH_SHORT).show();
```

#### 10. **Logging & Debugging**
```java
// ✅ Good: Structured logging (use Timber library)
Log.d(TAG, "Lead loaded: " + leadId);
Log.e(TAG, "API error occurred", exception);

// ❌ Avoid: Exception printStackTrace() or console.log equivalents
e.printStackTrace();
```

### Recommended Libraries & Patterns

#### Suggested Additions
1. **ViewModel & LiveData**
   ```gradle
   implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.x.x'
   implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.x.x'
   ```

2. **Dependency Injection (Hilt)**
   ```gradle
   implementation 'com.google.dagger:hilt-android:2.x.x'
   ```

3. **Structured Logging (Timber)**
   ```gradle
   implementation 'com.jakewharton.timber:timber:5.x.x'
   ```

4. **Crash Reporting (Firebase Crashlytics)**
   ```gradle
   implementation 'com.google.firebase:firebase-crashlytics:18.x.x'
   ```

5. **Room Database** (for offline data)
   ```gradle
   implementation 'androidx.room:room-runtime:2.x.x'
   annotationProcessor 'androidx.room:room-compiler:2.x.x'
   ```

### Common Pitfalls to Avoid

1. ❌ Creating fragments with non-default constructors
   ```java
   // Wrong: Fragment(String data) { }
   // Right: Use bundle + setArguments()
   ```

2. ❌ Performing network requests on main thread
   ```java
   // Wrong: direct API call in onCreate()
   // Right: Use callbacks, LiveData, or coroutines
   ```

3. ❌ Not handling configuration changes (rotation)
   ```java
   // Wrong: Data lost on screen rotation
   // Right: Use ViewModel to survive configuration changes
   ```

4. ❌ Memory leaks from listener retention
   ```java
   // Wrong: registering listeners without unregistering
   // Right: Always unregister in onDestroy/onDestroyView
   ```

5. ❌ Not checking for null responses
   ```java
   // Wrong: JsonObject result = response.body();
   //        result.get("data"); // NPE risk
   // Right: if (response.isSuccessful() && response.body() != null)
   ```

6. ❌ Ignoring exceptions
   ```java
   // Wrong: try { } catch (Exception e) { }
   // Right: Handle specific exceptions, log properly
   ```

### Testing Guidelines

#### Unit Testing
- Test ViewModels for business logic
- Test utility classes (NetworkUtils, ConverterUtils)
- Mock network layer with Mockito

#### Integration Testing
- Use Espresso for UI testing
- Test fragment transactions and navigation
- Verify API communication

#### Manual Testing Checklist
- [ ] Test all network endpoints (success & failure)
- [ ] Test offline scenarios
- [ ] Test permission denials
- [ ] Test back press behavior
- [ ] Test screen rotation (configuration changes)
- [ ] Test on minimum SDK version (Android 5.0)
- [ ] Test on multiple screen sizes
- [ ] Verify logs don't expose sensitive data

---

## Summary & Next Steps

### Project Maturity Level: **BETA** ⚠️

This application is functional but requires architectural improvements and security hardening before production release.

### Priority Improvements (Roadmap)
1. **Security**: Remove cleartext traffic, implement proper signing config
2. **Architecture**: Migrate to MVVM with ViewModel & LiveData
3. **Database**: Implement Room for offline capability
4. **Testing**: Add unit and integration tests
5. **Code Quality**: Reduce fragment sizes, consolidate duplicated code
6. **Error Handling**: Implement comprehensive error tracking and reporting
7. **Dependency Injection**: Add Hilt for better testability and modularity

### Conclusion
The IDFC application demonstrates a functional Android implementation with networking, fragments, and modular architecture. However, following the guidelines in this document will significantly improve code quality, maintainability, security, and testability for long-term sustainability.

---

**Document Version**: 1.0  
**Last Updated**: April 2026  
**Maintained By**: Development Team  
**Next Review**: Quarterly or upon major architecture changes

