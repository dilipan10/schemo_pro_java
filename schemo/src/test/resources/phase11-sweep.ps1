$ProgressPreference='SilentlyContinue'; $base="http://localhost:8080"; $p=0;$f=0;$log=@()

function T { param([string]$n,[string]$u,[string]$m="GET",[string]$b=$null,$s,[hashtable]$h=@{},[int]$x=200,[string]$c=$null)
  try {
    $pr=@{Uri="$base$u";Method=$m;UseBasicParsing=$true;TimeoutSec=25;MaximumRedirection=5}
    if($s){$pr.WebSession=$s}; if($b){$pr.Body=$b;$pr.ContentType="application/json"}; if($h.Count){$pr.Headers=$h}
    $r=Invoke-WebRequest @pr; $ok=$r.StatusCode-eq$x; if($ok-and$c){$ok=$r.Content-match$c}
    $script:p+=[int]$ok; $script:f+=[int](!$ok); $script:log+="$(if($ok){'PASS'}else{'FAIL'}) [$($r.StatusCode)] $n"
  } catch {
    $code=try{[int]$_.Exception.Response.StatusCode}catch{0}; $ok=$code-eq$x
    $script:p+=[int]$ok; $script:f+=[int](!$ok); $script:log+="$(if($ok){'PASS'}else{'FAIL'}) [$code] $n"
  }
}

function TR { param([string]$n,[string]$u)
  Add-Type -AssemblyName System.Net.Http -ErrorAction SilentlyContinue
  $h=New-Object System.Net.Http.HttpClientHandler; $h.AllowAutoRedirect=$false
  $cl=New-Object System.Net.Http.HttpClient($h)
  $r=$cl.GetAsync("$base$u").GetAwaiter().GetResult(); $cl.Dispose()
  $ok=([int]$r.StatusCode -eq 302)
  $script:p+=[int]$ok; $script:f+=[int](!$ok); $script:log+="$(if($ok){'PASS'}else{'FAIL'}) [$([int]$r.StatusCode)] $n"
}

# User session
$lp=Invoke-WebRequest "$base/login" -SessionVariable ss -UseBasicParsing
$ct=[regex]::Match($lp.Content,'name="_csrf" value="([^"]+)"').Groups[1].Value
Invoke-WebRequest "$base/login" -Method POST -WebSession $ss -Body @{username="test1@schemo.local";password="password123";_csrf=$ct} -UseBasicParsing -MaximumRedirection 5|Out-Null
$d=Invoke-WebRequest "$base/dashboard" -WebSession $ss -UseBasicParsing
$cm=[regex]::Match($d.Content,'name="_csrf"\s+content="([^"]+)"').Groups[1].Value
$ch=[regex]::Match($d.Content,'name="_csrf_header"\s+content="([^"]+)"').Groups[1].Value
$ah=@{$ch=$cm}

# Admin session
$alp=Invoke-WebRequest "$base/login" -SessionVariable as -UseBasicParsing
$ac=[regex]::Match($alp.Content,'name="_csrf" value="([^"]+)"').Groups[1].Value
Invoke-WebRequest "$base/login" -Method POST -WebSession $as -Body @{username="admin@schemo.local";password="admin123";_csrf=$ac} -UseBasicParsing -MaximumRedirection 5|Out-Null
$ad=Invoke-WebRequest "$base/dashboard" -WebSession $as -UseBasicParsing
$am=[regex]::Match($ad.Content,'name="_csrf"\s+content="([^"]+)"').Groups[1].Value
$amh=[regex]::Match($ad.Content,'name="_csrf_header"\s+content="([^"]+)"').Groups[1].Value
$aah=@{$amh=$am}

# --- Public ---
T  "GET /  landing"                "/"                -x 200 -c "Find Government Schemes"
T  "GET /login"                    "/login"           -x 200 -c "Sign in"
T  "GET /register"                 "/register"        -x 200 -c "Create your Schemo"
TR "Anon /api/schemes -> 302"      "/api/schemes"
TR "Anon /dashboard -> 302"        "/dashboard"

# --- Registration ---
$e="sweep$(Get-Random)@schemo.local"
T "POST register (new)"            "/api/users/register" -m POST -b "{`"fullName`":`"T`",`"email`":`"$e`",`"password`":`"Test1234!`",`"confirmPassword`":`"Test1234!`"}" -x 201 -c "created"
T "POST register (duplicate 409)"  "/api/users/register" -m POST -b "{`"fullName`":`"T`",`"email`":`"$e`",`"password`":`"Test1234!`",`"confirmPassword`":`"Test1234!`"}" -x 409

# --- Auth pages ---
T "GET /dashboard (user)"          "/dashboard"         -s $ss -x 200 -c "Eligible schemes"
T "GET /profile"                   "/profile"           -s $ss -x 200 -c "Complete your profile"
T "GET /recommendations"           "/recommendations"   -s $ss -x 200
T "GET /saved-schemes"             "/saved-schemes"     -s $ss -x 200
T "GET /assistant"                 "/assistant"         -s $ss -x 200 -c "AI Assistant"

