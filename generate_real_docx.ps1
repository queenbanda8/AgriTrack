$docxPath = "C:\Users\HP\AndroidStudioProjects\MyApplication3\Mobile_App_Test_Cases.docx"
$tempDir = "C:\Users\HP\AndroidStudioProjects\MyApplication3\docx_temp"

if (Test-Path $tempDir) { Remove-Item -Recurse -Force $tempDir }
New-Item -ItemType Directory -Force -Path "$tempDir\_rels" | Out-Null
New-Item -ItemType Directory -Force -Path "$tempDir\word\_rels" | Out-Null

# 1. [Content_Types].xml
$contentTypes = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
'<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">' +
'<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>' +
'<Default Extension="xml" ContentType="application/xml"/>' +
'<Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>' +
'</Types>'
[System.IO.File]::WriteAllText("$tempDir\[Content_Types].xml", $contentTypes, [System.Text.Encoding]::UTF8)

# 2. _rels/.rels
$rels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
'<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">' +
'<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>' +
'</Relationships>'
[System.IO.File]::WriteAllText("$tempDir\_rels\.rels", $rels, [System.Text.Encoding]::UTF8)

# 3. word/_rels/document.xml.rels
$docRels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
'<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"/>'
[System.IO.File]::WriteAllText("$tempDir\word\_rels\document.xml.rels", $docRels, [System.Text.Encoding]::UTF8)

# 4. word/document.xml
[System.Text.StringBuilder]$sb = New-Object System.Text.StringBuilder
[void]$sb.Append('<?xml version="1.0" encoding="UTF-8" standalone="yes"?>')
[void]$sb.Append('<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">')
[void]$sb.Append('<w:body>')

function Add-Heading($text) {
    $esc = [System.Security.SecurityElement]::Escape($text)
    [void]$sb.Append("<w:p><w:pPr><w:pStyle w:val=""Heading1""/></w:pPr><w:r><w:rPr><w:b/><w:color w:val=""1B5E20""/><w:sz w:val=""32""/></w:rPr><w:t>$esc</w:t></w:r></w:p>")
}
function Add-SubHeading($text) {
    $esc = [System.Security.SecurityElement]::Escape($text)
    [void]$sb.Append("<w:p><w:pPr><w:pStyle w:val=""Heading2""/></w:pPr><w:r><w:rPr><w:b/><w:color w:val=""2E7D32""/><w:sz w:val=""26""/></w:rPr><w:t>$esc</w:t></w:r></w:p>")
}
function Add-Para($text, $bold=$false) {
    $esc = [System.Security.SecurityElement]::Escape($text)
    $bTag = if ($bold) { "<w:b/>" } else { "" }
    [void]$sb.Append("<w:p><w:r><w:rPr>$bTag<w:sz w:val=""22""/></w:rPr><w:t xml:space=""preserve"">$esc</w:t></w:r></w:p>")
}

Add-Heading "AGRITRACK - FARM RECORD AND PROFIT MANAGEMENT SYSTEM"
Add-SubHeading "Mobile Application Test Design Documentation"

Add-Para "Project Information", $true

# Project Info Table
[void]$sb.Append('<w:tbl><w:tblPr><w:tblBorders><w:top w:val="single" w:sz="6" w:space="0" w:color="2E7D32"/><w:left w:val="none"/><w:bottom w:val="single" w:sz="6" w:space="0" w:color="2E7D32"/><w:right w:val="none"/><w:insideH w:val="single" w:sz="4" w:space="0" w:color="E0E0E0"/><w:insideV w:val="none"/></w:tblBorders></w:tblPr>')
$projInfo = @(
    @("Student Name", "Queen Banda"),
    @("Student ID", "BED-COM-37-22"),
    @("Application Name", "AgriTrack - Farm Record and Profit Management System"),
    @("Target Platform", "Android (Kotlin & Jetpack Compose)"),
    @("Submission Date", "25/OCT/2026"),
    @("Template Version", "v1.0 (Confirmed)")
)
foreach ($row in $projInfo) {
    [void]$sb.Append("<w:tr><w:tc><w:tcPr><w:shd w:val=""clear"" w:color=""auto"" w:fill=""F1F8E9""/><w:tcW w:w=""2500"" w:type=""dxa""/></w:tcPr><w:p><w:r><w:rPr><w:b/><w:sz w:val=""20""/></w:rPr><w:t>$($row[0])</w:t></w:r></w:p></w:tc><w:tc><w:tcPr><w:shd w:val=""clear"" w:color=""auto"" w:fill=""FFFFFF""/><w:tcW w:w=""7000"" w:type=""dxa""/></w:tcPr><w:p><w:r><w:rPr><w:sz w:val=""20""/></w:rPr><w:t>$($row[1])</w:t></w:r></w:p></w:tc></w:tr>")
}
[void]$sb.Append('</w:tbl>')

