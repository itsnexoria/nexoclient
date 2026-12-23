/* ==========================================================================
   Nexo Client — site interactions
   ========================================================================== */
(function () {
  "use strict";

  const MODULES = Array.isArray(window.NEXO_MODULES) ? window.NEXO_MODULES : [];
  const CATEGORY_ORDER = ["Combat", "Movement", "Render", "Player", "Client"];
  const CATEGORY_META = {
    Combat: { icon: "i-combat", color: "#ff7a59" },
    Movement: { icon: "i-movement", color: "#56d8ff" },
    Render: { icon: "i-render", color: "#c8ff4d" },
    Player: { icon: "i-player", color: "#c792ff" },
    Client: { icon: "i-client", color: "#ffd166" }
  };
  const THEMES = [
    { id: "nexo", name: "Nexo" },
    { id: "ocean", name: "Ocean" },
    { id: "sunset", name: "Sunset" },
    { id: "forest", name: "Forest" },
    { id: "cherry", name: "Cherry" },
    { id: "mono", name: "Mono" },
    { id: "rainbow", name: "Rainbow" }
  ];
  const FEATURED = [
    "Aimbot", "KillAura", "GoTo", "ElytraBot", "Esp",
    "BlockSearch", "AutoTotem", "Macros", "Velocity", "Scaffold", "Radar", "Panic"
  ];
  const INITIAL_ON = [
    "Aimbot", "AutoTotem", "AutoSprint", "GoTo", "Esp", "AutoTool", "Client", "Macros"
  ];
  const PAGE_SIZE = 9;

  const $ = (selector, root) => (root || document).querySelector(selector);
  const $$ = (selector, root) => Array.from((root || document).querySelectorAll(selector));

  function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, (char) => ({
      "&": "&amp;",
      "<": "&lt;",
      ">": "&gt;",
      "\"": "&quot;",
      "'": "&#39;"
    })[char]);
  }

  function icon(id) {
    return '<svg class="icon" aria-hidden="true"><use href="#' + id + '"></use></svg>';
  }

  /* Header ----------------------------------------------------------------- */
  function initHeader() {
    const header = $(".site-header");
    const toggle = $("#nav-toggle");
    const nav = $("#primary-nav");
    if (!header || !toggle || !nav) return;

    const setOpen = (open) => {
      nav.classList.toggle("is-open", open);
      toggle.setAttribute("aria-expanded", String(open));
      toggle.setAttribute("aria-label", open ? "Close menu" : "Open menu");
    };

    toggle.addEventListener("click", () => setOpen(!nav.classList.contains("is-open")));

    nav.addEventListener("click", (event) => {
      if (event.target.closest("a")) setOpen(false);
    });

    document.addEventListener("click", (event) => {
      if (!nav.classList.contains("is-open")) return;
      if (nav.contains(event.target) || toggle.contains(event.target)) return;
      setOpen(false);
    });

    document.addEventListener("keydown", (event) => {
      if (event.key === "Escape" && nav.classList.contains("is-open")) {
        setOpen(false);
        toggle.focus();
      }
    });

    window.addEventListener("resize", () => {
      if (window.innerWidth > 860) setOpen(false);
    });

    const onScroll = () => header.classList.toggle("is-scrolled", window.scrollY > 8);
    window.addEventListener("scroll", onScroll, { passive: true });
    onScroll();
  }

  /* Reveal on scroll ------------------------------------------------------- */
  function initReveal() {
    const elements = $$(".reveal");
    const reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    if (reduced || !("IntersectionObserver" in window)) {
      elements.forEach((el) => el.classList.add("is-visible"));
      return;
    }

    const observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return;
        entry.target.classList.add("is-visible");
        observer.unobserve(entry.target);
      });
    }, { threshold: 0.08, rootMargin: "0px 0px -36px 0px" });

    elements.forEach((el) => observer.observe(el));
  }

  /* Card spotlight --------------------------------------------------------- */
  function initSpotlight() {
    if (!window.matchMedia("(hover: hover) and (pointer: fine)").matches) return;

    $$(".bento-card").forEach((card) => {
      card.addEventListener("pointermove", (event) => {
        const rect = card.getBoundingClientRect();
        card.style.setProperty("--mx", (event.clientX - rect.left) + "px");
        card.style.setProperty("--my", (event.clientY - rect.top) + "px");
      });
    });
  }

  /* ClickGUI preview ------------------------------------------------------- */
  function initGui() {
    const gui = $("#gui-demo");
    const tabsEl = $("#gui-tabs");
    const listEl = $("#gui-list");
    const paneTitle = $("#gui-pane-title");
    const paneCount = $("#gui-pane-count");
    const detailEl = $("#gui-detail");
    const themeBtn = $("#gui-theme-btn");
    const themeName = $("#gui-theme-name");
    const themePicker = $("#theme-picker");
    if (!gui || !tabsEl || !listEl || !detailEl) return;

    const byCategory = {};
    CATEGORY_ORDER.forEach((category) => {
      byCategory[category] = MODULES.filter((mod) => mod.category === category);
    });
    const byName = new Map(MODULES.map((mod) => [mod.name, mod]));

    const enabled = new Set(INITIAL_ON.filter((name) => byName.has(name)));
    let activeCategory = CATEGORY_ORDER[0];
    let selectedName = (byCategory[activeCategory][0] || {}).name || "";
    let themeIndex = 0;

    function renderTabs() {
      tabsEl.innerHTML = CATEGORY_ORDER.map((category) => {
        const meta = CATEGORY_META[category];
        const count = byCategory[category].length;
        const active = category === activeCategory;
        return '<button class="gui-tab" type="button" data-cat="' + category + '" aria-pressed="' + active + '">' +
          icon(meta.icon) +
          "<span>" + category + "</span>" +
          '<span class="tab-count">' + count + "</span>" +
          "</button>";
      }).join("");
    }

    function renderList() {
      const modules = byCategory[activeCategory] || [];
      paneTitle.textContent = activeCategory;
      paneCount.textContent = String(modules.length);

      listEl.innerHTML = modules.map((mod) => {
        const isOn = enabled.has(mod.name);
        const isSelected = mod.name === selectedName;
        return '<div class="gui-row' + (isOn ? " is-on" : "") + (isSelected ? " is-selected" : "") + '" data-name="' + mod.name + '">' +
          '<button class="gui-row-main" type="button" data-select="' + mod.name + '" aria-pressed="' + isSelected + '">' +
            '<span class="row-dot" aria-hidden="true"></span>' +
            '<span class="row-name">' + escapeHtml(mod.name) + "</span>" +
          "</button>" +
          '<button class="gui-toggle" type="button" role="switch" aria-checked="' + isOn + '" aria-label="' + escapeHtml(mod.name) + ' enabled" data-toggle="' + mod.name + '"></button>' +
          "</div>";
      }).join("");
      listEl.scrollTop = 0;
    }

    function renderDetail() {
      const mod = byName.get(selectedName);
      if (!mod) {
        detailEl.innerHTML = "";
        return;
      }
      const isOn = enabled.has(selectedName);
      const options = (mod.options || []).slice(0, 3);

      detailEl.innerHTML =
        '<div class="detail-meta">' +
          "<span>Settings / " + escapeHtml(mod.category) + "</span>" +
          '<span class="detail-state' + (isOn ? " is-on" : "") + '">' + (isOn ? "Active" : "Idle") + "</span>" +
        "</div>" +
        '<p class="detail-title">' + escapeHtml(mod.name) + "</p>" +
        '<p class="detail-desc">' + escapeHtml(mod.desc) + "</p>" +
        '<div class="detail-options">' +
          options.map((option) =>
            '<div class="detail-option">' +
              '<span class="opt-name">' + escapeHtml(option.name) + "</span>" +
              '<span class="opt-value">' + escapeHtml(option.default) + "</span>" +
            "</div>"
          ).join("") +
        "</div>" +
        '<div class="detail-foot">' +
          '<span class="detail-chip detail-chip-accent">Hold Bind</span>' +
          '<span class="detail-chip">Show In List</span>' +
          '<span class="detail-chip">Favorite</span>' +
        "</div>";
    }

    function selectModule(name) {
      if (!byName.has(name)) return;
      selectedName = name;
      $$(".gui-row", listEl).forEach((row) => {
        const selected = row.dataset.name === name;
        row.classList.toggle("is-selected", selected);
        const button = $(".gui-row-main", row);
        if (button) button.setAttribute("aria-pressed", String(selected));
      });
      renderDetail();
    }

    function toggleModule(name) {
      if (enabled.has(name)) enabled.delete(name);
      else enabled.add(name);

      const row = $$(".gui-row", listEl).find((item) => item.dataset.name === name);
      if (row) {
        const isOn = enabled.has(name);
        row.classList.toggle("is-on", isOn);
        const toggle = $(".gui-toggle", row);
        if (toggle) toggle.setAttribute("aria-checked", String(isOn));
      }
      if (selectedName === name) renderDetail();
    }

    function setCategory(category) {
      if (!byCategory[category]) return;
      activeCategory = category;
      $$(".gui-tab", tabsEl).forEach((tab) => {
        tab.setAttribute("aria-pressed", String(tab.dataset.cat === category));
      });
      const modules = byCategory[category];
      if (!modules.some((mod) => mod.name === selectedName)) {
        selectedName = modules.length ? modules[0].name : "";
      }
      renderList();
      renderDetail();
    }

    function applyTheme(id) {
      const index = THEMES.findIndex((theme) => theme.id === id);
      if (index < 0) return;
      themeIndex = index;
      const theme = THEMES[index];
      gui.dataset.theme = theme.id;
      themeName.textContent = theme.name;
      themeBtn.setAttribute("aria-label", "Cycle ClickGUI theme, current theme " + theme.name);

      if (themePicker) {
        $$(".theme-swatch", themePicker).forEach((button) => {
          const active = button.dataset.theme === theme.id;
          button.classList.toggle("is-active", active);
          button.setAttribute("aria-pressed", String(active));
        });
      }
    }

    tabsEl.addEventListener("click", (event) => {
      const tab = event.target.closest(".gui-tab");
      if (tab) setCategory(tab.dataset.cat);
    });

    listEl.addEventListener("click", (event) => {
      const row = event.target.closest(".gui-row");
      if (!row) return;
      if (event.target.closest(".gui-toggle")) toggleModule(row.dataset.name);
      else selectModule(row.dataset.name);
    });

    themeBtn.addEventListener("click", () => {
      applyTheme(THEMES[(themeIndex + 1) % THEMES.length].id);
    });

    if (themePicker) {
      themePicker.addEventListener("click", (event) => {
        const swatch = event.target.closest(".theme-swatch");
        if (swatch) applyTheme(swatch.dataset.theme);
      });
    }

    renderTabs();
    renderList();
    renderDetail();
    applyTheme("nexo");
  }

  /* Module explorer -------------------------------------------------------- */
  function initModules() {
    const gridEl = $("#module-grid");
    const countEl = $("#module-count");
    const emptyEl = $("#module-empty");
    const emptyCopy = $("#empty-copy");
    const searchInput = $("#module-search");
    const clearBtn = $("#search-clear");
    const chipsEl = $("#filter-chips");
    const resetBtn = $("#module-reset");
    const moreWrap = $("#module-more-wrap");
    const moreBtn = $("#module-more");
    if (!gridEl || !countEl || !searchInput || !chipsEl) return;

    const rank = new Map(FEATURED.map((name, index) => [name, index]));
    const numberByName = new Map(MODULES.map((mod, index) => [mod.name, String(index + 1).padStart(2, "0")]));
    const counts = {};
    MODULES.forEach((mod) => { counts[mod.category] = (counts[mod.category] || 0) + 1; });
    const filters = [{ id: "All", label: "All", count: MODULES.length }].concat(
      CATEGORY_ORDER.map((category) => ({ id: category, label: category, count: counts[category] || 0 }))
    );

    let activeFilter = "All";
    let query = "";
    let expanded = false;

    function renderChips() {
      chipsEl.innerHTML = filters.map((filter) => {
        const active = filter.id === activeFilter;
        const dot = filter.id === "All"
          ? ""
          : '<span class="chip-dot" style="--dot:' + CATEGORY_META[filter.id].color + '" aria-hidden="true"></span>';
        return '<button class="filter-chip' + (active ? " is-active" : "") + '" type="button" data-filter="' + filter.id + '" aria-pressed="' + active + '">' +
          dot +
          "<span>" + filter.label + "</span>" +
          '<span class="chip-count">' + filter.count + "</span>" +
          "</button>";
      }).join("");
    }

    function updateChipState() {
      $$(".filter-chip", chipsEl).forEach((chip) => {
        const active = chip.dataset.filter === activeFilter;
        chip.classList.toggle("is-active", active);
        chip.setAttribute("aria-pressed", String(active));
      });
    }

    function score(mod, needle) {
      const name = mod.name.toLowerCase();
      if (name === needle) return 0;
      if (name.startsWith(needle)) return 1;
      if (name.includes(needle)) return 2;
      if (mod.category.toLowerCase().includes(needle)) return 3;
      return 4;
    }

    function getFiltered() {
      const needle = query.trim().toLowerCase();
      const list = MODULES.filter((mod) => {
        if (activeFilter !== "All" && mod.category !== activeFilter) return false;
        if (!needle) return true;
        return mod.name.toLowerCase().includes(needle) ||
          mod.desc.toLowerCase().includes(needle) ||
          mod.category.toLowerCase().includes(needle);
      });

      if (needle) {
        list.sort((a, b) => score(a, needle) - score(b, needle) || a.name.localeCompare(b.name));
      } else {
        list.sort((a, b) => {
          const ra = rank.has(a.name) ? rank.get(a.name) : FEATURED.length;
          const rb = rank.has(b.name) ? rank.get(b.name) : FEATURED.length;
          return ra - rb;
        });
      }
      return list;
    }

    function renderModules() {
      const filtered = getFiltered();
      const total = filtered.length;
      const visible = expanded ? filtered : filtered.slice(0, PAGE_SIZE);

      if (total === 0) {
        gridEl.innerHTML = "";
        gridEl.hidden = true;
        if (emptyEl) emptyEl.hidden = false;
        if (emptyCopy) {
          const trimmed = query.trim();
          emptyCopy.textContent = trimmed
            ? "Nothing matches \u201C" + trimmed + "\u201D" + (activeFilter !== "All" ? " in " + activeFilter : "") + ". Try another name or reset the filters."
            : "Try a different name or clear the filters.";
        }
        if (moreWrap) moreWrap.hidden = true;
        countEl.textContent = "0 modules found";
        return;
      }

      gridEl.hidden = false;
      if (emptyEl) emptyEl.hidden = true;

      gridEl.innerHTML = visible.map((mod, index) => {
        const category = mod.category;
        const num = numberByName.get(mod.name) || "";
        return '<article class="module-card" data-cat="' + escapeHtml(category) + '" style="--i:' + Math.min(index, 11) + '">' +
          '<div class="module-card-top">' +
            '<span class="module-cat">' + escapeHtml(category) + "</span>" +
            '<span class="module-num">' + num + "</span>" +
          "</div>" +
          "<h3>" + escapeHtml(mod.name) + "</h3>" +
          "<p>" + escapeHtml(mod.desc) + "</p>" +
          '<div class="module-card-foot"><span>Hold Bind</span><span>Show In List</span><span>Favorite</span></div>' +
          "</article>";
      }).join("");

      const showing = visible.length;
      if (showing < total) {
        countEl.textContent = "Showing " + showing + " of " + total + (total === 1 ? " module" : " modules");
        if (moreWrap) moreWrap.hidden = false;
        if (moreBtn) {
          moreBtn.innerHTML = "Show all " + total + (total === 1 ? " module" : " modules") + " " + icon("i-arrow-down");
        }
      } else {
        countEl.textContent = "Showing all " + total + (total === 1 ? " module" : " modules");
        if (moreWrap) moreWrap.hidden = true;
      }
    }

    function setFilter(filterId) {
      if (filterId !== "All" && !CATEGORY_META[filterId]) return;
      activeFilter = filterId;
      expanded = false;
      updateChipState();
      renderModules();
    }

    function resetFilters() {
      activeFilter = "All";
      query = "";
      expanded = false;
      searchInput.value = "";
      if (clearBtn) clearBtn.hidden = true;
      updateChipState();
      renderModules();
      searchInput.focus();
    }

    searchInput.addEventListener("input", () => {
      query = searchInput.value;
      expanded = false;
      if (clearBtn) clearBtn.hidden = query.length === 0;
      renderModules();
    });

    if (clearBtn) {
      clearBtn.addEventListener("click", () => {
        query = "";
        expanded = false;
        searchInput.value = "";
        clearBtn.hidden = true;
        renderModules();
        searchInput.focus();
      });
    }

    chipsEl.addEventListener("click", (event) => {
      const chip = event.target.closest(".filter-chip");
      if (chip) setFilter(chip.dataset.filter);
    });

    if (resetBtn) resetBtn.addEventListener("click", resetFilters);

    if (moreBtn) {
      moreBtn.addEventListener("click", () => {
        expanded = true;
        renderModules();
        const firstNew = gridEl.children[PAGE_SIZE];
        if (firstNew) {
          firstNew.setAttribute("tabindex", "-1");
          firstNew.focus({ preventScroll: true });
        }
      });
    }

    document.addEventListener("keydown", (event) => {
      if (event.key !== "/" || event.ctrlKey || event.metaKey || event.altKey) return;
      const target = event.target;
      const tag = target && target.tagName ? target.tagName.toLowerCase() : "";
      if (tag === "input" || tag === "textarea" || tag === "select" || (target && target.isContentEditable)) return;
      event.preventDefault();
      searchInput.focus();
    });

    renderChips();
    renderModules();
  }

  /* Copy to clipboard ------------------------------------------------------ */
  function initCopy() {
    const toast = $("#toast");
    let toastTimer = 0;

    function showToast(message) {
      if (!toast) return;
      toast.textContent = message;
      toast.classList.add("is-visible");
      window.clearTimeout(toastTimer);
      toastTimer = window.setTimeout(() => toast.classList.remove("is-visible"), 2000);
    }

    async function copyText(text) {
      try {
        if (navigator.clipboard && window.isSecureContext) {
          await navigator.clipboard.writeText(text);
          return true;
        }
      } catch (error) {
        /* Fall back to the selection-based copy below. */
      }
      try {
        const area = document.createElement("textarea");
        area.value = text;
        area.setAttribute("readonly", "");
        area.style.position = "fixed";
        area.style.top = "-1000px";
        area.style.opacity = "0";
        document.body.appendChild(area);
        area.select();
        const ok = document.execCommand("copy");
        area.remove();
        return ok;
      } catch (error) {
        return false;
      }
    }

    $$("[data-copy]").forEach((button) => {
      let resetTimer = 0;
      button.addEventListener("click", async () => {
        const ok = await copyText(button.dataset.copy || "");
        const label = $(".copy-label", button);
        if (!ok) {
          showToast("Copy failed \u2014 select the text and copy it manually");
          return;
        }
        button.classList.add("is-copied");
        if (label) label.textContent = "Copied";
        showToast("Copied to clipboard");
        window.clearTimeout(resetTimer);
        resetTimer = window.setTimeout(() => {
          button.classList.remove("is-copied");
          if (label) label.textContent = "Copy";
        }, 1800);
      });
    });
  }

  /* Boot ------------------------------------------------------------------- */
  initHeader();
  initReveal();
  initSpotlight();
  initCopy();

  const yearEl = $("#year");
  if (yearEl) yearEl.textContent = String(new Date().getFullYear());

  if (!MODULES.length) {
    const countEl = $("#module-count");
    const gridEl = $("#module-grid");
    if (countEl) countEl.textContent = "Module index unavailable";
    if (gridEl) gridEl.innerHTML = '<p style="grid-column:1/-1;color:var(--muted)">Module data could not be loaded. Refresh the page to try again.</p>';
    return;
  }

  initGui();
  initModules();
})();
