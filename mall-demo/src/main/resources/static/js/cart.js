(function () {
  if (!sessionStorage.getItem("mall_access_token")) {
    window.location.replace("login.html");
    return;
  }

  const listEl = document.getElementById("cart-list");
  const msgEl = document.getElementById("cart-msg");
  const statusEl = document.getElementById("cart-status");
  const summaryEl = document.getElementById("cart-summary");
  const clearBtn = document.getElementById("cart-clear");
  const checkoutBtn = document.getElementById("cart-checkout");

  function isOk(body) {
    return body && body.code === 0;
  }

  function authHeaders() {
    const t = sessionStorage.getItem("mall_access_token");
    const h = {};
    if (t) {
      h.Authorization = "Bearer " + t;
    }
    return h;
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

  function formatPrice(n) {
    const num = typeof n === "number" ? n : parseFloat(n);
    return num.toFixed(2);
  }

  function escapeHtml(s) {
    const d = document.createElement("div");
    d.textContent = s;
    return d.innerHTML;
  }

  function escapeAttr(s) {
    return String(s).replace(/"/g, "&quot;");
  }

  async function fetchCart() {
    const res = await fetch(apiUrl("/api/cart"), { headers: authHeaders() });
    if (res.status === 401) {
      return { unauthorized: true, items: [], message: "未登录或令牌已失效" };
    }
    const body = await res.json();
    if (!isOk(body)) {
      return { unauthorized: false, items: [], message: body.message || "加载失败" };
    }
    return { unauthorized: false, items: Array.isArray(body.data) ? body.data : [], message: "" };
  }

  function updateSummary(items) {
    if (!summaryEl) {
      return;
    }
    const n = items.length;
    let qty = 0;
    let sum = 0;
    items.forEach((line) => {
      qty += line.quantity;
      sum += Number(line.unitPrice) * line.quantity;
    });
    if (!n) {
      summaryEl.textContent = "购物车为空";
      return;
    }
    summaryEl.textContent = "共 " + n + " 种商品，合计 " + qty + " 件 · 小计 ¥" + formatPrice(sum);
  }

  function renderLines(items) {
    listEl.innerHTML = "";
    if (!items.length) {
      const p = document.createElement("p");
      p.className = "cart-empty";
      p.textContent = "购物车为空，去首页挑选商品吧";
      listEl.appendChild(p);
      updateSummary(items);
      return;
    }
    items.forEach((line) => {
      const row = document.createElement("div");
      row.className = "cart-line";
      const sub =
        "¥" + formatPrice(line.unitPrice) + " × " + line.quantity +
        " = ¥" + formatPrice(Number(line.unitPrice) * line.quantity);
      row.innerHTML =
        '<div class="cart-line-meta"><strong>' +
        escapeHtml(line.productName || "") +
        '</strong><div class="cart-line-sub">' +
        escapeHtml(sub) +
        "</div></div>" +
        '<button type="button" class="btn-text cart-remove" data-product-id="' +
        escapeAttr(String(line.productId)) +
        '">移除</button>';
      listEl.appendChild(row);
    });
    listEl.querySelectorAll(".cart-remove").forEach((b) => {
      b.addEventListener("click", async () => {
        const id = parseInt(b.getAttribute("data-product-id"), 10);
        msgEl.textContent = "";
        const res = await fetch(apiUrl("/api/cart/items/" + id), {
          method: "DELETE",
          headers: authHeaders(),
        });
        if (res.status === 401) {
          window.location.replace("login.html");
          return;
        }
        const body = await res.json();
        if (!isOk(body)) {
          msgEl.textContent = body.message || "移除失败";
          return;
        }
        renderLines(body.data || []);
      });
    });
    updateSummary(items);
  }

  async function load() {
    statusEl.textContent = "正在加载购物车…";
    statusEl.className = "status-bar";
    msgEl.textContent = "";
    const r = await fetchCart();
    if (r.unauthorized) {
      sessionStorage.removeItem("mall_access_token");
      sessionStorage.removeItem("mall_username");
      window.location.replace("login.html");
      return;
    }
    if (r.message) {
      statusEl.textContent = r.message;
      statusEl.className = "status-bar err";
      renderLines([]);
      return;
    }
    renderLines(r.items);
    statusEl.textContent = "已同步购物车";
    statusEl.className = "status-bar ok";
  }

  checkoutBtn.addEventListener("click", async () => {
    msgEl.textContent = "";
    const r = await fetchCart();
    if (r.unauthorized) {
      window.location.replace("login.html");
      return;
    }
    if (!r.items.length) {
      msgEl.textContent = "购物车为空，无法结算";
      return;
    }
    window.location.href = "order-confirm.html";
  });

  clearBtn.addEventListener("click", async () => {
    msgEl.textContent = "";
    const res = await fetch(apiUrl("/api/cart"), { method: "DELETE", headers: authHeaders() });
    if (res.status === 401) {
      window.location.replace("login.html");
      return;
    }
    const body = await res.json();
    if (!isOk(body)) {
      msgEl.textContent = body.message || "清空失败";
      return;
    }
    renderLines([]);
    statusEl.textContent = "购物车已清空";
    statusEl.className = "status-bar ok";
  });

  load();
})();