Add-SubHeading "Feature-to-Test-Case Traceability Table"

# Traceability Table
[void]$sb.Append('<w:tbl><w:tblPr><w:tblBorders><w:top w:val="single" w:sz="6" w:space="0" w:color="1B5E20"/><w:left w:val="none"/><w:bottom w:val="single" w:sz="6" w:space="0" w:color="1B5E20"/><w:right w:val="none"/><w:insideH w:val="single" w:sz="4" w:space="0" w:color="E0E0E0"/><w:insideV w:val="none"/></w:tblBorders></w:tblPr>')
[void]$sb.Append('<w:tr><w:tc><w:tcPr><w:shd w:val=""clear"" w:color=""auto"" w:fill=""E8F5E9""/><w:tcW w:w=""3000"" w:type=""dxa""/></w:tcPr><w:p><w:r><w:rPr><w:b/><w:color w:val=""1B5E20""/><w:sz w:val=""20""/></w:rPr><w:t>Feature Module</w:t></w:r></w:p></w:tc><w:tc><w:tcPr><w:shd w:val=""clear"" w:color=""auto"" w:fill=""E8F5E9""/><w:tcW w:w=""6500"" w:type=""dxa""/></w:tcPr><w:p><w:r><w:rPr><w:b/><w:color w:val=""1B5E20""/><w:sz w:val=""20""/></w:rPr><w:t>Covered Test Case IDs</w:t></w:r></w:p></w:tc></w:tr>')

$traceRows = @(
    @("Authentication & Registration", "AUTH_REG_001, AUTH_REG_002, AUTH_REG_003, AUTH_REG_004"),
    @("Login & Session Handling", "AUTH_LOG_001, AUTH_LOG_002"),
    @("Farming Season Creation", "SEASON_CRT_001, SEASON_CRT_002"),
    @("Returning User Seasons", "SEASON_RET_001, SEASON_RET_002"),
    @("Home Dashboard", "DASH_HOME_001, DASH_HOME_002"),
    @("Farming Activities", "ACT_REC_001, ACT_REC_002"),
    @("Land Preparation Expenses", "EXP_LAND_001, EXP_LAND_002"),
    @("General Expenses", "EXP_GEN_001, EXP_GEN_002"),
    @("Expense Deletion", "EXP_DEL_001, EXP_DEL_002"),
    @("Harvest Recording", "HARV_REC_001, HARV_REC_002"),
    @("Harvest Deletion", "HARV_DEL_001, HARV_DEL_002"),
    @("Crop Sales Recording", "SALE_REC_001, SALE_REC_002"),
    @("Crop Sales Deletion", "SALE_DEL_001, SALE_DEL_002"),
    @("Financial Reports", "REP_VIEW_001, REP_VIEW_002"),
    @("Reports Navigation", "REP_NAV_001, REP_NAV_002"),
    @("Profile & Settings", "PROF_SET_001, PROF_SET_002, SET_NOTIF_001, SET_NOTIF_002")
)
foreach ($trow in $traceRows) {
    [void]$sb.Append("<w:tr><w:tc><w:tcPr><w:tcW w:w=""3000"" w:type=""dxa""/></w:tcPr><w:p><w:r><w:rPr><w:b/><w:sz w:val=""20""/></w:rPr><w:t>$($trow[0])</w:t></w:r></w:p></w:tc><w:tc><w:tcPr><w:tcW w:w=""6500"" w:type=""dxa""/></w:tcPr><w:p><w:r><w:rPr><w:sz w:val=""20""/></w:rPr><w:t>$($trow[1])</w:t></w:r></w:p></w:tc></w:tr>")
}
[void]$sb.Append('</w:tbl>')

