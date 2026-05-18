(function () {
  const grid = document.getElementById("product-grid");
  const status = document.getElementById("load-status");
  const jdNav = document.getElementById("jd-nav");
  const jdSlides = document.getElementById("jd-slides");
  const jdDots = document.getElementById("jd-dots");
  const jdPromos = document.getElementById("jd-promos");
  const searchInput = document.getElementById("q");
  const btnSearch = document.getElementById("btn-search");
  const hotKeysEl = document.getElementById("hot-keywords");
  const suggestEl = document.getElementById("search-suggest");

  let allProducts = [];
  let banners = [];
  let slideIndex = 0;
  let slideTimer = null;

  const HOT_KEYWORDS = ["耳机", "键盘", "保温杯", "T恤", "手环", "坚果", "台灯", "行李箱"];

  function isOk(body) {
    return body && body.code === 0;
  }

  function getAccessToken() {
    return sessionStorage.getItem("mall_access_token");
  }

  function authHeaders() {
    const t = getAccessToken();
    const h = {};
    if (t) {
      h.Authorization = "Bearer " + t;
    }
    return h;
  }

  function getAuthBase() {
    const m = document.querySelector('meta[name="mall-auth-base"]');
    const v = m && m.content && m.content.trim();
    return v || "http://localhost:8082";
  }

  function apiUrl(path) {
    if (!path.startsWith("/")) {
      path = "/" + path;
    }
    const m = document.querySelector('meta[name="mall-api-base"]');
    const base = m && m.content && m.content.trim();
    if (!base) {
      return path;
    }
    return base.replace(/\/$/, "") + path;
  }

  async function fetchApi(path, options, timeoutMs) {
    const ms = timeoutMs != null ? timeoutMs : 15000;
    const url = apiUrl(path);
    const ctrl = new AbortController();
    const tid = setTimeout(function () {
      ctrl.abort();
    }, ms);
    try {
      return await fetch(url, Object.assign({}, options, { signal: ctrl.signal }));
    } finally {
      clearTimeout(tid);
    }
  }

  function formatPrice(n) {
    const num = typeof n === "number" ? n : parseFloat(n);
    return num.toFixed(2);
  }

  function formatSales(n) {
    const x = typeof n === "number" ? n : parseInt(n, 10) || 0;
    if (x >= 10000) {
      return (x / 10000).toFixed(1).replace(/\.0$/, "") + "万+";
    }
    if (x >= 1000) {
      return (x / 1000).toFixed(1).replace(/\.0$/, "") + "000+";
    }
    return String(x);
  }

  function escapeHtml(s) {
    const d = document.createElement("div");
    d.textContent = s == null ? "" : String(s);
    return d.innerHTML;
  }

  function escapeAttr(s) {
    return String(s).replace(/"/g, "&quot;");
  }

  function showToast(msg) {
    let t = document.getElementById("toast");
    if (!t) {
      t = document.createElement("div");
      t.id = "toast";
      t.className = "toast";
      document.body.appendChild(t);
    }
    t.textContent = msg;
    t.classList.add("show");
    clearTimeout(t._hide);
    t._hide = setTimeout(() => t.classList.remove("show"), 2200);
  }

  function updateLoginLink() {
    const loginLink = document.getElementById("btn-login");
    const wrap = document.getElementById("user-menu-wrap");
    if (!loginLink || !wrap) return;
    const t = getAccessToken();
    const u = sessionStorage.getItem("mall_username") || "";
    const initial = avatarInitial(u);
    if (t) {
      loginLink.hidden = true;
      wrap.hidden = false;
      const brief = u || "已登录";
      const triggerName = document.getElementById("user-menu-trigger-name");
      const displayName = document.getElementById("user-display-name");
      const sm = document.getElementById("user-avatar-sm");
      const lg = document.getElementById("user-avatar-lg");
      if (triggerName) triggerName.textContent = brief;
      if (displayName) displayName.textContent = brief;
      if (sm) sm.textContent = initial;
      if (lg) lg.textContent = initial;
    } else {
      loginLink.hidden = false;
      wrap.hidden = true;
      loginLink.textContent = "登录";
      loginLink.removeAttribute("title");
    }
  }

  function avatarInitial(username) {
    const s = (username || "?").trim();
    if (!s) return "?";
    const ch = s.charAt(0);
    return /[a-z]/i.test(ch) ? ch.toUpperCase() : ch;
  }

  function bindUserMenu() {
    const btn = document.getElementById("btn-logout");
    if (!btn) return;
    btn.addEventListener("click", () => {
      sessionStorage.removeItem("mall_access_token");
      sessionStorage.removeItem("mall_username");
      window.location.reload();
    });
  }

  function normalizeProduct(p) {
    return {
      id: p.id,
      name: p.name,
      price: p.price,
      tag: p.tag || "",
      coverClass: p.coverClass || p.cover_class || "cover-a",
      coverImage: p.coverImage || p.cover_image || "",
      stock: p.stock != null ? p.stock : 0,
      categoryPath: p.categoryPath || p.category_path || "",
      salesCount: p.salesCount != null ? p.salesCount : p.sales_count != null ? p.sales_count : 0,
      ratingPercent: p.ratingPercent != null ? p.ratingPercent : p.rating_percent != null ? p.rating_percent : 99,
      selfOperated: !!(p.selfOperated || p.self_operated),
      logisticsBadge: !!(p.logisticsBadge || p.logistics_badge),
      promoLine: p.promoLine || p.promo_line || "",
      footerPromo: p.footerPromo || p.footer_promo || "",
    };
  }

  function fallbackProducts() {
    return [
      normalizeProduct({
        id: 1,
        name: "示例商品（离线）",
        price: 99,
        tag: "演示",
        coverClass: "cover-a",
        coverImage: "",
        stock: 9999,
        categoryPath: "演示分类",
        salesCount: 100,
        ratingPercent: 99,
        selfOperated: true,
        logisticsBadge: true,
        promoLine: "演示环境",
        footerPromo: "",
      }),
    ];
  }

  function renderCoverInner(p) {
    const imgPath = p.coverImage || p.cover_image;
    if (imgPath && String(imgPath).trim()) {
      const src = apiUrl(String(imgPath).trim());
      return (
        '<img class="product-cover-img" src="' +
        escapeAttr(src) +
        '" alt="" loading="lazy" decoding="async" />'
      );
    }
    return (
      '<div class="' +
      escapeAttr(p.coverClass || "cover-a") +
      '" style="width:100%;height:100%"></div>'
    );
  }

  function badgeRow(p) {
    let html = "";
    if (p.selfOperated) {
      html += '<span class="jd-badge jd-badge-self">自营</span>';
    }
    if (p.logisticsBadge) {
      html += '<span class="jd-badge jd-badge-logistics">极速达</span>';
    }
    if (!html) {
      html = '<span class="jd-badge jd-badge-soft">' + escapeHtml(p.tag || "精选") + "</span>";
    }
    return html;
  }

  async function postAddToCart(productId) {
    const res = await fetchApi("/api/cart/items", {
      method: "POST",
      headers: Object.assign({ "Content-Type": "application/json" }, authHeaders()),
      body: JSON.stringify({ productId: productId, quantity: 1 }),
    });
    if (res.status === 401) {
      return { ok: false, unauthorized: true, message: "未登录或令牌无效" };
    }
    const body = await res.json();
    if (!isOk(body)) {
      return { ok: false, unauthorized: false, message: body.message || "加入购物车失败" };
    }
    return { ok: true, data: body.data };
  }

  function renderProducts(list) {
    if (!grid) return;
    grid.innerHTML = "";
    list.forEach((p) => {
      const x = normalizeProduct(p);
      const card = document.createElement("article");
      card.className = "product-card jd-product-card";
      const pid = x.id != null ? x.id : "";
      card.addEventListener("click", function (e) {
        if (e.target.closest(".add-cart")) return;
        if (pid !== "" && pid != null) {
          window.location.href = "product-detail.html?id=" + encodeURIComponent(String(pid));
        }
      });
      card.style.cursor = "pointer";
      const metaLine =
        (x.ratingPercent || 0) +
        "%好评 · " +
        formatSales(x.salesCount) +
        "人已购";
      const promoHtml = x.promoLine
        ? '<p class="jd-product-promo">' + escapeHtml(x.promoLine) + "</p>"
        : "";
      const footHtml = x.footerPromo
        ? '<div class="jd-product-footer">' + escapeHtml(x.footerPromo) + "</div>"
        : "";
      card.innerHTML =
        '<div class="product-cover jd-product-cover">' +
        renderCoverInner(x) +
        '<div class="jd-card-badges">' +
        badgeRow(x) +
        "</div></div>" +
        '<div class="product-body jd-product-body"><h3>' +
        escapeHtml(x.name) +
        "</h3>" +
        promoHtml +
        '<div class="price-row jd-price-row">' +
        '<span class="price jd-price-main">¥<span>' +
        formatPrice(x.price) +
        "</span></span>" +
        "</div>" +
        '<p class="jd-product-meta">' +
        escapeHtml(metaLine) +
        "</p>" +
        '<p class="product-stock jd-stock">库存 ' +
        escapeHtml(String(x.stock)) +
        "</p>" +
        '<button type="button" class="add-cart jd-add-cart" data-product-id="' +
        escapeAttr(String(pid)) +
        '" data-name="' +
        escapeAttr(x.name) +
        '">加入购物车</button>' +
        footHtml +
        "</div>";
      grid.appendChild(card);
    });

    grid.querySelectorAll(".add-cart").forEach((btn) => {
      btn.addEventListener("click", async (ev) => {
        ev.stopPropagation();
        if (!getAccessToken()) {
          showToast("请先登录：点击顶部「登录」进入登录页");
          return;
        }
        const idStr = btn.getAttribute("data-product-id");
        const pid = idStr ? parseInt(idStr, 10) : NaN;
        if (!Number.isFinite(pid)) {
          showToast("商品 id 无效");
          return;
        }
        const r = await postAddToCart(pid);
        if (r.unauthorized) {
          showToast("登录已失效，请重新登录");
          return;
        }
        if (!r.ok) {
          showToast(r.message);
          return;
        }
        showToast("已加入购物车：" + btn.getAttribute("data-name"));
      });
    });
  }

  function renderNav(categories) {
    if (!jdNav) return;
    if (!categories || !categories.length) {
      jdNav.innerHTML = '<div class="jd-nav-title">分类</div><p class="jd-nav-empty">暂无分类</p>';
      return;
    }
    let html = '<div class="jd-nav-title">分类</div><ul class="jd-nav-list">';
    categories.forEach((c) => {
      const icon = c.iconClass || c.icon_class || "nav-ico-default";
      html +=
        "<li><span class=\"jd-nav-ico " +
        escapeAttr(icon) +
        '"></span><span class="jd-nav-label">' +
        escapeHtml(c.label || "") +
        "</span></li>";
    });
    html += "</ul>";
    jdNav.innerHTML = html;
  }

  function syncSlideTrack() {
    if (!jdSlides) return;
    const track = jdSlides.querySelector(".jd-slides-track");
    if (!track) return;
    track.style.transform = "translateX(-" + slideIndex * 100 + "%)";
    track.querySelectorAll(".jd-slide").forEach(function (el, idx) {
      el.setAttribute("aria-hidden", idx === slideIndex ? "false" : "true");
    });
  }

  function updateCarouselChrome() {
    const prev = document.getElementById("jd-carousel-prev");
    const next = document.getElementById("jd-carousel-next");
    const multi = banners.length > 1;
    [prev, next].forEach(function (btn) {
      if (!btn) return;
      btn.classList.toggle("is-hidden", !multi);
      btn.disabled = !multi;
    });
  }

  function renderSlides() {
    if (!jdSlides || !jdDots) return;
    slideIndex = 0;
    if (!banners.length) {
      jdSlides.innerHTML =
        '<div class="jd-slides-track"><div class="jd-slide jd-slide-placeholder"><div class="jd-slide-row"><div class="jd-slide-copy"><h3>欢迎选购</h3><p>请执行 sql/mall_product.sql 并启动 mall-product</p></div><div class="jd-slide-visual jd-slide-visual-ph" aria-hidden="true"></div></div></div></div>';
      jdDots.innerHTML = "";
      syncSlideTrack();
      updateCarouselChrome();
      return;
    }
    jdSlides.innerHTML =
      '<div class="jd-slides-track">' +
      banners
        .map(function (b, i) {
          const bg = b.bgClass || b.bg_class || "jd-slide-pink";
          return (
            '<div class="jd-slide ' +
            escapeAttr(bg) +
            '" data-slide="' +
            i +
            '" role="tabpanel" aria-hidden="' +
            (i === 0 ? "false" : "true") +
            '"><div class="jd-slide-row"><div class="jd-slide-copy"><span class="jd-slide-badge">' +
            escapeHtml(b.badge || "") +
            "</span><h3>" +
            escapeHtml(b.headline || "") +
            "</h3><p>" +
            escapeHtml(b.subline || "") +
            '</p></div><div class="jd-slide-visual" aria-hidden="true"><span class="jd-slide-deco jd-slide-deco-a"></span><span class="jd-slide-deco jd-slide-deco-b"></span><span class="jd-slide-deco jd-slide-deco-c"></span><span class="jd-slide-hot">HOT</span></div></div></div>'
          );
        })
        .join("") +
      "</div>";
    jdDots.innerHTML = banners
      .map(function (_, i) {
        return (
          '<button type="button" class="jd-dot' +
          (i === 0 ? " is-active" : "") +
          '" data-dot="' +
          i +
          '" aria-label="第 ' +
          (i + 1) +
          ' 张"></button>'
        );
      })
      .join("");
    jdDots.querySelectorAll(".jd-dot").forEach(function (d) {
      d.addEventListener("click", function () {
        goSlide(parseInt(d.getAttribute("data-dot"), 10));
        restartCarousel();
      });
    });
    syncSlideTrack();
    updateCarouselChrome();
    restartCarousel();
  }

  function goSlide(i) {
    if (!banners.length) return;
    slideIndex = ((i % banners.length) + banners.length) % banners.length;
    syncSlideTrack();
    jdDots.querySelectorAll(".jd-dot").forEach(function (el, idx) {
      el.classList.toggle("is-active", idx === slideIndex);
    });
  }

  function restartCarousel() {
    if (slideTimer) clearInterval(slideTimer);
    if (banners.length <= 1) return;
    slideTimer = setInterval(function () {
      goSlide(slideIndex + 1);
    }, 5000);
  }

  function renderPromos(promos) {
    if (!jdPromos) return;
    if (!promos || !promos.length) {
      jdPromos.innerHTML = "";
      return;
    }
    jdPromos.innerHTML = promos
      .map(function (p) {
        const img = p.imageUrl || p.image_url || "";
        const src = img && img.indexOf("/") === 0 ? apiUrl(img) : img;
        const pic = src
          ? '<img src="' + escapeAttr(src) + '" alt="" />'
          : '<div class="jd-promo-ph"></div>';
        return (
          '<div class="jd-promo-card">' +
          pic +
          '<div class="jd-promo-text"><strong>' +
          escapeHtml(p.title || "") +
          "</strong><span>" +
          escapeHtml(p.descriptionLine || p.description_line || "") +
          "</span></div></div>"
        );
      })
      .join("");
  }

  let suggestTimer = null;

  function hideSuggest() {
    if (!suggestEl) return;
    suggestEl.hidden = true;
    suggestEl.innerHTML = "";
  }

  function renderSuggest(items) {
    if (!suggestEl) return;
    if (!items.length) {
      hideSuggest();
      return;
    }
    suggestEl.innerHTML = items
      .map(function (row) {
        const text = row.text != null ? String(row.text) : "";
        const pid = row.productId != null ? String(row.productId) : "0";
        return (
          '<button type="button" class="jd-search-suggest-item" role="option" data-text="' +
          escapeAttr(text) +
          '" data-product-id="' +
          escapeAttr(pid) +
          '">' +
          escapeHtml(text) +
          "</button>"
        );
      })
      .join("");
    suggestEl.hidden = false;
    suggestEl.querySelectorAll(".jd-search-suggest-item").forEach(function (btn) {
      btn.addEventListener("click", function () {
        const t = btn.getAttribute("data-text") || "";
        if (searchInput) searchInput.value = t;
        hideSuggest();
        applyFilter();
      });
    });
  }

  function scheduleSuggest() {
    if (suggestTimer) clearTimeout(suggestTimer);
    suggestTimer = setTimeout(runSuggest, 220);
  }

  async function runSuggest() {
    if (!searchInput || !suggestEl) return;
    const raw = (searchInput.value || "").trim();
    if (raw.length < 1) {
      hideSuggest();
      return;
    }
    try {
      const res = await fetchApi(
        "/api/search/suggest?q=" + encodeURIComponent(raw) + "&limit=10",
        { headers: authHeaders() },
        8000
      );
      const body = await res.json();
      if (isOk(body) && body.data && Array.isArray(body.data) && body.data.length) {
        renderSuggest(body.data);
        return;
      }
    } catch (e) {
      console.warn("suggest", e);
    }
    hideSuggest();
  }

  async function applyFilter() {
    hideSuggest();
    const raw = (searchInput && searchInput.value ? searchInput.value : "").trim();
    if (!raw) {
      renderProducts(allProducts);
      hideSuggest();
      return;
    }
    if (status) {
      status.textContent = "正在搜索…";
      status.className = "status-bar jd-status";
    }
    try {
      const res = await fetchApi(
        "/api/search/products?q=" +
          encodeURIComponent(raw) +
          "&page=0&size=50",
        { headers: authHeaders() },
        12000
      );
      const body = await res.json();
      if (
        isOk(body) &&
        body.data &&
        Array.isArray(body.data.content) &&
        body.data.content.length
      ) {
        const list = body.data.content.map(normalizeProduct);
        renderProducts(list);
        if (status) {
          var te = body.data.totalElements != null ? body.data.totalElements : list.length;
          status.textContent =
            "搜索服务命中 " + te + " 件，本页展示 " + list.length + " 件";
          status.className = "status-bar jd-status ok";
        }
        return;
      }
    } catch (e) {
      console.warn("search api", e);
    }
    const q = raw.toLowerCase();
    const filtered = allProducts.filter(function (p) {
      const x = normalizeProduct(p);
      const blob = (x.name + " " + x.tag + " " + x.categoryPath).toLowerCase();
      return blob.indexOf(q) >= 0;
    });
    renderProducts(filtered.length ? filtered : allProducts);
    if (status) {
      status.textContent = filtered.length
        ? "已本地筛选 " + filtered.length + " 件商品（搜索服务无结果或未索引）"
        : "无匹配，显示全部";
      status.className = "status-bar jd-status" + (filtered.length ? " ok" : "");
    }
  }

  function bindHotKeys() {
    if (!hotKeysEl) return;
    hotKeysEl.innerHTML = HOT_KEYWORDS.map(function (kw) {
      return (
        '<button type="button" class="jd-hot-key" data-kw="' +
        escapeAttr(kw) +
        '">' +
        escapeHtml(kw) +
        "</button>"
      );
    }).join("");
    hotKeysEl.querySelectorAll(".jd-hot-key").forEach(function (b) {
      b.addEventListener("click", function () {
        const kw = b.getAttribute("data-kw") || "";
        if (searchInput) searchInput.value = kw;
        applyFilter();
      });
    });
  }

  function bindSearch() {
    if (suggestEl) {
      suggestEl.addEventListener("mousedown", function (e) {
        e.preventDefault();
      });
    }
    if (btnSearch) {
      btnSearch.addEventListener("click", applyFilter);
    }
    if (searchInput) {
      searchInput.addEventListener("input", scheduleSuggest);
      searchInput.addEventListener("keydown", function (e) {
        if (e.key === "Escape") {
          hideSuggest();
          return;
        }
        if (e.key === "Enter") applyFilter();
      });
      searchInput.addEventListener("blur", function () {
        setTimeout(hideSuggest, 180);
      });
    }
  }

  function checkoutTipPrefix() {
    try {
      var t = sessionStorage.getItem("mall_checkout_order_tip");
      if (!t) return "";
      sessionStorage.removeItem("mall_checkout_order_tip");
      return t + " ";
    } catch (e) {
      return "";
    }
  }

  async function load() {
    if (status) {
      status.textContent = "正在加载首页…";
      status.className = "status-bar jd-status";
    }
    try {
      const res = await fetchApi("/api/product/home", { headers: authHeaders() });
      if (res.status === 401) {
        throw new Error("unauthorized");
      }
      const body = await res.json();
      if (isOk(body) && body.data && Array.isArray(body.data.products)) {
        const d = body.data;
        banners = d.banners || [];
        renderNav(d.categories || []);
        renderSlides();
        renderPromos(d.promos || []);
        allProducts = (d.products || []).map(normalizeProduct);
        if (!allProducts.length) {
          allProducts = fallbackProducts();
          if (status) {
            status.textContent = checkoutTipPrefix() + "无上架商品，已展示演示数据";
            status.className = "status-bar jd-status err";
          }
        } else {
          if (status) {
            status.textContent = checkoutTipPrefix() + "已加载首页（含 " + allProducts.length + " 件上架商品）";
            status.className = "status-bar jd-status ok";
          }
        }
        renderProducts(allProducts);
        return;
      }
      throw new Error(body.message || "home 接口异常");
    } catch (e1) {
      console.warn(e1);
      try {
        const res2 = await fetchApi("/api/product/products", { headers: authHeaders() });
        const body2 = await res2.json();
        if (isOk(body2) && Array.isArray(body2.data) && body2.data.length) {
          allProducts = body2.data.map(normalizeProduct);
          banners = [];
          renderNav([]);
          renderSlides();
          renderPromos([]);
          renderProducts(allProducts);
          if (status) {
            status.textContent =
              checkoutTipPrefix() + "已降级加载商品列表（请执行 sql/mall_product.sql 以启用 /api/product/home）";
            status.className = "status-bar jd-status err";
          }
          return;
        }
      } catch (e2) {
        console.warn(e2);
      }
      allProducts = fallbackProducts();
      banners = [];
      renderNav([]);
      renderSlides();
      renderPromos([]);
      renderProducts(allProducts);
      if (status) {
        if (e1 && e1.name === "AbortError") {
          status.textContent =
            checkoutTipPrefix() +
            "请求超时：请启动 mall-gateway（8080）与 mall-product，并执行 sql/mall_product.sql";
        } else {
          status.textContent = checkoutTipPrefix() + "接口不可用，已显示本地占位数据";
        }
        status.className = "status-bar jd-status err";
      }
    }
  }

  function bindCart() {
    const b = document.getElementById("btn-cart");
    if (b) {
      b.addEventListener("click", () => {
        if (!getAccessToken()) {
          window.location.href = "login.html";
          return;
        }
        window.location.href = "cart.html";
      });
    }
  }

  function bindCarouselNav() {
    const prev = document.getElementById("jd-carousel-prev");
    const next = document.getElementById("jd-carousel-next");
    if (prev) {
      prev.addEventListener("click", function () {
        if (banners.length <= 1) return;
        goSlide(slideIndex - 1);
        restartCarousel();
      });
    }
    if (next) {
      next.addEventListener("click", function () {
        if (banners.length <= 1) return;
        goSlide(slideIndex + 1);
        restartCarousel();
      });
    }
  }

  bindHotKeys();
  bindSearch();
  bindCarouselNav();
  load();
  updateLoginLink();
  bindUserMenu();
  bindCart();
})();
