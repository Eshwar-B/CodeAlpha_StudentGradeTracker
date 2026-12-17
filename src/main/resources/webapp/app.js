const API = window.location.origin + "/api";

/* ---------------------------------------------------------------- init */
document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll(".nav-link").forEach(link => {
        link.addEventListener("click", (e) => {
            e.preventDefault();
            document.querySelectorAll(".nav-link").forEach(l => l.classList.remove("active"));
            link.classList.add("active");
            document.querySelectorAll(".page").forEach(p => p.classList.remove("active"));
            const target = document.getElementById(link.dataset.nav);
            if (target) target.classList.add("active");
            const name = link.dataset.nav;
            if (name === "dashboard") loadDashboard();
            if (name === "students") loadStudents();
            if (name === "summary") loadSummary();
        });
    });

    document.getElementById("addStudentForm").addEventListener("submit", addStudent);
    document.getElementById("gradeForm").addEventListener("submit", applyGrade);

    loadDashboard();
    loadStudents();
    loadSummary();
    setInterval(loadDashboard, 20000);
    setInterval(loadStudents, 20000);
    setInterval(loadSummary, 20000);
});

function goto(page) {
    document.querySelectorAll(".nav-link").forEach(l => l.classList.remove("active"));
    document.querySelectorAll(".page").forEach(p => p.classList.remove("active"));
    const link = document.querySelector(`[data-nav="${page}"]`);
    if (link) link.classList.add("active");
    const target = document.getElementById(page);
    if (target) target.classList.add("active");
    if (page === "dashboard") loadDashboard();
    if (page === "students") loadStudents();
    if (page === "summary") loadSummary();
}

/* ---------------------------------------------------------------- fetch */
async function json(path, opts = {}) {
    const res = await fetch(API + path, {
        headers: { "Content-Type": "application/json", ...(opts.headers || {}) },
        ...opts
    });
    const text = await res.text();
    let data = null;
    try { data = text ? JSON.parse(text) : null; } catch (_) {}
    if (!res.ok) throw new Error(data && data.error ? data.error : "Request failed (" + res.status + ")");
    return data;
}

function setText(id, val) {
    const el = document.getElementById(id);
    if (el) el.textContent = val;
}

function setChip(state) {
    const el = document.getElementById("statusChip");
    if (!el) return;
    if (state === "online") {
        el.textContent = "API online";
        el.style.background = "#dcfce7";
        el.style.color = "#166534";
    } else {
        el.textContent = "API offline";
        el.style.background = "#fee2e2";
        el.style.color = "#991b1b";
    }
}

/* ---------------------------------------------------------------- dashboard */
async function loadDashboard() {
    try {
        const st = await json("/api/stats");
        setText("statStudents", st.totalStudents);
        setText("statGrades", st.totalGrades);
        setText("statClassAvg", st.classAverage.toFixed(2));
        setText("statHighest", st.highestGrade.toFixed(2));
        setText("statLowest", st.lowestGrade.toFixed(2));
        setText("statNoGrades", st.studentsWithNoGrades);
        setChip("online");
    } catch (e) {
        setChip("offline");
        console.error("dashboard", e);
    }
}