# --- User profile REST ---
T "GET /api/users/profile"         "/api/users/profile"  -s $ss -h $ah -x 200 -c "fullName"
T "PUT /api/users/profile"         "/api/users/profile"  -m PUT -b '{"fullName":"Ananya","age":28,"gender":"FEMALE","state":"Maharashtra","district":"Pune","annualFamilyIncome":150000,"occupation":"Farmer","educationQualification":"Class 12","employmentStatus":"Employed","socialCategory":"GEN","hasDisability":false}' -s $ss -h $ah -x 200 -c "Maharashtra"

# --- Scheme browsing ---
T "GET /api/schemes"               "/api/schemes"                      -s $ss -h $ah -x 200 -c "PM-KISAN"
T "GET /api/schemes/1"             "/api/schemes/1"                    -s $ss -h $ah -x 200 -c "Pradhan Mantri"
T "GET /api/schemes/cat/AGRI"      "/api/schemes/category/AGRICULTURE" -s $ss -h $ah -x 200 -c "PM-KISAN"
T "GET /api/schemes/code/NSP"      "/api/schemes/code/NSP-CSSS"        -s $ss -h $ah -x 200 -c "NSP"
T "GET /api/schemes/999 (404)"     "/api/schemes/999"                  -s $ss -h $ah -x 404
T "GET /schemes/1 detail page"     "/schemes/1"                        -s $ss -x 200 -c "Benefits"

# --- Eligibility ---
T "POST /eligibility/check"        "/api/eligibility/check"        -m POST -b '{"age":28,"gender":"FEMALE","occupation":"Farmer","state":"Maharashtra","annualFamilyIncome":150000,"educationQualification":"Class 12"}' -s $ss -h $ah -x 200 -c "ELIGIBLE"
T "POST /eligibility/quick-check"  "/api/eligibility/quick-check"  -m POST -b '{"age":28,"gender":"FEMALE","occupation":"Farmer","state":"Maharashtra","annualFamilyIncome":150000}' -x 200 -c "ELIGIBLE"

# --- Recommendations ---
T "POST recommendations/refresh"   "/api/recommendations/refresh"  -m POST -b '{}' -s $ss -h $ah -x 200 -c "schemeName"
T "GET  /api/recommendations"      "/api/recommendations"           -s $ss -h $ah -x 200 -c "schemeId"

# --- Saved schemes ---
T "POST /api/saved-schemes"        "/api/saved-schemes" -m POST -b '{"schemeId":2}' -s $ss -h $ah -x 201 -c "saved"
T "GET  /api/saved-schemes"        "/api/saved-schemes" -s $ss -h $ah -x 200 -c "schemeId"
$sid=((Invoke-WebRequest "$base/api/saved-schemes" -WebSession $ss -Headers $ah -UseBasicParsing).Content|ConvertFrom-Json)[-1].id
T "DELETE /api/saved-schemes/{id}" "/api/saved-schemes/$sid" -m DELETE -s $ss -h $ah -x 204

# --- AI ---
T "POST /api/ai/chat"              "/api/ai/chat"    -m POST -b '{"question":"What is PM-KISAN?","schemeCode":"PM-KISAN"}' -s $ss -h $ah -x 200 -c "answer"
T "GET  /api/ai/history"           "/api/ai/history" -s $ss -h $ah -x 200

# --- Export ---
T "GET /api/export/csv"            "/api/export/csv"  -s $ss -h $ah -x 200 -c "Scheme Name"
T "GET /api/export/json"           "/api/export/json" -s $ss -h $ah -x 200 -c "schemeName"

# --- Admin ---
T "GET /admin/schemes"             "/admin/schemes" -s $as -x 200 -c "Scheme management"
T "USER blocked /admin (403)"      "/admin/schemes" -s $ss -h $ah -x 403
T "POST /api/admin/schemes"        "/api/admin/schemes" -m POST -b '{"code":"PH11T","name":"Phase11 Test","description":"Auto test","category":"EDUCATION","schemeType":"CENTRAL","verified":false,"active":true,"rules":[{"param":"AGE_MIN","operator":"GTE","value":"18","description":"18+"}]}' -s $as -h $aah -x 201 -c "PH11T"
$tid=((Invoke-WebRequest "$base/api/schemes/code/PH11T" -WebSession $as -Headers $aah -UseBasicParsing).Content|ConvertFrom-Json).id
T "PUT  /api/admin/schemes/{id}"   "/api/admin/schemes/$tid" -m PUT  -b '{"code":"PH11T","name":"Phase11 Updated","description":"Upd","category":"EMPLOYMENT","schemeType":"CENTRAL","verified":true,"active":true,"rules":[]}' -s $as -h $aah -x 200 -c "Updated"
T "DELETE /api/admin/schemes/{id}" "/api/admin/schemes/$tid" -m DELETE -s $as -h $aah -x 204

# --- Results ---
""; "="*68; "  SCHEMO  -  PHASE 11 API TEST SWEEP RESULTS"; "="*68
$log | ForEach-Object { $_ }
""; "-"*68; "  TOTAL: $($p+$f)   PASSED: $p   FAILED: $f"; "="*68
if($f -gt 0){ ""; "--- FAILURES ---"; $log | Where-Object { $_ -match "^FAIL" } }