Add-SubHeading "Complete Test Cases (Defined Tables Format - Design Only)"

$testCases = @(
    @{ Id="AUTH_REG_001"; Type="Positive"; Priority="High"; Desc="Verify that registering with a valid Malawian phone number and matching passwords creates the account successfully."; Data="Name: Chikondi Phiri, Phone: 0991234567, Pass: Password123"; Steps="1. Enter Name. 2. Enter Phone. 3. Enter Password. 4. Tap Create Account."; Expected="Account registered successfully, navigating to main app."; Post="Profile saved and navigated to main flow." },
    @{ Id="AUTH_REG_002"; Type="Negative"; Priority="High"; Desc="Verify that registering with an invalid or incomplete Malawian phone number rejects registration with an error message."; Data="Phone: 12345"; Steps="1. Enter invalid phone. 2. Tap Create Account."; Expected="Error displayed: Please enter a valid 10-digit Malawian mobile number."; Post="User remains on registration screen." },
    @{ Id="AUTH_REG_003"; Type="Negative"; Priority="High"; Desc="Verify that registering when passwords do not match displays Passwords do not match error message."; Data="Pass: Password123, Confirm: Other"; Steps="1. Enter mismatched passwords. 2. Tap Create Account."; Expected="Error displayed: Passwords do not match."; Post="User remains on registration screen." },
    @{ Id="AUTH_REG_004"; Type="Boundary"; Priority="Medium"; Desc="Verify that registering with blank required fields displays an error message prompting completion."; Data="None"; Steps="1. Leave fields blank. 2. Tap Create Account."; Expected="Error displayed: Please fill in all required fields."; Post="User remains on registration screen." },

    @{ Id="AUTH_LOG_001"; Type="Positive"; Priority="High"; Desc="Verify that logging in with valid credentials successfully opens the main application dashboard."; Data="Phone: 0991234567, Pass: Password123"; Steps="1. Enter credentials. 2. Tap Login."; Expected="Login succeeds, opening dashboard."; Post="User authenticated and dashboard displayed." },
    @{ Id="AUTH_LOG_002"; Type="Negative"; Priority="Medium"; Desc="Verify that logging in with blank credentials shows an error message."; Data="None"; Steps="1. Leave blank. 2. Tap Login."; Expected="Error displayed: Please enter your phone/email and password."; Post="User remains on login screen." },

    @{ Id="SEASON_CRT_001"; Type="Positive"; Priority="High"; Desc="Verify that creating a new farming season with valid farm name, size, location, and crop type saves and opens the season dashboard."; Data="Season: 2026/2027, Farm: Lilongwe, Size: 3.5, Crop: Maize"; Steps="1. Fill season details. 2. Tap Create Season."; Expected="Season created and opened successfully."; Post="Season active and stored." },
    @{ Id="SEASON_CRT_002"; Type="Negative"; Priority="Medium"; Desc="Verify that creating a season with missing required fields or invalid farm size shows an error message."; Data="Size: invalid"; Steps="1. Enter invalid size. 2. Tap Create Season."; Expected="Error displayed regarding valid season details and size."; Post="User remains on creation screen." },

    @{ Id="SEASON_RET_001"; Type="Positive"; Priority="High"; Desc="Verify that a returning user logging in loads existing seasons and displays the current active season correctly without duplication."; Data="Existing user"; Steps="1. Login. 2. Check seasons tab."; Expected="Existing seasons loaded without duplication."; Post="Seasons list reflects saved user data." },
    @{ Id="SEASON_RET_002"; Type="Negative"; Priority="Medium"; Desc="Verify that attempting to load a non-existent active season prompts the user to create a new season."; Data="Empty seasons list"; Steps="1. Open seasons with no records."; Expected="Prompts user to create a new season."; Post="Redirects to season creation." },

    @{ Id="DASH_HOME_001"; Type="Positive"; Priority="High"; Desc="Verify that the Home Dashboard correctly displays real-time financial summaries (Total Cost, Total Income, Profit/Loss) and production totals."; Data="Prepopulated records"; Steps="1. Open Home Dashboard."; Expected="Financial and production sums displayed accurately."; Post="Dashboard metrics match data." },
    @{ Id="DASH_HOME_002"; Type="Negative"; Priority="Low"; Desc="Verify that the dashboard handles empty seasons correctly by showing 0 balances and prompting for record entries."; Data="Empty season"; Steps="1. Open empty season dashboard."; Expected="Shows zero balances and prompts for entries."; Post="Empty state displayed correctly." },

    @{ Id="ACT_REC_001"; Type="Positive"; Priority="High"; Desc="Verify that recording a crop-specific farming activity saves the activity and displays it in chronological order."; Data="Activity: Planting, Date: 15 Nov 2026, Cost: 150000"; Steps="1. Add activity details. 2. Save."; Expected="Activity saved and listed chronologically."; Post="Activity added to records." },
    @{ Id="ACT_REC_002"; Type="Negative"; Priority="Medium"; Desc="Verify that recording an activity with missing date or description shows a validation error."; Data="Blank fields"; Steps="1. Leave fields blank. 2. Save."; Expected="Error displayed: Please enter date and description."; Post="User remains on activity entry screen." },

    @{ Id="EXP_LAND_001"; Type="Positive"; Priority="High"; Desc="Verify that recording a Land Preparation expense calculates the total as number of workers multiplied by price per person without bag inputs."; Data="Workers: 5, Price: 20000"; Steps="1. Select Land Prep. 2. Enter workers and price. 3. Save."; Expected="Total calculated as 100,000 MWK, saved successfully."; Post="Expense recorded." },
    @{ Id="EXP_LAND_002"; Type="Negative"; Priority="Medium"; Desc="Verify that recording Land Preparation with zero or negative workers/price shows a validation error."; Data="Workers: 0"; Steps="1. Enter 0 workers. 2. Save."; Expected="Error displayed prompting valid amount."; Post="User remains on expense screen." },

    @{ Id="EXP_GEN_001"; Type="Positive"; Priority="High"; Desc="Verify that recording a Fertilizer or Seeds expense with quantity, unit, and amount saves successfully and updates season totals."; Data="Fertilizer, 4 bags, 100000 MWK"; Steps="1. Select Fertilizer. 2. Enter qty and amount. 3. Save."; Expected="Expense saved, total cost updated."; Post="Expense recorded and totals updated." },
    @{ Id="EXP_GEN_002"; Type="Negative"; Priority="Medium"; Desc="Verify that recording an expense with zero or negative amount shows a validation error."; Data="Amount: -5000"; Steps="1. Enter negative amount. 2. Save."; Expected="Error displayed for valid amount."; Post="User remains on expense screen." },

    @{ Id="EXP_DEL_001"; Type="Positive"; Priority="High"; Desc="Verify that deleting an expense record removes it from history and immediately recalculates total season cost."; Data="Expense ID"; Steps="1. Tap delete on expense."; Expected="Expense removed, cost recalculated immediately."; Post="Expense deleted." },
    @{ Id="EXP_DEL_002"; Type="Negative"; Priority="Low"; Desc="Verify that attempting to delete a non-existent expense record is handled gracefully without crashing."; Data="Invalid ID"; Steps="1. Trigger delete on missing ID."; Expected="Handled gracefully without crashing."; Post="State remains stable." },

    @{ Id="HARV_REC_001"; Type="Positive"; Priority="High"; Desc="Verify that recording a harvest in bags calculates total kilograms correctly based on average bag weight and updates harvest summaries."; Data="10 bags @ 50kg"; Steps="1. Select bags. 2. Enter count and avg weight. 3. Save."; Expected="Calculated 500 kg saved, harvest summary updated."; Post="Harvest saved." },
    @{ Id="HARV_REC_002"; Type="Negative"; Priority="Medium"; Desc="Verify that recording a harvest with zero quantity or negative bag weight shows a validation error."; Data="Bags: 0"; Steps="1. Enter 0 bags. 2. Save."; Expected="Error displayed for valid harvest quantity."; Post="User remains on harvest screen." },

    @{ Id="HARV_DEL_001"; Type="Positive"; Priority="High"; Desc="Verify that deleting a harvest record updates the total season harvest quantity immediately."; Data="Harvest ID"; Steps="1. Tap delete on harvest."; Expected="Harvest deleted, total quantity updated immediately."; Post="Harvest removed." },
    @{ Id="HARV_DEL_002"; Type="Negative"; Priority="Low"; Desc="Verify that attempting to delete a non-existent harvest record is handled gracefully."; Data="Invalid ID"; Steps="1. Trigger delete on missing ID."; Expected="Handled gracefully."; Post="State remains stable." },

    @{ Id="SALE_REC_001"; Type="Positive"; Priority="High"; Desc="Verify that recording a crop sale calculates total income automatically as quantity sold multiplied by price per unit."; Data="200 kg @ 1200 MWK"; Steps="1. Enter quantity and price. 2. Save."; Expected="Income calculated as 240,000 MWK, saved successfully."; Post="Sale recorded." },
    @{ Id="SALE_REC_002"; Type="Negative"; Priority="High"; Desc="Verify that recording a sale with quantity exceeding remaining unsold harvest stock displays a stock warning."; Data="Exceeding stock quantity"; Steps="1. Enter quantity > remaining. 2. Save."; Expected="Warning displayed about exceeding remaining harvest stock."; Post="User alerted to stock discrepancy." },

    @{ Id="SALE_DEL_001"; Type="Positive"; Priority="High"; Desc="Verify that deleting a sale record updates total season income and net profit/loss immediately."; Data="Sale ID"; Steps="1. Tap delete on sale."; Expected="Sale deleted, income and profit recalculated immediately."; Post="Sale removed." },
    @{ Id="SALE_DEL_002"; Type="Negative"; Priority="Low"; Desc="Verify that attempting to delete a non-existent sale record is handled gracefully."; Data="Invalid ID"; Steps="1. Trigger delete on missing ID."; Expected="Handled gracefully."; Post="State remains stable." },

    @{ Id="REP_VIEW_001"; Type="Positive"; Priority="High"; Desc="Verify that the Reports screen accurately displays total expenses, category breakdown, total harvest, total sold, total income, and net profit or loss in MWK."; Data="Season records"; Steps="1. Open Reports."; Expected="All financial and production metrics displayed in MWK."; Post="Reports match underlying data." },
    @{ Id="REP_VIEW_002"; Type="Negative"; Priority="Low"; Desc="Verify that reports correctly distinguish an empty season from a season with zero profit/loss."; Data="Empty season"; Steps="1. View reports for empty season."; Expected="Shows zero balances without showing loss state."; Post="Empty state displayed." },

    @{ Id="REP_NAV_001"; Type="Positive"; Priority="Medium"; Desc="Verify that tapping the Back to Dashboard action on the Reports screen navigates back to the main dashboard successfully."; Data="None"; Steps="1. Tap Back button on Reports."; Expected="Navigates back to dashboard."; Post="User returns to dashboard." },
    @{ Id="REP_NAV_002"; Type="Negative"; Priority="Low"; Desc="Verify that system-back navigation from Reports behaves sensibly without trapping the user."; Data="None"; Steps="1. Press system back from Reports."; Expected="Returns to previous screen safely."; Post="Navigation stack stable." },

    @{ Id="PROF_SET_001"; Type="Positive"; Priority="Low"; Desc="Verify that updating profile information persists successfully across screens."; Data="Profile details"; Steps="1. View Profile."; Expected="Profile info displayed correctly."; Post="Profile data intact." },
    @{ Id="PROF_SET_002"; Type="Negative"; Priority="Low"; Desc="Verify that invalid profile data entries are blocked or validated."; Data="Blank name"; Steps="1. Enter blank name. 2. Save."; Expected="Validation blocks invalid update."; Post="Profile remains unchanged." },
    @{ Id="SET_NOTIF_001"; Type="Positive"; Priority="Low"; Desc="Verify that toggling notification reminders in Settings updates the preference state."; Data="None"; Steps="1. Toggle reminders switch in Settings."; Expected="Switch state toggles successfully."; Post="Setting preference updated." },
    @{ Id="SET_NOTIF_002"; Type="Negative"; Priority="Low"; Desc="Verify that unselecting all languages or invalid settings options defaults safely."; Data="None"; Steps="1. Access settings."; Expected="Defaults safely to valid options."; Post="Settings stable." }
)

