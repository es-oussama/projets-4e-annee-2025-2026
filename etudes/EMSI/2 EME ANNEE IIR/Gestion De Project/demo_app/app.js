const data = {
  deliverables: [
    {
      title: "Livrables techniques",
      meta: "Produit numérique",
      items: ["Application mobile React Native", "Plateforme web React", "Backend API Node.js/MongoDB", "Dashboard admin", "Notifications push"]
    },
    {
      title: "Livrables documentaires",
      meta: "Pilotage projet",
      items: ["Plan d'affaires", "Documentation technique", "Manuels FR/AR", "Plan de déploiement", "Stratégie marketing"]
    },
    {
      title: "Livrables de lancement",
      meta: "Go-to-market",
      items: ["MVP fonctionnel", "5,000 utilisateurs pilotes", "50 agronomes partenaires", "Infrastructure cloud déployée"]
    }
  ],
  stakeholders: [
    ["Équipe développement", "Moteur interne", "Haute"],
    ["Direction / fondateurs", "Décision et financement", "Critique"],
    ["Agriculteurs individuels", "Bénéficiaires principaux", "Critique"],
    ["Coopératives agricoles", "Bénéficiaires et relais terrain", "Haute"],
    ["Experts agronomes", "Partenaires métier", "Haute"],
    ["Ministère Agriculture", "Régulateur", "Haute"],
    ["Partenaires technologiques", "Support technique", "Moyenne"]
  ],
  charts: {
    gantt: {
      src: "../Images/AgriSmart_Gantt.png",
      alt: "Diagramme de Gantt AgriSmart MA",
      caption: "Diagramme de Gantt du projet AgriSmart MA"
    },
    pert: {
      src: "../Images/AgriSmart_PERT.png",
      alt: "Réseau PERT AgriSmart MA",
      caption: "Réseau PERT des dépendances du projet"
    },
    resources: {
      src: "../Images/AgriSmart_Resources.png",
      alt: "Vue ressources AgriSmart MA",
      caption: "Allocation des ressources du projet"
    }
  },
  criticalTasks: [
    ["2",  "Kickoff initial",              "2j"],
    ["3",  "Stakeholder interviews",        "5j"],
    ["5",  "Wireframes design",             "10j"],
    ["6",  "Design system",                 "8j"],
    ["28", "Core web features",             "28j"],
    ["29", "Dashboard development",         "20j"],
    ["36", "Bug fixes & optimizations",     "12j"],
    ["42", "Production validation",         "8j"],
    ["47", "Post-launch monitoring",        "10j"]
  ],
  budget: [
    ["Ressources humaines",      62],
    ["Infrastructure & outils",   5.3],
    ["Externes & services",       6.1],
    ["Acquisition utilisateurs", 10.9],
    ["Réserve contingence",      10]
  ],
  phaseCosts: [
    ["Phase 1 : Conception",        "4 semaines",  "380,000 MAD"],
    ["Phase 2 : Développement",     "12 semaines", "1,860,000 MAD"],
    ["Phase 3 : QA / Déploiement",  "4 semaines",  "620,000 MAD"],
    ["Phase 4 : Lancement",         "3 semaines",  "217,000 MAD"]
  ],
  risks: [
    ["R1",  "Staff turnover",                 "Critique", "Packages compétitifs, stock options, onboarding structuré."],
    ["R2",  "Départ key person",              "Critique", "Documentation système et cross-training équipe."],
    ["R3",  "Retards intégration paiements",  "Haute",    "Intégration dès la semaine 1 et partenaire backup."],
    ["R4",  "Complexité agro sous-estimée",   "Haute",    "Consultant agro early et user testing semaine 3."],
    ["R5",  "Faible adoption utilisateurs",   "Critique", "Beta test 5k users et partenariats coopératives."],
    ["R6",  "Issues de sécurité tardives",    "Critique", "Audit sécurité, OWASP, penetration testing."],
    ["R8",  "Financement insuffisant",        "Critique", "Pitches investisseurs et programmes de grants."],
    ["R9",  "Bugs critiques en production",   "Haute",    "QA rigoureux, monitoring 24/7 et rollback plan."],
    ["R12", "Concurrence AgriTech",           "Moyenne",  "Différenciation UX et partenariats terrain."]
  ],
  team: [
    ["Tech Lead",          "Architecture, décisions techniques",          "1"],
    ["Backend Developer",  "API, base de données, logique serveur",       "2"],
    ["Mobile Developer",   "Application React Native",                    "2"],
    ["Web Developer",      "Dashboard web et interface",                  "1"],
    ["UX/UI Designer",     "Design, prototypes, tests utilisateurs",      "1"],
    ["QA Engineer",        "Tests, bugs, qualité",                        "1"],
    ["DevOps Engineer",    "Déploiement, monitoring, cloud",              "1"],
    ["Project Manager",    "Planning, coordination, reporting",           "1"]
  ]
};

