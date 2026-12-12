(function () {
  "use strict";

  /* ------------------------------------------------------------------------
     Theme Toggle
     ------------------------------------------------------------------------ */
  var themeToggle = document.getElementById("themeToggle");
  if (themeToggle) {
    themeToggle.addEventListener("click", function () {
      var current = document.documentElement.getAttribute("data-theme") === "dark" ? "dark" : "light";
      var next = current === "dark" ? "light" : "dark";
      document.documentElement.setAttribute("data-theme", next);
      try {
        localStorage.setItem("si-theme", next);
      } catch (e) {}
    });
  }

  /* ------------------------------------------------------------------------
     Mobile Navigation Drawer
     ------------------------------------------------------------------------ */
  var mobileMenuBtn = document.getElementById("mobileMenuBtn");
  var mobileNav = document.getElementById("mobileNav");

  function closeMobileNav() {
    if (!mobileNav || !mobileMenuBtn) return;
    mobileNav.classList.remove("open");
    mobileMenuBtn.setAttribute("aria-expanded", "false");
  }

  if (mobileMenuBtn && mobileNav) {
    mobileMenuBtn.addEventListener("click", function () {
      var isOpen = mobileNav.classList.toggle("open");
      mobileMenuBtn.setAttribute("aria-expanded", String(isOpen));
    });

    mobileNav.querySelectorAll("a").forEach(function (link) {
      link.addEventListener("click", closeMobileNav);
    });
  }

  /* ------------------------------------------------------------------------
     Hero Form-Factor Preview Switch
     ------------------------------------------------------------------------ */
  var heroImg = document.getElementById("heroPreviewImg");
  var heroButtons = document.querySelectorAll("[data-hero-preview]");
  if (heroImg && heroButtons.length) {
    heroButtons.forEach(function (btn) {
      btn.addEventListener("click", function () {
        heroButtons.forEach(function (b) {
          b.classList.remove("active");
        });
        btn.classList.add("active");
        heroImg.src = btn.getAttribute("data-hero-preview");
        heroImg.alt = btn.getAttribute("data-hero-alt") || "System Info preview";
      });
    });
  }

  /* ------------------------------------------------------------------------
     Screenshot Gallery Filter & Lightbox
     ------------------------------------------------------------------------ */
  var galleryTabs = document.querySelectorAll("[data-gallery-filter]");
  var shotCards = Array.prototype.slice.call(document.querySelectorAll(".shot-card"));
  var activeFilter = "foldable";

  function applyGalleryFilter(filter) {
    activeFilter = filter;
    shotCards.forEach(function (card) {
      var matches = card.getAttribute("data-device") === filter;
      card.hidden = !matches;
    });
    galleryTabs.forEach(function (tab) {
      var isActive = tab.getAttribute("data-gallery-filter") === filter;
      tab.classList.toggle("active", isActive);
      tab.setAttribute("aria-selected", String(isActive));
    });
  }

  if (galleryTabs.length && shotCards.length) {
    galleryTabs.forEach(function (tab) {
      tab.addEventListener("click", function () {
        applyGalleryFilter(tab.getAttribute("data-gallery-filter"));
      });
    });
  }

  var lightbox = document.getElementById("lightbox");
  var lightboxImg = document.getElementById("lightboxImg");
  var lightboxCaption = document.getElementById("lightboxCaption");
  var lightboxPrev = document.getElementById("lightboxPrev");
  var lightboxNext = document.getElementById("lightboxNext");
  var lightboxClose = document.getElementById("lightboxClose");
  var visibleCards = [];
  var currentLightboxIndex = 0;

  function showLightboxAt(index) {
    if (!visibleCards.length || !lightbox || !lightboxImg || !lightboxCaption) return;
    currentLightboxIndex = (index + visibleCards.length) % visibleCards.length;
    var card = visibleCards[currentLightboxIndex];
    lightboxImg.src = card.getAttribute("data-src");
    lightboxImg.alt = card.getAttribute("data-caption") || "";
    lightboxCaption.textContent = card.getAttribute("data-caption") || "";
  }

  function openLightbox(card) {
    if (!lightbox) return;
    visibleCards = shotCards.filter(function (c) {
      return c.getAttribute("data-device") === activeFilter;
    });
    var idx = visibleCards.indexOf(card);
    showLightboxAt(idx >= 0 ? idx : 0);
    lightbox.classList.add("open");
    document.body.style.overflow = "hidden";
  }

  function closeLightbox() {
    if (!lightbox) return;
    lightbox.classList.remove("open");
    document.body.style.overflow = "";
  }

  if (lightbox && shotCards.length) {
    shotCards.forEach(function (card) {
      card.addEventListener("click", function () {
        openLightbox(card);
      });
    });

    if (lightboxPrev) {
      lightboxPrev.addEventListener("click", function () {
        showLightboxAt(currentLightboxIndex - 1);
      });
    }

    if (lightboxNext) {
      lightboxNext.addEventListener("click", function () {
        showLightboxAt(currentLightboxIndex + 1);
      });
    }

    if (lightboxClose) {
      lightboxClose.addEventListener("click", closeLightbox);
    }

    lightbox.addEventListener("click", function (e) {
      if (e.target === lightbox) closeLightbox();
    });
  }

  document.addEventListener("keydown", function (e) {
    if (e.key === "Escape") {
      closeMobileNav();
      closeLightbox();
    } else if (lightbox && lightbox.classList.contains("open")) {
      if (e.key === "ArrowLeft") showLightboxAt(currentLightboxIndex - 1);
      if (e.key === "ArrowRight") showLightboxAt(currentLightboxIndex + 1);
    }
  });

  /* ------------------------------------------------------------------------
     Sync Changelog & Latest Version from changelog.md over HTTP/HTTPS
     ------------------------------------------------------------------------ */
  var timelineEl = document.getElementById("changelogTimeline");
  var introEl = document.getElementById("changelogIntro");
  var heroVersionBadge = document.getElementById("heroVersionBadge");
  var bannerVersionValue = document.getElementById("bannerVersionValue");

  function parseChangelogMarkdown(md) {
    var lines = md.replace(/\r\n/g, "\n").split("\n");
    var introLines = [];
    var releases = [];
    var current = null;
    var seenHeading = false;

    for (var i = 0; i < lines.length; i++) {
      var line = lines[i].trim();
      if (!line) continue;

      if (line.indexOf("# ") === 0) {
        seenHeading = true;
        continue;
      }

      if (line.indexOf("## ") === 0) {
        current = { version: line.slice(3).trim(), items: [] };
        releases.push(current);
        continue;
      }

      if (current && (line.indexOf("* ") === 0 || line.indexOf("- ") === 0)) {
        current.items.push(line.slice(2).trim());
        continue;
      }

      if (seenHeading && !current) {
        introLines.push(line);
      }
    }

    return {
      intro: introLines.join(" "),
      releases: releases
    };
  }

  function renderChangelog(parsed) {
    if (!timelineEl || !parsed.releases.length) return;
    if (introEl && parsed.intro) {
      introEl.textContent = parsed.intro;
    }

    var fragment = document.createDocumentFragment();
    parsed.releases.forEach(function (release, idx) {
      var card = document.createElement("article");
      card.className = idx === 0 ? "release-card latest" : "release-card";

      var header = document.createElement("div");
      header.className = "release-header";

      var versionHeading = document.createElement("h2");
      versionHeading.className = "release-version";
      versionHeading.textContent = release.version;
      header.appendChild(versionHeading);

      if (idx === 0) {
        var badge = document.createElement("span");
        badge.className = "release-badge";
        badge.textContent = "Latest";
        header.appendChild(badge);
      }

      card.appendChild(header);

      var list = document.createElement("ul");
      list.className = "release-list";
      release.items.forEach(function (item) {
        var li = document.createElement("li");
        li.textContent = item;
        list.appendChild(li);
      });
      card.appendChild(list);

      fragment.appendChild(card);
    });

    timelineEl.innerHTML = "";
    timelineEl.appendChild(fragment);
  }

  function syncHomeVersion(parsed) {
    if (!parsed.releases.length) return;
    var latest = parsed.releases[0];
    var cleanVer = latest.version.replace(/^v/i, "");

    if (heroVersionBadge) {
      var highlight = latest.items.length ? latest.items[0].replace(/\.+$/, "") : "";
      heroVersionBadge.textContent = "Version " + cleanVer + (highlight ? " • " + highlight : "");
    }

    if (bannerVersionValue) {
      bannerVersionValue.textContent = "v" + cleanVer;
    }
  }

  if ((timelineEl || heroVersionBadge || bannerVersionValue) && window.location.protocol !== "file:") {
    fetch("changelog.md", { cache: "no-cache" })
      .then(function (res) {
        if (!res.ok) throw new Error("Failed to load changelog.md");
        return res.text();
      })
      .then(function (md) {
        var parsed = parseChangelogMarkdown(md);
        renderChangelog(parsed);
        syncHomeVersion(parsed);
      })
      .catch(function () {
        // Keep pre-rendered fallback values if fetch fails
      });
  }
})();