foreach ($tc in $testCases) {
    $idEsc = [System.Security.SecurityElement]::Escape("$($tc.Id) [$($tc.Type) | $($tc.Priority) Priority]")

    [void]$sb.Append("<w:p><w:r><w:rPr><w:b/><w:color w:val=""1B5E20""/><w:sz w:val=""24""/></w:rPr><w:t>Test Case: $idEsc</w:t></w:r></w:p>")

    # Table for Test Case
    [void]$sb.Append('<w:tbl><w:tblPr><w:tblBorders><w:top w:val="single" w:sz="4" w:space="0" w:color="2E7D32"/><w:left w:val="none"/><w:bottom w:val="single" w:sz="4" w:space="0" w:color="2E7D32"/><w:right w:val="none"/><w:insideH w:val="single" w:sz="4" w:space="0" w:color="E0E0E0"/><w:insideV w:val="none"/></w:tblBorders></w:tblPr>')

    $tcRows = @(
        @("Test ID", "$($tc.Id)"),
        @("Description", "$($tc.Desc)"),
        @("Test Type", "$($tc.Type)"),
        @("Priority", "$($tc.Priority)"),
        @("Prerequisites", "App installed, user on relevant screen."),
        @("Test Data", "$($tc.Data)"),
        @("Test Steps", "$($tc.Steps)"),
        @("Expected Result", "$($tc.Expected)"),
        @("Post-conditions", "$($tc.Post)"),
        @("Status", "[Blank] | Actual Result: [Not Executed - Design Only Submission]")
    )

    foreach ($tcr in $tcRows) {
        $kEsc = [System.Security.SecurityElement]::Escape($tcr[0])
        $vEsc = [System.Security.SecurityElement]::Escape($tcr[1])
        [void]$sb.Append("<w:tr><w:tc><w:tcPr><w:shd w:val=""clear"" w:color=""auto"" w:fill=""F1F8E9""/><w:tcW w:w=""2500"" w:type=""dxa""/></w:tcPr><w:p><w:r><w:rPr><w:b/><w:sz w:val=""20""/></w:rPr><w:t>$kEsc</w:t></w:r></w:p></w:tc><w:tc><w:tcPr><w:shd w:val=""clear"" w:color=""auto"" w:fill=""FFFFFF""/><w:tcW w:w=""7000"" w:type=""dxa""/></w:tcPr><w:p><w:r><w:rPr><w:sz w:val=""20""/></w:rPr><w:t>$vEsc</w:t></w:r></w:p></w:tc></w:tr>")
    }
    [void]$sb.Append('</w:tbl>')
    [void]$sb.Append('<w:p><w:r><w:rPr><w:sz w:val=""14""/></w:rPr><w:t/></w:r></w:p>')
}

[void]$sb.Append('</w:body></w:document>')
[System.IO.File]::WriteAllText("$tempDir\word\document.xml", $sb.ToString(), [System.Text.Encoding]::UTF8)

taskkill /f /im winword.exe 2>&1 | Out-Null
if (Test-Path $docxPath) { Remove-Item -Force $docxPath }
Add-Type -AssemblyName System.IO.Compression.FileSystem
[System.IO.Compression.ZipFile]::CreateFromDirectory($tempDir, $docxPath)
Remove-Item -Recurse -Force $tempDir

Write-Host "Successfully generated table-formatted OpenXML Word document at $docxPath"