/* ---- Counter animation ---- */
function animateCounters() {
  document.querySelectorAll('.metric-value[data-count]').forEach(el => {
    const target = parseInt(el.dataset.count, 10);
    const suffix = el.dataset.suffix || '';
    const duration = 1100;
    const start = performance.now();

    function tick(now) {
      const t = Math.min((now - start) / duration, 1);
      const eased = 1 - Math.pow(1 - t, 3);
      const value = Math.round(target * eased);
      el.textContent = value.toLocaleString('fr-FR') + suffix;
      if (t < 1) requestAnimationFrame(tick);
    }

    requestAnimationFrame(tick);
  });
}

/* ---- View switching ---- */
function setView(viewId) {
  document.querySelectorAll(".view").forEach(view => {
    const isActive = view.id === viewId;
    if (isActive && !view.classList.contains('active')) {
      view.style.animation = 'none';
      view.classList.add('active');
      view.offsetHeight; // reflow to restart animation
      view.style.animation = '';
    } else if (!isActive) {
      view.classList.remove('active');
    }
  });

  document.querySelectorAll(".nav-item").forEach(button => {
    button.classList.toggle("active", button.dataset.view === viewId);
  });

  if (viewId === 'overview') animateCounters();
}

/* ---- Render functions ---- */
function renderDeliverables() {
  const target = document.querySelector("#deliverables");
  target.innerHTML = data.deliverables.map(group => `
    <article class="card">
      <small>${group.meta}</small>
      <h3>${group.title}</h3>
      <ul>${group.items.map(item => `<li>${item}</li>`).join("")}</ul>
    </article>
  `).join("");
}

function renderStakeholders() {
  const target = document.querySelector("#stakeholders");
  const rows = data.stakeholders.map(row => `
    <div class="stakeholder-row">
      <span>${row[0]}</span>
      <span>${row[1]}</span>
      <strong>${row[2]}</strong>
    </div>
  `).join("");
  target.innerHTML = `
    <div class="stakeholder-row header">
      <span>Acteur</span>
      <span>Rôle</span>
      <span>Influence</span>
    </div>
    ${rows}
  `;
}

function renderCriticalTasks() {
  const target = document.querySelector("#criticalTasks");
  target.innerHTML = data.criticalTasks.map(task => `
    <div class="timeline-item">
      <span class="timeline-id">${task[0]}</span>
      <strong>${task[1]}</strong>
      <span>${task[2]}</span>
    </div>
  `).join("");
}

function renderBudget() {
  const target = document.querySelector("#budgetChart");
  target.innerHTML = data.budget.map(item => `
    <div class="budget-row">
      <strong>${item[0]}</strong>
      <div class="bar"><span style="width:${item[1]}%"></span></div>
      <span>${item[1]}%</span>
    </div>
  `).join("");
}

function renderPhaseCosts() {
  const target = document.querySelector("#phaseCosts");
  target.innerHTML = data.phaseCosts.map(item => `
    <div class="phase-card">
      <strong>${item[0]}</strong>
      <p>${item[1]} · <span style="color:var(--accent);font-weight:700">${item[2]}</span></p>
    </div>
  `).join("");
}

function renderRisks(filter = "all") {
  const target = document.querySelector("#riskGrid");
  const visible = data.risks.filter(risk => filter === "all" || risk[2] === filter);
  target.innerHTML = visible.map(risk => `
    <article class="risk-card ${risk[2].toLowerCase()}">
      <span class="badge ${risk[2]}">${risk[0]} · ${risk[2]}</span>
      <h3>${risk[1]}</h3>
      <small>${risk[3]}</small>
    </article>
  `).join("");
}

function renderTeam() {
  const target = document.querySelector("#teamGrid");
  target.innerHTML = data.team.map(role => {
    const initials = role[0].split(/[\s\/]+/).map(w => w[0]).join('').substring(0, 2).toUpperCase();
    return `
    <article class="team-card">
      <div class="team-avatar">${initials}</div>
      <strong>${role[0]}</strong>
      <span class="team-desc">${role[1]}</span>
      <span class="team-count">${role[2]} pers.</span>
    </article>
    `;
  }).join("");
}

/* ---- Event binding ---- */
function bindNavigation() {
  document.querySelectorAll(".nav-item").forEach(button => {
    button.addEventListener("click", () => setView(button.dataset.view));
  });
}

function bindCharts() {
  const image   = document.querySelector("#chartImage");
  const caption = document.querySelector("#chartCaption");
  document.querySelectorAll(".segment").forEach(button => {
    button.addEventListener("click", () => {
      const chart = data.charts[button.dataset.chart];
      document.querySelectorAll(".segment").forEach(s => s.classList.toggle("active", s === button));
      image.src = chart.src;
      image.alt = chart.alt;
      caption.textContent = chart.caption;
    });
  });
}

/* ---- Init ---- */
function init() {
  bindNavigation();
  bindCharts();
  renderDeliverables();
  renderStakeholders();
  renderCriticalTasks();
  renderBudget();
  renderPhaseCosts();
  renderRisks();
  renderTeam();
  document.querySelector("#riskFilter").addEventListener("change", e => renderRisks(e.target.value));
  animateCounters();
}

init();
