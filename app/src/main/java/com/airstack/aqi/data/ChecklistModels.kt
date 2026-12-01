package com.airstack.aqi.data

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class TaskActionKind(val badge: String) {
    YOUTUBE("YouTube"),
    GOOGLE_TASK("Task")
}

@Immutable
@Serializable
data class StudyTaskItem(
    val id: String,
    val date: String,
    val timeLabel: String,
    val paper: String,
    val title: String,
    val note: String,
    val actionUrl: String,
    val actionKind: TaskActionKind,
    val completed: Boolean = false
)

object StudyChecklistCatalog {
    fun defaultTasks(): List<StudyTaskItem> = listOf(
        // Daily recurring medication reminder from Google Tasks
        StudyTaskItem("meds_daily", "2026-12-01", "Daily", "Health", "Meds", "Daily medication", "https://tasks.google.com/task/CjzavMWX5pSdpBpU?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Nov 25 — ESG
        StudyTaskItem("nov25_1", "2026-11-25", "09:00", "ESG", "1. Lecture: ESG Marathon Pt 2 (Ch 18–20) @ 1.6x", "YES Academy ESG Marathon Pt 2 — Risk Mgmt & IR/Audit", "https://www.youtube.com/watch?v=xEE3Silewew", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("nov25_2", "2026-11-25", "11:30", "ESG", "2. Self-Study: Ch 18 Risk (+3pg Amend), Ch 19 IR, Ch 20 Audit", "4.0h core reading", "https://tasks.google.com/task/ieZxSZjWZFHfNOwk?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov25_3", "2026-11-25", "16:00", "ESG", "3. Scanner: Past 5 Attempts Qs on Ch 18–20", "1.5h past exam questions", "https://tasks.google.com/task/P1n01C2TQHh-IXWc?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov25_4", "2026-11-25", "17:30", "ESG", "4. Writing: 1 Full 20M Risk & Audit Answer Block", "1.5h timed writing practice", "https://tasks.google.com/task/9_Pc1uK6AxwwrhcM?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, true),
        StudyTaskItem("nov25_5", "2026-11-25", "20:30", "CSR", "5. CSR Ch 3 Read & Day 1/26 Consistency Check", "30 min + streak log", "https://tasks.google.com/task/EOEKs4FcU1F192tR?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Nov 26 — ESG Cat B
        StudyTaskItem("nov26_1", "2026-11-26", "09:00", "ESG", "1. Lecture: ESG Marathon Cat B Clips @ 1.75x", "Ch 8, 9, 10, 11, 15, 16 (Adv. Chirag Chotrani)", "https://www.youtube.com/watch?v=bHU6HWFiKK0", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("nov26_2", "2026-11-26", "11:30", "ESG", "2. Self-Study: Data Gov, Website, Ethics, Green & Influencers", "4.0h Chirag Sir updated notes", "https://tasks.google.com/task/ZUnxUAwPE_sH7sFZ?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov26_3", "2026-11-26", "16:00", "ESG", "3. Scanner: Past 5 Attempts Qs on ESG Cat B", "1.5h past questions", "https://tasks.google.com/task/9_XQ02qT-n_Yj35M?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov26_4", "2026-11-26", "17:30", "ESG", "4. Writing: 4 Timed Short-Note Qs on ESG Cat B", "1.5h timed 5-mark answers", "https://tasks.google.com/task/nO4QHpIQSa6_VI8T?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov26_5", "2026-11-26", "20:30", "CSR", "5. CSR Ch 4 Read & Day 2/26 Consistency Check", "30 min + streak log", "https://tasks.google.com/task/dCasz3XE66xPd0es?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Nov 27 — ESG Amendments
        StudyTaskItem("nov27_1", "2026-11-27", "09:00", "ESG", "1. Lecture: ESG Dec '26 Amendments (Ch 1 & 2) @ 1.75x", "YES Academy ESG Dec '26 Revision Playlist", "https://www.youtube.com/playlist?list=PLdnYkl0sKIaw", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("nov27_2", "2026-11-27", "11:30", "ESG", "2. Self-Study: Ch 1 (SEC/NYSE 303A) & Ch 2 + Cat C Skim", "4.25h supplement + summary skim", "https://tasks.google.com/task/kDcHAmrwjFWLdzxS?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov27_3", "2026-11-27", "16:00", "ESG", "3. Scanner: Past Qs on Ch 1–2 & Cat C", "1.5h past questions", "https://tasks.google.com/task/K78rSmK13_WlyWU-?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov27_4", "2026-11-27", "17:30", "ESG", "4. Writing: 2 Amendment-Based Answers (SEC & NYSE 303A)", "1.25h timed writing", "https://tasks.google.com/task/jyZzO5Il0I_waPpj?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov27_5", "2026-11-27", "20:30", "CSR", "5. CSR Ch 5 Read & Day 3/26 Consistency Check", "Completes CSR Part A core reading", "https://tasks.google.com/task/0I4moFNbtXf3Dalr?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Nov 28 — Drafting Ch 4–5
        StudyTaskItem("nov28_1", "2026-11-28", "09:00", "Drafting", "1. Lecture: Drafting Marathon (Ch 4–5) @ 1.5x", "YES Academy Drafting Dec '26 Marathon (CS Vikas Vohra)", "https://www.youtube.com/watch?v=JBB1uRYZiCw", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("nov28_2", "2026-11-28", "11:30", "Drafting", "2. Self-Study: Ch 4–5 Theory + Drafts & Synopsis Clauses", "3.0h Sale, Lease, Mortgage, Gift, Trust, PoA", "https://tasks.google.com/task/jubYu8_2LtlRIuht?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov28_3", "2026-11-28", "15:30", "Drafting", "3. Scanner: Sambhav Q&A Book Ch 4–5", "1.25h past theory & drafting Qs", "https://tasks.google.com/task/YnNE70fEfNTna9XL?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov28_4", "2026-11-28", "17:00", "Drafting", "4. Writing: Draft 5 Representative Deeds", "2.75h Sale, Lease, Mortgage, Trust, PoA", "https://tasks.google.com/task/M_QLeAGlkjIogAYK?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov28_5", "2026-11-28", "20:30", "CSR", "5. CSR Ch 6–7 Read & Day 4/26 Consistency Check", "45 min + streak log", "https://tasks.google.com/task/wmYh7AyRyAqmvRU4?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Nov 29 — Drafting Ch 6 & 3
        StudyTaskItem("nov29_1", "2026-11-29", "09:00", "Drafting", "1. Lecture: Drafting Marathon (Ch 6 & Ch 3) @ 1.5x", "Companies Act agreements & Resolutions (Vikas Vohra)", "https://www.youtube.com/watch?v=JBB1uRYZiCw", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("nov29_2", "2026-11-29", "11:30", "Drafting", "2. Self-Study: Ch 6 (SHA/SSA/JV/Slump Sale) & Ch 3", "3.0h Synopsis Book", "https://tasks.google.com/task/PMpejYcjAFzfwEuw?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov29_3", "2026-11-29", "15:30", "Drafting", "3. Scanner: Sambhav Q&A Book Ch 6 & Ch 3", "1.25h past questions", "https://tasks.google.com/task/qA0TOjs-NdYysvSD?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov29_4", "2026-11-29", "17:00", "Drafting", "4. Writing: 4 Resolutions + SHA & Slump Sale", "2.75h timed drafting", "https://tasks.google.com/task/QFioz8LyjXaVH_kx?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov29_5", "2026-11-29", "20:30", "CSR", "5. CSR Ch 8–9 Read & Day 5/26 Consistency Check", "45 min + streak log", "https://tasks.google.com/task/7Y5BTueaS3xiMok9?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Nov 30 — Drafting Part B
        StudyTaskItem("nov30_1", "2026-11-30", "09:00", "Drafting", "1. Lecture: Drafting Study Plan & Part B Pleadings Clip", "Vikas Sir's Drafting Resource Guide", "https://www.youtube.com/watch?v=HAI4fKjvA6o", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("nov30_2", "2026-11-30", "11:30", "Drafting", "2. Self-Study: Part B Handwritten Notes + Saransh Cases", "3.25h Ch 12, 11, 13, 14", "https://tasks.google.com/task/C-dOGpwBfpHK1BNh?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov30_3", "2026-11-30", "15:30", "Drafting", "3. Scanner: Sambhav Part B Past Questions", "1.25h Pleadings, Appearances, Compounding", "https://tasks.google.com/task/Sq32ZcPH604oDhdY?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov30_4", "2026-11-30", "17:00", "Drafting", "4. Writing: 3 Pleadings/NCLT Petitions + 2 Theory Qs", "2.5h timed writing", "https://tasks.google.com/task/yWAHbcdrKv1TYnbC?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("nov30_5", "2026-11-30", "20:30", "CSR", "5. CSR Ch 10–11 Read & Day 6/26 Consistency Check", "45 min + Week 1 consistency", "https://tasks.google.com/task/9MlVqorEJTFyYg0G?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 01 — Drafting Amendments & Ch 7–8
        StudyTaskItem("dec01_1", "2026-12-01", "09:00", "Drafting", "1. Lecture: Drafting Amendments & Ch 7–8 Revision @ 1.5x", "YES Academy Drafting Dec '26", "https://www.youtube.com/watch?v=JBB1uRYZiCw", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec01_2", "2026-12-01", "11:30", "Drafting", "2. Self-Study: Handwritten Notes Ch 7–8 + Ch 1, 2, 9, 10", "3.5h Documents, Fowler's, Opinions, SCN Replies", "https://tasks.google.com/task/3FvupM7OrqJQggR0?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec01_3", "2026-12-01", "15:30", "Drafting", "3. Scanner: Remaining Sambhav Q&A Book", "1.5h Part A remaining questions", "https://tasks.google.com/task/ZU1Ewe0K22q16xvN?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec01_4", "2026-12-01", "17:00", "Drafting", "4. Writing: Legal Opinion + SCN Reply + 3 Commercial Drafts", "2.25h timed drafting", "https://tasks.google.com/task/wuIC5CEf64BaRZEF?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec01_5", "2026-12-01", "20:30", "CSR", "5. CSR Ch 12–13 Read & Day 7/26 Consistency Check", "45 min + streak log", "https://tasks.google.com/task/c6hQVYKgymNrRr9W?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 02 — CMADD Pt 1 (Ch 8, 16, 9)
        StudyTaskItem("dec02_1", "2026-12-02", "09:00", "CMADD", "1. Lecture: DD Marathon Pt 1 (Ch 8, 16, 9) @ 1.6x", "YES Academy DD Marathon Dec '26 (CS Muskan Gupta)", "https://www.youtube.com/watch?v=a90x8Wjxhzk", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec02_2", "2026-12-02", "12:30", "CMADD", "2. Self-Study: CSAS-1 to 4 & Due Diligence Checklists", "3.75h Ch 8, 16, 9", "https://tasks.google.com/task/fIq3zY5NwYO_UTCq?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec02_3", "2026-12-02", "16:30", "CMADD", "3. Scanner: Past 5 Attempts Qs on Ch 8, 16, 9", "1.5h Secretarial Standards & DD", "https://tasks.google.com/task/xsjeuJEkgLvZE0HP?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec02_4", "2026-12-02", "18:00", "CMADD", "4. Writing: 4 Timed 5M Answers on Ch 8, 16, 9", "1.25h timed writing", "https://tasks.google.com/task/HSTOh3sgfzYOilnU?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec02_5", "2026-12-02", "20:30", "CSR", "5. CSR Ch 14 Read & Day 8/26 Consistency Check", "30 min + streak log", "https://tasks.google.com/task/XlNRwdMFaf8JYNsF?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 03 — CMADD Pt 1 (Ch 12, 13, 7)
        StudyTaskItem("dec03_1", "2026-12-03", "09:00", "CMADD", "1. Lecture: DD Marathon Pt 1 (Ch 12, 13, 7) @ 1.6x", "YES Academy DD Marathon Dec '26 (CS Muskan Gupta)", "https://www.youtube.com/watch?v=a90x8Wjxhzk", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec03_2", "2026-12-03", "12:30", "CMADD", "2. Self-Study: MR-3, Reg 24A, Audit Reporting & Ch 7", "3.75h Secretarial Audit & Remedies", "https://tasks.google.com/task/QnaiQcfQdMx2hNIA?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec03_3", "2026-12-03", "16:30", "CMADD", "3. Scanner: Past Qs on Ch 12, 13, 7", "1.5h Secretarial Audit & Compounding", "https://tasks.google.com/task/TaBxqZmIjZysXY3Y?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec03_4", "2026-12-03", "18:00", "CMADD", "4. Writing: Draft Modified Audit Opinion + 3 Timed Qs", "1.25h qualified MR-3 observation", "https://tasks.google.com/task/SHAv7Y0t0WsezRi_?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec03_5", "2026-12-03", "20:30", "CSR", "5. CSR Ch 15 Read & Day 9/26 Consistency Check", "30 min + streak log", "https://tasks.google.com/task/AAEpSeYrvPzNXcgM?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 04 — CMADD Pt 2 (Cat 2)
        StudyTaskItem("dec04_1", "2026-12-04", "09:00", "CMADD", "1. Lecture: DD Marathon Pt 2 (Cat 2 Ch 1–4, 6, 15) @ 1.6x", "YES Academy Dec '26 Marathon Playlist", "https://www.youtube.com/playlist?list=PLdnYkl0sKIaw", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec04_2", "2026-12-04", "12:30", "CMADD", "2. Self-Study: Fast Ch 1–4 + Deep Ch 6 (454) & Ch 15", "3.75h Penalties & Peer Review", "https://tasks.google.com/task/PWhkhihLX3w_PJNX?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec04_3", "2026-12-04", "16:30", "CMADD", "3. Scanner: Past 5 Attempts Qs on CMADD Cat 2", "1.5h past questions", "https://tasks.google.com/task/FjlZ5nO12zrgGPKd?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec04_4", "2026-12-04", "18:00", "CMADD", "4. Writing: 4 Timed 5M Answers on Cat 2", "1.25h Sec 454 & Peer Review", "https://tasks.google.com/task/Jx49nwpJhRujvXp7?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec04_5", "2026-12-04", "20:30", "CSR", "5. CSR Ch 16 & Master Index Tabs + Day 10/26 Check", "30 min + streak log", "https://tasks.google.com/task/u1CuU8mLhW9qTZ3P?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 05 — CMADD Cat 3 + CSR June '26 Mock
        StudyTaskItem("dec05_1", "2026-12-05", "09:00", "CMADD", "1. Lecture: DD Marathon Pt 2 (Cat 3: Ch 5, 10, 11, 14) @ 1.75x", "YES Academy Dec '26 Marathon Playlist", "https://www.youtube.com/playlist?list=PLdnYkl0sKIaw", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec05_2", "2026-12-05", "11:30", "CMADD", "2. Self-Study: Rote-Drill DD Cat 3 + CSR Index Audit", "3.5h Ethics, CSAS-2, Sec 138", "https://tasks.google.com/task/AQWMsNJCbyKL0vci?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec05_3", "2026-12-05", "15:00", "CMADD", "3. Scanner: Past Qs on CMADD Cat 3", "1.0h past questions", "https://tasks.google.com/task/eZbYBVE8lKJ5G7r1?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec05_4", "2026-12-05", "16:30", "CSR Mock", "4. Writing: Full 3-Hr Timed CSR June '26 Paper + 2 DD Qs", "3.5h reverse-order rule #1", "https://tasks.google.com/task/lM-VHHRwxizHUR3X?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec05_5", "2026-12-05", "20:30", "Log", "5. G1 Core Pass Wrap & Day 11/26 Consistency Check", "Audit CSR mock timing gaps", "https://tasks.google.com/task/p_c6HlB3Vzru4B8s?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 06 — SMCF Strategic Management
        StudyTaskItem("dec06_1", "2026-12-06", "09:00", "SMCF", "1. Lecture: SMCF SM Marathon Complete (Ch 1–6) @ 1.75x", "YES Academy SMCF SM Dec '26 (CS Vaibhav Chitlangia)", "https://www.youtube.com/watch?v=839ko0Y-Zyc", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec06_2", "2026-12-06", "14:00", "SMCF", "2. Self-Study: SM Ch 1–6 Frameworks & Notes", "3.0h PESTLE, Porter, BCG, GE, Ansoff, 7S", "https://tasks.google.com/task/6Ze0Yh9-Nxp2_7Cm?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec06_3", "2026-12-06", "17:00", "SMCF", "3. Scanner: All 5 Attempts SM Past Qs", "1.25h new-syllabus attempts", "https://tasks.google.com/task/QwvkxZlc0o-2ljkW?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec06_4", "2026-12-06", "18:30", "SMCF", "4. Writing: 4 Timed Case-Study SM Answers", "1.25h SM matrices & strategy", "https://tasks.google.com/task/CUGA-cOm6qCaj-B_?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec06_5", "2026-12-06", "20:30", "IBLP", "5. IBLP Non-Common Ch Read & Day 12/26 Check", "30 min + streak log", "https://tasks.google.com/task/QhF9HaPpN0V3HFxX?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 07 — SMCF CF Pt 1
        StudyTaskItem("dec07_1", "2026-12-07", "09:00", "SMCF", "1. Lecture: SMCF CF Marathon (Ch 8, 11, 12) + Amendments", "YES Academy Dec '26 Marathon Playlist", "https://www.youtube.com/playlist?list=PLdnYkl0sKIaw", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec07_2", "2026-12-07", "12:45", "SMCF", "2. Self-Study: ICDR Limits, AIF Rules & Debt Formulas", "3.5h Ch 8, 11, 12", "https://tasks.google.com/task/grE-2Me-bUHDrY6b?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec07_3", "2026-12-07", "16:30", "SMCF", "3. Scanner: Past Qs on ICDR, AIF & Debt", "1.5h past Qs & numericals", "https://tasks.google.com/task/jF8N2X2sXbbxXLa4?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec07_4", "2026-12-07", "18:00", "SMCF", "4. Writing: Solve 6 Timed Debt & CF Numericals", "1.75h Cost of Capital & Leverage", "https://tasks.google.com/task/CNjIgQfsTBy-vOsF?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec07_5", "2026-12-07", "20:30", "IBLP", "5. IBLP Non-Common Ch Read & Day 13/26 Check", "30 min + streak log", "https://tasks.google.com/task/S1f-H-drv-7g-pIy?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 08 — SMCF CF Pt 2
        StudyTaskItem("dec08_1", "2026-12-08", "09:00", "SMCF", "1. Lecture: SMCF CF Marathon Pt 2 (Cat B & C) @ 1.75x", "YES Academy Dec '26 Marathon Playlist", "https://www.youtube.com/playlist?list=PLdnYkl0sKIaw", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec08_2", "2026-12-08", "12:15", "SMCF", "2. Self-Study: REIT/InvIT, FDI/ODI, Intermediaries + Cat C", "3.75h Ch 9, 10, 16, 17", "https://tasks.google.com/task/VZKh67H6Aw81jIBB?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec08_3", "2026-12-08", "16:15", "SMCF", "3. Scanner: Past Qs on SMCF Cat B", "1.5h REITs, InvITs, FEMA", "https://tasks.google.com/task/1Q_EpohO2OHtfieC?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec08_4", "2026-12-08", "17:45", "SMCF", "4. Writing: 4 Timed 5M Answers on SMCF Cat B", "1.5h REIT/InvIT & FDI/ODI", "https://tasks.google.com/task/EQf6owCZCPpeMV4F?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec08_5", "2026-12-08", "20:30", "IBLP", "5. IBLP Bare Act Tabbing Start & Day 14/26 Check", "30 min + streak log", "https://tasks.google.com/task/92908Gk4zcfJEFp_?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 09 — CRVI Restructuring
        StudyTaskItem("dec09_1", "2026-12-09", "09:00", "CRVI", "1. Lecture: CRVI Restructuring Marathon (Ch 1, 2, 4, 6–8)", "YES Academy CRVI CR Dec '26 (CS Vaibhav Chitlangia)", "https://www.youtube.com/watch?v=Qzum_IzVuvQ", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec09_2", "2026-12-09", "13:30", "CRVI", "2. Self-Study: Takeover, Mergers, Ind AS 103, Tax & CCI", "3.25h core chapters", "https://tasks.google.com/task/DyJXwXAIc7_Nt7tI?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec09_3", "2026-12-09", "17:00", "CRVI", "3. Scanner: Past Qs on CRVI Ch 1, 2, 4, 6–8", "1.25h open offers & NCLT schemes", "https://tasks.google.com/task/2wbUj8phNixfCfF1?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec09_4", "2026-12-09", "18:15", "CRVI", "4. Writing: 4 Timed Practical Case Qs", "1.5h SAST triggers & Merger tax", "https://tasks.google.com/task/2WdNo3386haSgA8v?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec09_5", "2026-12-09", "20:30", "IBLP", "5. IBLP Non-Common Ch Read & Day 15/26 Check", "30 min + streak log", "https://tasks.google.com/task/oXsJIRcFx5CTlbhW?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 10 — CRVI Valuation
        StudyTaskItem("dec10_1", "2026-12-10", "09:00", "CRVI", "1. Lecture: CRVI Valuation Practicals & CR Amendments", "YES Academy CRVI Valuation Practicals", "https://www.youtube.com/watch?v=vhyMrJCOEY4", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec10_2", "2026-12-10", "12:45", "CRVI", "2. Self-Study: Valuation Methods + Sec 233 Fast Track", "3.25h DCF, Multiples, NAV, Swap Ratio", "https://tasks.google.com/task/EIN2cNE2trlv4oea?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec10_3", "2026-12-10", "16:15", "CRVI", "3. Scanner: Valuation Past Numericals", "1.5h Swap Ratio & DCF", "https://tasks.google.com/task/NIGejcXoVcSD7V0e?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec10_4", "2026-12-10", "17:45", "CRVI", "4. Writing: Solve 6 Valuation Numericals Timed", "2.0h timed numericals", "https://tasks.google.com/task/No3WyvbP70dxYdso?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec10_5", "2026-12-10", "20:30", "IBLP", "5. IBLP Non-Common Ch Read & Day 16/26 Check", "30 min + streak log", "https://tasks.google.com/task/ahwahJROpJD2I6CY?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 11 — CRVI IBC Pt 1
        StudyTaskItem("dec11_1", "2026-12-11", "09:00", "CRVI", "1. Lecture: CRVI IBC Marathon Pt 1 (Ch 14–16, 18–20)", "YES Academy CRVI Insolvency IBC Dec '26", "https://www.youtube.com/watch?v=C1sSuO-HNes", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec11_2", "2026-12-11", "13:30", "CRVI", "2. Self-Study: CIRP, CoC, Liquidation Sec 53 & IBC '26", "3.25h IBC Core + Amendments", "https://tasks.google.com/task/iNWEJ0BNgFu6VQau?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec11_3", "2026-12-11", "17:00", "CRVI", "3. Scanner: Past 5 Attempts Qs on IBC Core", "1.25h CIRP timelines & Sec 29A", "https://tasks.google.com/task/ALnrwc0D2UaRCVBE?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec11_4", "2026-12-11", "18:15", "CRVI", "4. Writing: 4 Case-Law Backed IBC Answers Timed", "1.5h ArcelorMittal, Essar, Swiss Ribbons", "https://tasks.google.com/task/jrkPwg2s5NY-vf8v?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec11_5", "2026-12-11", "20:30", "IBLP", "5. IBLP Non-Common Ch Read & Day 17/26 Check", "30 min + streak log", "https://tasks.google.com/task/0wOmVKlvhUW-AR9M?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 12 — CRVI IBC Pt 2
        StudyTaskItem("dec12_1", "2026-12-12", "09:00", "CRVI", "1. Lecture: CRVI IBC Marathon Pt 2 (Remaining 3.5h)", "YES Academy CRVI Insolvency IBC Dec '26", "https://www.youtube.com/watch?v=C1sSuO-HNes", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec12_2", "2026-12-12", "11:45", "CRVI", "2. Self-Study: Winding Up (271), Strike Off (248), SARFAESI", "3.5h Ch 17, 21–25", "https://tasks.google.com/task/lMlbn8Yxyb9nH34q?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec12_3", "2026-12-12", "15:30", "CRVI", "3. Scanner: Past Qs on Winding Up, Strike Off & SARFAESI", "1.5h past exam Qs", "https://tasks.google.com/task/9Wg3joTFPbf2x6G8?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec12_4", "2026-12-12", "17:00", "CRVI", "4. Writing: 4 Timed 5M Answers on CRVI Part III", "1.5h Liquidation, Strike Off, PPIRP", "https://tasks.google.com/task/-9b-GxWcnbG0f24V?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec12_5", "2026-12-12", "20:00", "IBLP", "5. Tab IBLP Core in Master Index & Day 18/26 Check", "1.25h Corporate IBC + Amendments", "https://tasks.google.com/task/POUdLSwU5GRIq0DR?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 13 — IBLP Open Book & Mock
        StudyTaskItem("dec13_1", "2026-12-13", "09:00", "IBLP", "1. Lecture: IBC Paper Solving & Last Shot Revision @ 1.75x", "Vaibhav Sir IBC Paper Solving", "https://www.youtube.com/watch?v=cEaUIi1-sqo", TaskActionKind.YOUTUBE, false),
        StudyTaskItem("dec13_2", "2026-12-13", "11:00", "IBLP", "2. Self-Study: 7 Non-Common Ch + Master Index & Case Sheet", "3.75h Individual/Firm Insolvency, FSPs, IP Ethics", "https://tasks.google.com/task/nYVhE60-_FniVKX_?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec13_3", "2026-12-13", "15:00", "IBLP", "3. Scanner: IBLP June '26 & Dec '25 Open-Book Qs", "1.0h exact Bare Act lookup", "https://tasks.google.com/task/0uqDxHO8ilSgt5ul?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec13_4", "2026-12-13", "16:30", "IBLP Mock", "4. Writing: Full 3-Hr Timed IBLP June '26 Paper", "3.0h open-book timed mock", "https://tasks.google.com/task/31yoQ3ml-_sxARmV?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec13_5", "2026-12-13", "20:30", "Log", "5. G2 Core Pass Wrap & Day 19/26 Consistency Check", "Audit IBLP mock lookup speed", "https://tasks.google.com/task/meSox-UmJm3Q0D17?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 14 — CMADD Rev 2 + CSR Dec '25 Mock
        StudyTaskItem("dec14_1", "2026-12-14", "09:00", "CMADD", "1. Revision: CMADD Cat 1 & Cat 3 Rote Lists", "4.0h CSAS, DD, MR-3, Reg 24A", "https://tasks.google.com/task/Y_whtdiwGdAGrAlM?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec14_2", "2026-12-14", "13:30", "CMADD", "2. Scanner: CMADD High-Yield Past Qs Skim", "1.5h Secretarial Audit & Sec 454", "https://tasks.google.com/task/ROhGRHVCWwq3MZBK?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec14_3", "2026-12-14", "15:15", "CSR", "3. Open-Book: CSR Cat B/C Master Index Audit", "1.0h verify page numbers & tabs", "https://tasks.google.com/task/Zy_Qk6JQ0_nLMVwn?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec14_4", "2026-12-14", "16:30", "CSR Mock", "4. Writing: Full 3-Hr Timed CSR Dec '25 Paper + 2 DD Qs", "3.5h reverse-order rule #2", "https://tasks.google.com/task/vHlSF2c41hZlFaGa?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec14_5", "2026-12-14", "20:30", "Log", "5. Patch CSR Index Gaps & Day 20/26 Consistency Check", "Mock audit + streak log", "https://tasks.google.com/task/ZvrD4-Ph-NlrKTfB?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 15 — CRVI Rev 2 + IBLP Drill
        StudyTaskItem("dec15_1", "2026-12-15", "09:00", "CRVI", "1. Revision: Takeover, Mergers, IBC '26 & Valuation Formulas", "4.0h second revision", "https://tasks.google.com/task/T4Ap9564EokRXr1c?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec15_2", "2026-12-15", "13:30", "CRVI", "2. Scanner: CRVI High-Frequency Practical Qs Skim", "1.5h SAST, Sec 230–234, Waterfall", "https://tasks.google.com/task/5EACmBPuLk9fu5Xc?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec15_3", "2026-12-15", "15:15", "IBLP", "3. Open-Book: IBLP Case Law Compendium Audit", "1.0h verify Bare Act tabs", "https://tasks.google.com/task/Q3Xa9qazAtyYqrEr?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec15_4", "2026-12-15", "16:30", "CRVI+IBLP", "4. Writing: CRVI 50M Half-Paper + IBLP 50M Drill", "3.5h timed split mock", "https://tasks.google.com/task/1IjnJdpMhVD5LBaj?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec15_5", "2026-12-15", "20:30", "Log", "5. Day 21/26 Consistency Check", "Verify formula sheet accuracy", "https://tasks.google.com/task/Se7XzFX29jJY3z7g?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 16 — Drafting Rev 2 + Mock
        StudyTaskItem("dec16_1", "2026-12-16", "09:00", "Drafting", "1. Revision: Synopsis Book + Part B Notes + Saransh", "4.0h all draft structures", "https://tasks.google.com/task/w75p2RHlOph9U05y?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec16_2", "2026-12-16", "13:30", "Drafting", "2. Scanner: Sambhav Q&A Book Rapid Skim", "1.5h high-frequency Qs", "https://tasks.google.com/task/SFRuJp_QyQSOMIBq?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec16_3", "2026-12-16", "15:15", "CSR", "3. Open-Book: CSR June '25 & Dec '24 Past Qs Index Check", "1.0h rapid lookup drill", "https://tasks.google.com/task/otbMGXco2nbamv1-?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec16_4", "2026-12-16", "16:30", "Drafting Mock", "4. Writing: Full 3-Hr Timed Drafting June '26 Paper", "3.5h 100-mark exam timer", "https://tasks.google.com/task/rCDOhkP_YwIQWi63?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec16_5", "2026-12-16", "20:30", "Log", "5. Day 22/26 Consistency Check", "Review draft clause completeness", "https://tasks.google.com/task/MjUyjpstvKWYF9uU?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),

        // Dec 17 — SMCF Rev 2 + Mock
        StudyTaskItem("dec17_1", "2026-12-17", "09:00", "SMCF", "1. Revision: SM Ch 1–6 + ICDR + AIF + Debt Formulas", "4.0h second revision", "https://tasks.google.com/task/HvaZlqiv1dfDmWuf?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec17_2", "2026-12-17", "13:30", "SMCF", "2. Scanner: SMCF Practicals & Case Qs Skim", "1.5h SM cases + Debt numericals", "https://tasks.google.com/task/GCr6l5BhUBlfDD01?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec17_3", "2026-12-17", "15:15", "IBLP", "3. Open-Book: IBLP June '25 & Dec '24 Past Qs Index Check", "1.0h rapid lookup check", "https://tasks.google.com/task/iGn2u-RnEa_DqSvI?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec17_4", "2026-12-17", "16:30", "SMCF Mock", "4. Writing: Full 3-Hr Timed SMCF Past Paper", "3.5h 100-mark exam timer", "https://tasks.google.com/task/zts2Hkv0kOiixz8K?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false),
        StudyTaskItem("dec17_5", "2026-12-17", "20:30", "Log", "5. Day 23/26 Consistency Check", "Review calculation speed", "https://tasks.google.com/task/upgSTLqEoyeSO4d7?sa=DLSA_GEMINI&authuser=skray9403%40gmail.com", TaskActionKind.GOOGLE_TASK, false)
    )
}
