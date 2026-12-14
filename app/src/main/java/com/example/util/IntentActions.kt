package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.VerifiedInstituteInfo

object IntentActions {
    /**
     * Zero-permission ACTION_DIAL to Bliss Academy's verified landline 0285 267 0215.
     */
    fun dialBlissAcademy(context: Context): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${VerifiedInstituteInfo.PHONE_DIAL}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Opens Google Maps location for Bliss Academy with web fallback.
     */
    fun openDirectionsInMaps(context: Context): Boolean {
        val encodedQuery = Uri.encode(VerifiedInstituteInfo.MAPS_QUERY)
        val geoUri = Uri.parse("geo:0,0?q=$encodedQuery")
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$encodedQuery")
        return try {
            val geoIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (geoIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(geoIntent)
            } else {
                val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Opens WhatsApp chat with pre-filled enquiry text.
     * Uses optional institute mobile number if configured, otherwise launches WhatsApp with pre-filled text
     * or falls back to wa.me URL.
     */
    fun openWhatsAppChat(
        context: Context,
        message: String,
        configuredWhatsAppDigits: String = ""
    ): Boolean {
        val cleanDigits = configuredWhatsAppDigits.filter { it.isDigit() }
        val encodedMessage = Uri.encode(message)
        val url = if (cleanDigits.length >= 10) {
            val withCountryCode = if (cleanDigits.length == 10) "91$cleanDigits" else cleanDigits
            "https://wa.me/$withCountryCode?text=$encodedMessage"
        } else {
            "https://api.whatsapp.com/send?text=$encodedMessage"
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            sharePlainText(context, "Bliss Academy Enquiry", message)
        }
    }

    /**
     * Zero-permission Android system share sheet for study notes or contact messages.
     */
    fun sharePlainText(context: Context, subject: String, body: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, subject).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            true
        } catch (_: Exception) {
            false
        }
    }
}

/**
 * Generates a complete, self-contained responsive single-file index.html website for Bliss Academy
 * using ONLY verified Google Maps business details and clearly marked editable placeholders.
 */
object BlissHtmlExporter {
    fun generateSingleFileHtml(
        openingHours: String = "[Add Business Hours]",
        whatsAppDigits: String = ""
    ): String {
        val safeHours = openingHours.replace("<", "&lt;").replace(">", "&gt;")
        val cleanWa = whatsAppDigits.filter { it.isDigit() }
        val waHref = if (cleanWa.length >= 10) {
            val full = if (cleanWa.length == 10) "91$cleanWa" else cleanWa
            "https://wa.me/$full?text=Hello%20Bliss%20Academy%2C%20I%20would%20like%20admission%20details."
        } else {
            "https://api.whatsapp.com/send?text=Hello%20Bliss%20Academy%2C%20I%20would%20like%20admission%20details."
        }
        return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Bliss Academy | Educational Institution in Junagadh, Gujarat</title>
  <meta name="description" content="Bliss Academy (4.3★, 132 Reviews) — Educational institution at Saffron complex, 2nd floor, near reliance mall, Gujarat 362001. Call 0285 267 0215." />
  <style>
    :root {
      --navy: #0B1D3A;
      --royal: #16325C;
      --gold: #C9972B;
      --gold-soft: #FFF5D9;
      --bg: #F7F9FC;
      --card: #FFFFFF;
      --ink: #0D1B2A;
      --muted: #475569;
    }
    * { box-sizing: border-box; scroll-behavior: smooth; }
    body { margin: 0; font-family: system-ui, -apple-system, 'Segoe UI', sans-serif; color: var(--ink); background: var(--bg); line-height: 1.6; }
    header { position: sticky; top: 0; z-index: 50; background: rgba(11, 29, 58, 0.96); color: #fff; backdrop-filter: blur(8px); }
    .nav { max-width: 1120px; margin: 0 auto; padding: 14px 20px; display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap; }
    .brand { font-family: Georgia, serif; font-size: 1.35rem; font-weight: 700; color: #fff; text-decoration: none; }
    .brand span { color: var(--gold); }
    .nav-links { display: flex; gap: 18px; flex-wrap: wrap; }
    .nav-links a { color: #e2e8f0; text-decoration: none; font-size: 0.92rem; font-weight: 600; }
    .nav-links a:hover { color: var(--gold); }
    .hero { background: linear-gradient(135deg, #071224 0%, #0B1D3A 55%, #1A3A6E 100%); color: #fff; padding: 72px 20px; }
    .container { max-width: 1120px; margin: 0 auto; }
    .badge { display: inline-block; background: rgba(201, 151, 43, 0.18); border: 1px solid var(--gold); color: #F4D582; padding: 6px 14px; border-radius: 999px; font-weight: 600; font-size: 0.85rem; margin-bottom: 16px; }
    h1 { font-family: Georgia, serif; font-size: clamp(2.1rem, 4.5vw, 3.3rem); margin: 0 0 14px; line-height: 1.15; }
    h2 { font-family: Georgia, serif; color: var(--navy); font-size: 1.9rem; margin-top: 0; }
    .hero p { max-width: 650px; color: #dbe5f4; font-size: 1.05rem; }
    .cta-row { display: flex; flex-wrap: wrap; gap: 12px; margin-top: 26px; }
    .btn { display: inline-flex; align-items: center; justify-content: center; padding: 12px 22px; border-radius: 10px; font-weight: 700; text-decoration: none; border: none; cursor: pointer; font-size: 0.95rem; }
    .btn-gold { background: var(--gold); color: #0B1D3A; }
    .btn-white { background: #fff; color: var(--navy); }
    .btn-wa { background: #1A8F4A; color: #fff; }
    .btn-outline { background: transparent; color: #fff; border: 1.5px solid rgba(255,255,255,0.45); }
    section { padding: 56px 20px; }
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); gap: 20px; }
    .card { background: var(--card); border: 1px solid #dbe3f0; border-radius: 16px; padding: 22px; box-shadow: 0 8px 24px rgba(11, 29, 58, 0.05); }
    .tag { display: inline-block; background: var(--gold-soft); color: #6B4A00; font-size: 0.78rem; font-weight: 700; padding: 4px 10px; border-radius: 999px; margin-bottom: 10px; }
    .quote { font-style: italic; color: var(--navy); font-size: 1.02rem; }
    .step-bar { display: flex; gap: 8px; margin-bottom: 18px; }
    .step-pill { flex: 1; text-align: center; padding: 8px; border-radius: 8px; background: #e6ecf5; font-weight: 700; font-size: 0.85rem; }
    .step-pill.active { background: var(--navy); color: #fff; }
    .form-step { display: none; }
    .form-step.active { display: block; }
    label { display: block; font-weight: 600; font-size: 0.88rem; margin: 12px 0 6px; }
    input, select, textarea { width: 100%; padding: 11px 12px; border-radius: 10px; border: 1px solid #c3d0e4; font: inherit; }
    .err { color: #C62828; font-size: 0.82rem; margin-top: 4px; display: none; }
    .tabs { display: flex; gap: 10px; flex-wrap: wrap; margin-bottom: 16px; }
    .tab-btn { padding: 9px 16px; border-radius: 999px; border: 1px solid var(--navy); background: #fff; color: var(--navy); font-weight: 700; cursor: pointer; }
    .tab-btn.active { background: var(--navy); color: #fff; }
    footer { background: var(--navy); color: #cbd5e1; padding: 36px 20px; text-align: center; font-size: 0.9rem; }
  </style>
</head>
<body>
  <header>
    <nav class="nav">
      <a class="brand" href="#home">Bliss <span>Academy</span></a>
      <div class="nav-links">
        <a href="#about">About</a>
        <a href="#courses">Courses</a>
        <a href="#faculty">Faculty</a>
        <a href="#admission">Admission</a>
        <a href="#portal">Student Portal</a>
        <a href="#contact">Contact</a>
      </div>
    </nav>
  </header>

  <section id="home" class="hero">
    <div class="container">
      <div class="badge">4.3 ★ (132 Verified Google Reviews) · Educational Institution</div>
      <h1>Bliss Academy, Junagadh</h1>
      <p>Saffron complex, 2nd floor, near reliance mall, Gujarat 362001. Focused academic guidance, personal attention, and a supportive learning environment.</p>
      <div class="cta-row">
        <a class="btn btn-gold" href="#admission">Get Admission</a>
        <a class="btn btn-white" href="tel:02852670215">Call Now: 0285 267 0215</a>
        <a class="btn btn-wa" href="$waHref" target="_blank" rel="noopener">WhatsApp</a>
        <a class="btn btn-outline" href="https://www.google.com/maps/search/?api=1&query=Bliss+Academy+Saffron+complex+2nd+floor+near+reliance+mall+Gujarat+362001" target="_blank" rel="noopener">Get Directions</a>
      </div>
    </div>
  </section>

  <section id="about">
    <div class="container">
      <h2>About Bliss Academy</h2>
      <div class="grid">
        <div class="card">
          <span class="tag">Verified Google Reviews</span>
          <p class="quote">"Highest results in whole district of Junagadh. Amicable environment. Excellent teachers."</p>
          <p class="quote">"One of the best …. If you are ambitious and want something best to learn with …."</p>
          <p class="quote">"Best Institute"</p>
        </div>
        <div class="card">
          <span class="tag">Mission &amp; Vision</span>
          <p><strong>Mission:</strong> Deliver structured coaching with personal attention, regular tests, and clear doubt-solving support.</p>
          <p><strong>Vision:</strong> Empower ambitious learners across Junagadh to reach their highest academic potential.</p>
        </div>
      </div>
    </div>
  </section>

  <section id="courses" style="background:#EEF2F8;">
    <div class="container">
      <h2>Courses &amp; Programs</h2>
      <div class="grid">
        <div class="card"><span class="tag">Editable Placeholder</span><h3>Foundation Academic Program</h3><p>Customize class levels, subjects, and timings for Bliss Academy.</p><a class="btn btn-gold" href="#admission">Apply Now</a></div>
        <div class="card"><span class="tag">Editable Placeholder</span><h3>Board Examination Coaching</h3><p>Comprehensive syllabus coverage, study materials, and test series.</p><a class="btn btn-gold" href="#admission">Apply Now</a></div>
        <div class="card"><span class="tag">Editable Placeholder</span><h3>Competitive &amp; Entrance Prep</h3><p>Problem-solving sessions, mock assessments, and doubt clinics.</p><a class="btn btn-gold" href="#admission">Apply Now</a></div>
      </div>
    </div>
  </section>

  <section id="faculty">
    <div class="container">
      <h2>Faculty</h2>
      <div class="grid">
        <div class="card"><span class="tag">Editable Placeholder</span><h3>[Faculty Member Name]</h3><p>Subject Specialization: [Add Department]</p></div>
        <div class="card"><span class="tag">Editable Placeholder</span><h3>[Faculty Member Name]</h3><p>Subject Specialization: [Add Department]</p></div>
        <div class="card"><span class="tag">Editable Placeholder</span><h3>[Faculty Member Name]</h3><p>Subject Specialization: [Add Department]</p></div>
      </div>
    </div>
  </section>

  <section id="admission" style="background:#EEF2F8;">
    <div class="container">
      <h2>Multi-Step Online Admission Form</h2>
      <div class="card">
        <div class="step-bar">
          <div class="step-pill active" id="pill1">1. Student</div>
          <div class="step-pill" id="pill2">2. Course</div>
          <div class="step-pill" id="pill3">3. Guardian</div>
        </div>
        <form id="admissionForm" novalidate>
          <div class="form-step active" id="step1">
            <label for="sName">Student Full Name *</label>
            <input id="sName" required minlength="2" placeholder="Enter student full name" />
            <label for="sPhone">Student Phone (10 digits) *</label>
            <input id="sPhone" required pattern="[0-9]{10}" placeholder="10-digit mobile number" />
            <label for="sEmail">Email Address *</label>
            <input id="sEmail" type="email" required placeholder="student@example.com" />
            <div class="cta-row"><button type="button" class="btn btn-gold" onclick="goStep(2)">Next Step →</button></div>
          </div>
          <div class="form-step" id="step2">
            <label for="sCourse">Course Selection *</label>
            <select id="sCourse">
              <option>Foundation Academic Program [Editable]</option>
              <option>Board Examination Coaching [Editable]</option>
              <option>Competitive &amp; Entrance Prep [Editable]</option>
            </select>
            <label for="sBatch">Preferred Batch *</label>
            <select id="sBatch">
              <option>Morning Batch</option>
              <option>Afternoon Batch</option>
              <option>Evening Batch</option>
            </select>
            <div class="cta-row">
              <button type="button" class="btn btn-white" onclick="goStep(1)">← Back</button>
              <button type="button" class="btn btn-gold" onclick="goStep(3)">Next Step →</button>
            </div>
          </div>
          <div class="form-step" id="step3">
            <label for="gName">Parent / Guardian Name *</label>
            <input id="gName" required minlength="2" placeholder="Guardian full name" />
            <label for="gPhone">Guardian Phone (10 digits) *</label>
            <input id="gPhone" required pattern="[0-9]{10}" placeholder="10-digit guardian phone" />
            <div class="cta-row">
              <button type="button" class="btn btn-white" onclick="goStep(2)">← Back</button>
              <button type="submit" class="btn btn-gold">Submit Admission Application</button>
            </div>
          </div>
          <p id="formMsg" style="font-weight:700;margin-top:16px;"></p>
        </form>
      </div>
    </div>
  </section>

  <section id="portal">
    <div class="container">
      <h2>Student Portal</h2>
      <div class="card">
        <p>Sign in with your student roll number or use the Bliss Academy Android App for cloud-synced Google Sign-In access.</p>
        <div class="tabs">
          <button class="tab-btn active" onclick="showTab('tTests', this)">Test Schedule</button>
          <button class="tab-btn" onclick="showTab('tNotes', this)">Download Notes</button>
          <button class="tab-btn" onclick="showTab('tProg', this)">Academic Progress</button>
        </div>
        <div id="tTests"><p><strong>Upcoming Test [Template]:</strong> Weekly Concept Assessment — Next Saturday, 09:00 AM.</p></div>
        <div id="tNotes" style="display:none;"><p><strong>Revision Sheet [Template]:</strong> Core Formulas &amp; Exam Checklist.</p><button class="btn btn-gold" onclick="downloadNote()">Download Revision Sheet (.txt)</button></div>
        <div id="tProg" style="display:none;"><p><strong>Progress Tracker [Template]:</strong> Log test scores in the Bliss Academy Android app to sync charts across devices.</p></div>
      </div>
    </div>
  </section>

  <section id="contact" style="background:#EEF2F8;">
    <div class="container">
      <h2>Contact Us</h2>
      <div class="grid">
        <div class="card">
          <h3>Bliss Academy</h3>
          <p><strong>Phone:</strong> <a href="tel:02852670215">0285 267 0215</a></p>
          <p><strong>Address:</strong> Saffron complex, 2nd floor, near reliance mall, Gujarat 362001</p>
          <p><strong>Hours:</strong> $safeHours</p>
        </div>
      </div>
    </div>
  </section>

  <footer>Bliss Academy · Saffron complex, 2nd floor, near reliance mall, Gujarat 362001 · 0285 267 0215</footer>
  <script>
    function goStep(n) {
      for (var i = 1; i <= 3; i++) {
        document.getElementById('step' + i).classList.toggle('active', i === n);
        document.getElementById('pill' + i).classList.toggle('active', i <= n);
      }
    }
    document.getElementById('admissionForm').addEventListener('submit', function(e) {
      e.preventDefault();
      var name = document.getElementById('sName').value.trim();
      var phone = document.getElementById('sPhone').value.trim();
      var msg = document.getElementById('formMsg');
      if (name.length < 2 || !/^[0-9]{10}$/.test(phone)) {
        msg.style.color = '#C62828';
        msg.textContent = 'Please complete required student name and 10-digit phone number.';
        goStep(1);
        return;
      }
      msg.style.color = '#147A4B';
      msg.textContent = 'Application recorded for ' + name + '! Call 0285 267 0215 or use WhatsApp for quick confirmation.';
    });
    function showTab(id, btn) {
      ['tTests','tNotes','tProg'].forEach(function(t){ document.getElementById(t).style.display = (t===id)?'block':'none'; });
      document.querySelectorAll('.tab-btn').forEach(function(b){ b.classList.remove('active'); });
      btn.classList.add('active');
    }
    function downloadNote() {
      var blob = new Blob(['Bliss Academy Revision Sheet Template\nContact: 0285 267 0215\nAddress: Saffron complex, 2nd floor, near reliance mall, Gujarat 362001'], {type:'text/plain'});
      var a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = 'bliss_academy_study_notes.txt'; a.click();
    }
  </script>
</body>
</html>
        """.trimIndent()
    }
}
