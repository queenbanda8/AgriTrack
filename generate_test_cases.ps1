$path = "C:\Users\HP\AndroidStudioProjects\MyApplication3\Mobile_App_Test_Cases.docx"

$html = @"
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Mobile App Test Cases - AgriTrack</title>
<style>
body { font-family: Calibri, sans-serif; margin: 40px; color: #222; line-height: 1.4; }
h1 { color: #1B5E20; border-bottom: 2px solid #2E7D32; padding-bottom: 8px; font-size: 20pt; }
h2 { color: #2E7D32; margin-top: 25px; font-size: 16pt; }
h3 { color: #33691E; font-size: 13pt; margin-top: 20px; }
table { width: 100%; border-collapse: collapse; margin-top: 10px; margin-bottom: 20px; }
th, td { border: 1px solid #B0BEC5; padding: 8px 12px; text-align: left; font-size: 11pt; vertical-align: top; }
th { background-color: #E8F5E9; color: #1B5E20; font-weight: bold; }
.label { font-weight: bold; color: #2E7D32; width: 30%; }
.tc-box { background: #F9FBE7; border: 1px solid #C8E6C9; padding: 15px; margin-bottom: 20px; border-radius: 6px; }
.tc-title { font-size: 12pt; font-weight: bold; color: #1B5E20; margin-bottom: 10px; border-bottom: 1px solid #C8E6C9; padding-bottom: 5px; }
ol { margin: 0; padding-left: 20px; }
li { margin-bottom: 4px; }
</style>
</head>
<body>
<h1>AGRITRACK — FARM RECORD AND PROFIT MANAGEMENT SYSTEM</h1>
<h2>Mobile Application Test Design Documentation</h2>

<h3>Project Information</h3>
<table>
<tr><td class="label">Student Name</td><td>Queen Banda</td></tr>
<tr><td class="label">Student ID</td><td>Bed-com-37-22</td></tr>
<tr><td class="label">Application Name</td><td>AgriTrack – Farm Record and Profit Management System</td></tr>
<tr><td class="label">Target Platform</td><td>Android (Kotlin & Jetpack Compose)</td></tr>
<tr><td class="label">Submission Date</td><td>23/OCT/2026</td></tr>
<tr><td class="label">Template Version</td><td>v1.0 (Confirmed)</td></tr>
</table>

<h2>Feature-to-Test-Case Traceability Table</h2>
<table>
<tr><th>Feature Module</th><th>Feature Name</th><th>Test Case IDs</th></tr>
<tr><td>Authentication</td><td>Registration & Phone Validation</td><td>AUTH_REG_001, AUTH_REG_002, AUTH_REG_003, AUTH_REG_004</td></tr>
<tr><td>Authentication</td><td>Login & Session Management</td><td>AUTH_LOG_001, AUTH_LOG_002</td></tr>
<tr><td>Farming Seasons</td><td>Season Creation & Management</td><td>SEASON_CRT_001, SEASON_CRT_002, SEASON_RET_001</td></tr>
<tr><td>Dashboard</td><td>Financial & Production Summary</td><td>DASH_HOME_001</td></tr>
<tr><td>Farming Activities</td><td>Crop-Specific Activities</td><td>ACT_REC_001, ACT_REC_002</td></tr>
<tr><td>Farm Expenses</td><td>Category-Specific Expense Forms</td><td>EXP_LAND_001, EXP_GEN_001, EXP_DEL_001</td></tr>
<tr><td>Harvest Recording</td><td>Harvest Quantity & Units</td><td>HARV_REC_001, HARV_REC_002, HARV_DEL_001</td></tr>
<tr><td>Crop Sales</td><td>Sales Income & Stock Validation</td><td>SALE_REC_001, SALE_REC_002, SALE_DEL_001</td></tr>
<tr><td>Reports</td><td>Profit/Loss Reports & Navigation</td><td>REP_VIEW_001, REP_NAV_001</td></tr>
<tr><td>Profile & Settings</td><td>User Profile & App Settings</td><td>PROF_SET_001, SET_NOTIF_001</td></tr>
</table>

<h2>Test Cases (Design-Only Submission)</h2>

<!-- AUTH_REG_001 -->
<div class="tc-box">
<div class="tc-title">AUTH_REG_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that registering with a valid Malawian phone number and matching passwords creates the account successfully.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>App installed, user on Welcome screen navigating to Register screen.</td></tr>
<tr><td class="label">Test Data</td><td>Full Name: Chikondi Phiri<br>Phone: 0991234567<br>Email: chikondi@agritrack.mw<br>Password: Password123<br>Confirm Password: Password123</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Enter "Chikondi Phiri" into Full Name field.</li>
<li>Enter "0991234567" into Phone Number field.</li>
<li>Enter "chikondi@agritrack.mw" into Email Address field.</li>
<li>Enter "Password123" into Password field.</li>
<li>Enter "Password123" into Confirm Password field.</li>
<li>Tap the "Create Account" button.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Account is registered successfully after simulated authentication loading state, profile data is stored, and app transitions to the main application flow.</td></tr>
<tr><td class="label">Post-conditions</td><td>User profile is saved; app proceeds to season creation/dashboard.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- AUTH_REG_002 -->
<div class="tc-box">
<div class="tc-title">AUTH_REG_002 [Negative | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that registering with an invalid or incomplete Malawian phone number rejects registration with an error message.</td></tr>
<tr><td class="label">Test Type</td><td>Negative</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Register screen.</td></tr>
<tr><td class="label">Test Data</td><td>Full Name: Chikondi Phiri<br>Phone: 12345<br>Password: Password123<br>Confirm Password: Password123</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Enter "Chikondi Phiri" into Full Name field.</li>
<li>Enter "12345" into Phone Number field.</li>
<li>Enter "Password123" into Password and Confirm Password fields.</li>
<li>Tap the "Create Account" button.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Registration is blocked, and an error message appears: "Please enter a valid 10-digit Malawian mobile number (Airtel: 098/099, TNM: 088/089)."</td></tr>
<tr><td class="label">Post-conditions</td><td>User remains on registration screen without submitting.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- AUTH_REG_003 -->
<div class="tc-box">
<div class="tc-title">AUTH_REG_003 [Negative | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that registering when passwords do not match displays "Passwords do not match." error message.</td></tr>
<tr><td class="label">Test Type</td><td>Negative</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Register screen.</td></tr>
<tr><td class="label">Test Data</td><td>Full Name: Chikondi Phiri<br>Phone: 0881234567<br>Password: Password123<br>Confirm Password: DifferentPassword</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Enter valid name and Malawian phone number.</li>
<li>Enter "Password123" into Password field.</li>
<li>Enter "DifferentPassword" into Confirm Password field.</li>
<li>Tap "Create Account".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Registration is blocked with error message: "Passwords do not match."</td></tr>
<tr><td class="label">Post-conditions</td><td>User remains on registration screen.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- AUTH_REG_004 -->
<div class="tc-box">
<div class="tc-title">AUTH_REG_004 [Boundary | Medium Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that registering with blank required fields displays an error message prompting completion.</td></tr>
<tr><td class="label">Test Type</td><td>Boundary</td></tr>
<tr><td class="label">Priority</td><td>Medium</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Register screen.</td></tr>
<tr><td class="label">Test Data</td><td>None (all fields blank)</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Leave all input fields empty.</li>
<li>Tap "Create Account".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Error message appears: "Please fill in all required fields."</td></tr>
<tr><td class="label">Post-conditions</td><td>User remains on registration screen.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- AUTH_LOG_001 -->
<div class="tc-box">
<div class="tc-title">AUTH_LOG_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that logging in with valid credentials successfully opens the main application dashboard.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>Registered account exists.</td></tr>
<tr><td class="label">Test Data</td><td>Identifier: 0991234567<br>Password: Password123</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Enter "0991234567" into Phone Number or Email field.</li>
<li>Enter "Password123" into Password field.</li>
<li>Tap "Login".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Login succeeds after loading indicator, navigating to the main dashboard.</td></tr>
<tr><td class="label">Post-conditions</td><td>User authenticated and dashboard loaded.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- AUTH_LOG_002 -->
<div class="tc-box">
<div class="tc-title">AUTH_LOG_002 [Negative | Medium Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that logging in with blank credentials shows an error message.</td></tr>
<tr><td class="label">Test Type</td><td>Negative</td></tr>
<tr><td class="label">Priority</td><td>Medium</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Login screen.</td></tr>
<tr><td class="label">Test Data</td><td>None (blank fields)</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Leave identifier and password blank.</li>
<li>Tap "Login".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Error message appears: "Please enter your phone/email and password."</td></tr>
<tr><td class="label">Post-conditions</td><td>User remains on login screen.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- SEASON_CRT_001 -->
<div class="tc-box">
<div class="tc-title">SEASON_CRT_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that creating a new farming season with valid farm name, size, location, and crop type saves and opens the season dashboard.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>Authenticated user with no active season (first-time flow) or accessing Create Season from Seasons tab.</td></tr>
<tr><td class="label">Test Data</td><td>Season Name: 2026/2027 Season<br>Farm Name: Lilongwe Plot<br>Location: Lilongwe<br>Farm Size: 3.5<br>Crop Type: Maize</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Navigate to Create Farming Season.</li>
<li>Enter season name, farm name, and location.</li>
<li>Enter "3.5" for farm size in hectares.</li>
<li>Select "Maize" crop type.</li>
<li>Tap "Create Season".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Season is created successfully and set as current season, displaying on the dashboard.</td></tr>
<tr><td class="label">Post-conditions</td><td>Season is stored in ViewModel and active.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- SEASON_CRT_002 -->
<div class="tc-box">
<div class="tc-title">SEASON_CRT_002 [Negative | Medium Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that creating a season with missing required fields or invalid farm size shows an error message.</td></tr>
<tr><td class="label">Test Type</td><td>Negative</td></tr>
<tr><td class="label">Priority</td><td>Medium</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Create Season screen.</td></tr>
<tr><td class="label">Test Data</td><td>Season Name: "", Farm Name: "", Size: "invalid"</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Leave season name and farm name blank.</li>
<li>Enter "invalid" into farm size field.</li>
<li>Tap "Create Season".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Error message appears: "Please enter valid season details and farm size."</td></tr>
<tr><td class="label">Post-conditions</td><td>User remains on creation screen.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- SEASON_RET_001 -->
<div class="tc-box">
<div class="tc-title">SEASON_RET_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that a returning user logging in loads existing seasons and displays the current active season correctly without duplication.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>User has previously created seasons.</td></tr>
<tr><td class="label">Test Data</td><td>Existing user credentials.</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Log into the application.</li>
<li>Navigate to Home Dashboard and Seasons tab.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Previously saved seasons load correctly; current season is displayed prominently without creating duplicate default seasons.</td></tr>
<tr><td class="label">Post-conditions</td><td>Seasons list reflects saved user data.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- DASH_HOME_001 -->
<div class="tc-box">
<div class="tc-title">DASH_HOME_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that the Home Dashboard correctly displays real-time financial summaries (Total Cost, Total Income, Profit/Loss) and production totals.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>User logged in with active season containing expenses and sales.</td></tr>
<tr><td class="label">Test Data</td><td>Pre-populated season records.</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Open the Home Dashboard.</li>
<li>Review the Financial Summary card and Production summary.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Total Cost, Total Income, Net Profit/Loss, Total Harvest, and Quantity Sold reflect exact calculated sums from saved records.</td></tr>
<tr><td class="label">Post-conditions</td><td>Dashboard metrics match underlying data.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- ACT_REC_001 -->
<div class="tc-box">
<div class="tc-title">ACT_REC_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that recording a crop-specific farming activity saves the activity and displays it in chronological order.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>User viewing season activities.</td></tr>
<tr><td class="label">Test Data</td><td>Activity: "Planting", Date: "15 Nov 2026", Description: "Sowing maize seeds", Cost: "150000"</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Tap "+ Add Activity" or use Add modal.</li>
<li>Select crop-specific activity (e.g. Planting).</li>
<li>Enter date and description.</li>
<li>Enter activity cost in MWK.</li>
<li>Tap "Save Activity".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Activity is saved and displayed chronologically in the activities list.</td></tr>
<tr><td class="label">Post-conditions</td><td>Activity record added to season records.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- ACT_REC_002 -->
<div class="tc-box">
<div class="tc-title">ACT_REC_002 [Negative | Medium Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that recording an activity with missing date or description shows a validation error.</td></tr>
<tr><td class="label">Test Type</td><td>Negative</td></tr>
<tr><td class="label">Priority</td><td>Medium</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Add Activity screen.</td></tr>
<tr><td class="label">Test Data</td><td>Date: "", Description: ""</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Leave date and description fields blank.</li>
<li>Tap "Save Activity".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Error message appears: "Please enter date and description."</td></tr>
<tr><td class="label">Post-conditions</td><td>User remains on activity entry screen.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- EXP_LAND_001 -->
<div class="tc-box">
<div class="tc-title">EXP_LAND_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that recording a Land Preparation expense calculates the total as number of workers multiplied by price per person without bag inputs.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Add Expense screen.</td></tr>
<tr><td class="label">Test Data</td><td>Category: Land Preparation, Description: "Land clearing", Workers: "5", Price per person: "20000", Date: "10 Nov 2026"</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Select "Land Preparation" category.</li>
<li>Enter description.</li>
<li>Enter 5 workers and 20,000 MWK per person.</li>
<li>Verify preview calculation equals 100,000 MWK.</li>
<li>Tap "Save Expense".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Expense is saved with calculated total of 100,000 MWK; bag fields are omitted for Land Preparation.</td></tr>
<tr><td class="label">Post-conditions</td><td>Land preparation expense added to season expenses.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- EXP_GEN_001 -->
<div class="tc-box">
<div class="tc-title">EXP_GEN_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that recording a Fertilizer or Seeds expense with quantity, unit, and amount saves successfully and updates season totals.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Add Expense screen.</td></tr>
<tr><td class="label">Test Data</td><td>Category: Fertilizer, Description: "Compound D", Quantity: "4", Unit: "Bags", Amount: "100000", Date: "12 Nov 2026"</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Select "Fertilizer" category.</li>
<li>Enter description, quantity (4), unit (Bags), and total amount (100,000 MWK).</li>
<li>Tap "Save Expense".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Expense is saved successfully and total season expenses increase by 100,000 MWK.</td></tr>
<tr><td class="label">Post-conditions</td><td>Expense recorded and totals updated.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- EXP_DEL_001 -->
<div class="tc-box">
<div class="tc-title">EXP_DEL_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that deleting an expense record removes it from history and immediately recalculates total season cost.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>Season has existing expenses.</td></tr>
<tr><td class="label">Test Data</td><td>Target expense record ID.</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Navigate to Farm Expenses list.</li>
<li>Tap the Delete icon on an expense record.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Expense is removed from the list, and Total Cost and Profit/Loss recalculate immediately.</td></tr>
<tr><td class="label">Post-conditions</td><td>Expense deleted from ViewModel.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- HARV_REC_001 -->
<div class="tc-box">
<div class="tc-title">HARV_REC_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that recording a harvest in bags calculates total kilograms correctly based on average bag weight and updates harvest summaries.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Record Harvest screen.</td></tr>
<tr><td class="label">Test Data</td><td>Crop: "Maize", Date: "20 April 2027", Unit: Bags, Bags count: "10", Avg weight per bag: "50"</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Select "Bags" measurement unit.</li>
<li>Enter 10 bags with 50 kg average weight.</li>
<li>Verify calculated preview shows 500 kg.</li>
<li>Tap "Save Harvest".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Harvest is saved successfully with total quantity of 500 kg and 10 bags, updating total season harvest summary.</td></tr>
<tr><td class="label">Post-conditions</td><td>Harvest record saved.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- HARV_REC_002 -->
<div class="tc-box">
<div class="tc-title">HARV_REC_002 [Positive | Medium Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that recording a harvest directly in kilograms saves successfully with correct units.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>Medium</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Record Harvest screen.</td></tr>
<tr><td class="label">Test Data</td><td>Crop: "Maize", Date: "22 April 2027", Unit: kg, Quantity: "300"</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Select "Kilograms (kg)" measurement unit.</li>
<li>Enter 300 kg.</li>
<li>Tap "Save Harvest".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Harvest is saved successfully as 300 kg.</td></tr>
<tr><td class="label">Post-conditions</td><td>Harvest record saved.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- HARV_DEL_001 -->
<div class="tc-box">
<div class="tc-title">HARV_DEL_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that deleting a harvest record updates the total season harvest quantity immediately.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>Season has recorded harvests.</td></tr>
<tr><td class="label">Test Data</td><td>Target harvest record ID.</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Navigate to Harvest Records.</li>
<li>Tap Delete on a harvest entry.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Harvest entry is deleted, and Total Harvest quantity updates immediately.</td></tr>
<tr><td class="label">Post-conditions</td><td>Harvest removed from records.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- SALE_REC_001 -->
<div class="tc-box">
<div class="tc-title">SALE_REC_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that recording a crop sale calculates total income automatically as quantity sold multiplied by price per unit.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Record Sale screen with available harvest stock.</td></tr>
<tr><td class="label">Test Data</td><td>Date: "25 Apr 2027", Quantity: "200", Price per unit: "1200"</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Enter 200 kg quantity sold.</li>
<li>Enter 1,200 MWK per kg selling price.</li>
<li>Verify calculated preview shows 240,000 MWK.</li>
<li>Tap "Save Sale".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Sale is saved successfully and total season income increases by 240,000 MWK.</td></tr>
<tr><td class="label">Post-conditions</td><td>Sale recorded and income updated.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- SALE_REC_002 -->
<div class="tc-box">
<div class="tc-title">SALE_REC_002 [Negative | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that recording a sale with quantity exceeding remaining unsold harvest stock displays a stock warning.</td></tr>
<tr><td class="label">Test Type</td><td>Negative</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>Season has remaining harvest stock.</td></tr>
<tr><td class="label">Test Data</td><td>Quantity: "10000", Price: "1200"</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Enter quantity exceeding available stock.</li>
<li>Tap "Save Sale".</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Warning message appears: "Quantity exceeds available remaining harvest! Click Save Sale again to confirm."</td></tr>
<tr><td class="label">Post-conditions</td><td>User alerted to stock discrepancy.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- SALE_DEL_001 -->
<div class="tc-box">
<div class="tc-title">SALE_DEL_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that deleting a sale record updates total season income and net profit/loss immediately.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>Season has recorded sales.</td></tr>
<tr><td class="label">Test Data</td><td>Target sale record ID.</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Navigate to Crop Sales list.</li>
<li>Tap Delete on a sale entry.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Sale entry is deleted, and Total Income and Net Profit/Loss recalculate immediately.</td></tr>
<tr><td class="label">Post-conditions</td><td>Sale removed from records.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- REP_VIEW_001 -->
<div class="tc-box">
<div class="tc-title">REP_VIEW_001 [Positive | High Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that the Reports screen accurately displays total expenses, category breakdown, total harvest, total sold, total income, and net profit or loss in MWK.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>High</td></tr>
<tr><td class="label">Prerequisites</td><td>Season has recorded expenses, harvest, and sales.</td></tr>
<tr><td class="label">Test Data</td><td>Season financial and production records.</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Navigate to Reports screen.</li>
<li>Inspect financial summary, expense breakdown, and production summary cards.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>All figures match mathematical formulas (Cost = sum of expenses; Income = sum of sales; Profit = Income - Cost) displayed in MWK.</td></tr>
<tr><td class="label">Post-conditions</td><td>Reports match underlying data.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- REP_NAV_001 -->
<div class="tc-box">
<div class="tc-title">REP_NAV_001 [Positive | Medium Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that tapping the Back to Dashboard action on the Reports screen navigates back to the main dashboard successfully.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>Medium</td></tr>
<tr><td class="label">Prerequisites</td><td>User viewing Reports screen as a subroute.</td></tr>
<tr><td class="label">Test Data</td><td>None</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Tap the Back arrow in the TopAppBar of the Reports screen.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>App navigates back to the previous screen or dashboard smoothly.</td></tr>
<tr><td class="label">Post-conditions</td><td>User returns to dashboard.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- PROF_SET_001 -->
<div class="tc-box">
<div class="tc-title">PROF_SET_001 [Positive | Low Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that updating profile information persists successfully across screens.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>Low</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Profile screen.</td></tr>
<tr><td class="label">Test Data</td><td>Updated name or phone.</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Navigate to Profile.</li>
<li>Review profile details.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>User profile information displays correctly.</td></tr>
<tr><td class="label">Post-conditions</td><td>Profile data intact.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

<!-- SET_NOTIF_001 -->
<div class="tc-box">
<div class="tc-title">SET_NOTIF_001 [Positive | Low Priority]</div>
<table>
<tr><td class="label">Description</td><td>Verify that toggling notification reminders in Settings updates the preference state.</td></tr>
<tr><td class="label">Test Type</td><td>Positive</td></tr>
<tr><td class="label">Priority</td><td>Low</td></tr>
<tr><td class="label">Prerequisites</td><td>User on Settings screen.</td></tr>
<tr><td class="label">Test Data</td><td>None</td></tr>
<tr><td class="label">Test Steps</td><td>
<ol>
<li>Navigate to Settings.</li>
<li>Toggle "Farming Reminders" switch.</li>
</ol>
</td></tr>
<tr><td class="label">Expected Result</td><td>Switch toggles successfully between enabled and disabled states.</td></tr>
<tr><td class="label">Post-conditions</td><td>Setting preference updated.</td></tr>
<tr><td class="label">Status</td><td></td></tr>
</table>
</div>

</body>
</html>
"@

[System.IO.File]::WriteAllText($path, $html, [System.Text.Encoding]::UTF8)
Write-Host "Successfully generated $path"