/* ---------------------------------------------------------------- students */
async function loadStudents() {
    try {
        const students = await json("/api/students");
        const tbody = document.getElementById("studentsTableBody");
        const empty = document.getElementById("studentsEmpty");
        tbody.innerHTML = "";
        for (const s of students) {
            const avg = s.grades && s.grades.length ? (s.grades.reduce((a, b) => a + b, 0) / s.grades.length).toFixed(2) : "&ndash;";
            const high = s.grades && s.grades.length ? Math.max(...s.grades).toFixed(2) : "&ndash;";
            const low = s.grades && s.grades.length ? Math.min(...s.grades).toFixed(2) : "&ndash;";
            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>${s.id}</td>
                <td>${escapeHtml(s.name)}</td>
                <td>${s.grades ? s.grades.length : 0}</td>
                <td>${avg}</td>
                <td>${high}</td>
                <td>${low}</td>
                <td>
                    <button class="btn btn-small" onclick="viewGrades('${s.id}', '${escapeJs(s.name)}')">Grades</button>
                    <button class="btn btn-small" style="background:#dc2626;" onclick="deleteStudent('${s.id}', '${escapeJs(s.name)}')">Delete</button>
                </td>
            `;
            tbody.appendChild(tr);
        }
        empty.style.display = students.length === 0 ? "block" : "none";
    } catch (e) {
        console.error("students", e);
    }
}

async function addStudent(e) {
    e.preventDefault();
    const nameInput = document.getElementById("newStudentName");
    const result = document.getElementById("addStudentResult");
    const name = nameInput.value.trim();
    result.style.display = "none";
    try {
        const created = await json("/api/students", {
            method: "POST",
            body: JSON.stringify({ name })
        });
        showResult(result, true, "Student \"" + escapeHtml(created.name) + "\" added (ID: " + created.id + ").");
        nameInput.value = "";
        loadStudents();
        loadDashboard();
        loadSummary();
    } catch (err) {
        showResult(result, false, escapeHtml(err.message));
    }
}

async function viewGrades(id, name) {
    // Navigate to summary and prefill the grade form
    goto("summary");
    document.getElementById("gStudentId").value = id;
    document.getElementById("gAction").value = "add";
    document.getElementById("gGrade").value = "";
    document.getElementById("gIndex").value = "0";
    window.scrollTo(0, document.getElementById("summary").offsetTop);
    // brief toast
    showToast("Managing grades for " + name);
}

async function deleteStudent(id, name) {
    if (!confirm("Delete student \"" + name + "\" and all their grades?")) return;
    try {
        await json("/api/student?id=" + encodeURIComponent(id), { method: "DELETE" });
        loadStudents();
        loadDashboard();
        loadSummary();
        showToast("Student deleted.");
    } catch (err) {
        alert("Delete failed: " + err.message);
    }
}

/* ---------------------------------------------------------------- grade actions */
async function applyGrade(e) {
    e.preventDefault();
    const studentId = document.getElementById("gStudentId").value.trim();
    const action = document.getElementById("gAction").value;
    const grade = parseFloat(document.getElementById("gGrade").value);
    const index = parseInt(document.getElementById("gIndex").value, 10);
    const result = document.getElementById("gradeResult");
    result.style.display = "none";

    if (!studentId || isNaN(grade) || grade < 0 || grade > 100) {
        showResult(result, false, "Enter a valid student ID and grade (0&ndash;100).");
        return;
    }
    if ((action === "edit" || action === "remove") && isNaN(index)) {
        showResult(result, false, "Enter a grade index for edit/remove.");
        return;
    }

    try {
        const out = await json("/api/grade", {
            method: "POST",
            body: JSON.stringify({ studentId, grade, index, action })
        });
        showResult(result, true, "Grade " + action + " applied successfully.");
        loadStudents();
        loadDashboard();
        loadSummary();
    } catch (err) {
        showResult(result, false, escapeHtml(err.message));
    }
}

/* ---------------------------------------------------------------- class summary */
async function loadSummary() {
    try {
        const st = await json("/api/stats");
        setText("sumClassAvg", st.classAverage.toFixed(2));
        setText("sumHighest", st.highestGrade.toFixed(2));
        setText("sumLowest", st.lowestGrade.toFixed(2));
        setText("sumTopStudent", st.topStudentName || "&ndash;");
        setText("sumBottomStudent", st.bottomStudentName || "&ndash;");
        setText("sumNoGrades", st.studentsWithNoGrades);
    } catch (e) {
        console.error("summary", e);
    }
}

/* ---------------------------------------------------------------- utils */
function showResult(el, success, html) {
    el.innerHTML = html;
    el.className = "result-box " + (success ? "result-success" : "result-error");
    el.style.display = "block";
    el.scrollIntoView({ behavior: "smooth", block: "nearest" });
}

function showToast(msg) {
    const toast = document.createElement("div");
    toast.textContent = msg;
    toast.style.cssText = "position:fixed;top:1rem;right:1rem;background:#111827;color:#fff;padding:0.75rem 1rem;border-radius:8px;box-shadow:var(--shadow);z-index:1000;font-size:0.9rem;";
    document.body.appendChild(toast);
    setTimeout(() => toast.remove(), 2500);
}

function escapeHtml(text) {
    if (text == null) return "";
    return String(text)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

function escapeJs(text) {
    return String(text == null ? "" : text).replace(/\\/g, "\\\\").replace(/'/g, "\\'");
}
