(function () {
  var productId = NaN;
  var maxStock = 0;
  var productName = "";
  var coverSrc = "";

  function qs(name) {
    var m = new RegExp("[?&]" + name + "=([^&]*)").exec(window.location.search);
    return m ? decodeURIComponent(m[1].replace(/\+/g, " ")) : "";
  }

  function apiUrl(path) {
    if (!path.startsWith("/")) {
      path = "/" + path;
    }
    var meta = document.querySelector('meta[name="mall-api-base"]');
    var base = meta && meta.content && meta.content.trim();
    if (!base) {
      return path;
    }
    return base.replace(/\/$/, "") + path;
  }

  function fetchApi(path, options, timeoutMs) {
    var ms = timeoutMs != null ? timeoutMs : 15000;
    var url = apiUrl(path);
    var ctrl = new AbortController();
    var tid = setTimeout(function () {
      ctrl.abort();
    }, ms);
    return fetch(url, Object.assign({}, options, { signal: ctrl.signal })).finally(function () {
      clearTimeout(tid);
    });
  }

  function getAccessToken() {
    return sessionStorage.getItem("mall_access_token");
  }

  function authHeaders() {
    var t = getAccessToken();
    var h = {};
    if (t) {
      h.Authorization = "Bearer " + t;
    }
    return h;
  }

  function isOk(body) {
    return body && body.code === 0;
  }

  function escapeHtml(s) {
    var d = document.createElement("div");
    d.textContent = s == null ? "" : String(s);
    return d.innerHTML;
  }

  function formatPrice(n) {
    var num = typeof n === "number" ? n : parseFloat(n);
    return num.toFixed(2);
  }

  function showToast(msg) {
    var t = document.getElementById("toast");
    if (!t) {
      t = document.createElement("div");
      t.id = "toast";
      t.className = "toast";
      document.body.appendChild(t);
    }
    t.textContent = msg;
    t.classList.add("show");
    clearTimeout(t._hide);
    t._hide = setTimeout(function () {
      t.classList.remove("show");
    }, 2200);
  }

  function setMainImg(src) {
    var img = document.getElementById("pd-main-img");
    if (img) {
      img.src = src || "";
    }
  }

  function renderThumbs(src) {
    var wrap = document.getElementById("pd-thumbs");
    if (!wrap || !src) {
      return;
    }
    wrap.innerHTML = "";
    for (var i = 0; i < 4; i++) {
      var b = document.createElement("button");
      b.type = "button";
      b.className = "pd-thumb" + (i === 0 ? " pd-thumb-active" : "");
      b.setAttribute("aria-label", "预览图 " + (i + 1));
      var im = document.createElement("img");
      im.src = src;
      im.alt = "";
      b.appendChild(im);
      b.addEventListener("click", function () {
        wrap.querySelectorAll(".pd-thumb").forEach(function (x) {
          x.classList.remove("pd-thumb-active");
        });
        b.classList.add("pd-thumb-active");
        setMainImg(src);
      });
      wrap.appendChild(b);
    }
  }

  function readQty() {
    var el = document.getElementById("pd-qty");
    var n = el ? parseInt(el.value, 10) : 1;
    if (!Number.isFinite(n) || n < 1) {
      return 1;
    }
    return Math.min(n, Math.max(1, maxStock));
  }

  function setQty(n) {
    var el = document.getElementById("pd-qty");
    if (!el) {
      return;
    }
    var v = Math.max(1, Math.min(n, Math.max(1, maxStock)));
    el.value = String(v);
  }

  async function postAddToCart(qty) {
    var res = await fetchApi("/api/cart/items", {
      method: "POST",
      headers: Object.assign({ "Content-Type": "application/json" }, authHeaders()),
      body: JSON.stringify({ productId: productId, quantity: qty }),
    });
    if (res.status === 401) {
      return { ok: false, unauthorized: true };
    }
    var body = await res.json();
    if (!isOk(body)) {
      return { ok: false, unauthorized: false, message: body.message || "加入购物车失败" };
    }
    return { ok: true };
  }

  async function load() {
    var status = document.getElementById("pd-status");
    var idStr = qs("id");
    productId = idStr ? parseInt(idStr, 10) : NaN;
    if (!Number.isFinite(productId) || productId < 1) {
      status.textContent = "缺少有效商品 id，请从首页商品卡片进入";
      status.className = "status-bar err";
      return;
    }

    status.textContent = "正在加载商品信息…";
    status.className = "status-bar";
    try {
      var res = await fetchApi("/api/product/products/" + productId, { headers: authHeaders() });
      if (res.status === 401) {
        status.textContent = "需登录后查看（当前网关返回 401）";
        status.className = "status-bar err";
        return;
      }
      if (res.status === 404) {
        status.textContent = "商品不存在或已下架";
        status.className = "status-bar err";
        return;
      }
      var body = await res.json();
      if (!isOk(body) || !body.data) {
        throw new Error(body.message || "接口异常");
      }
      var p = body.data;
      productName = p.name || "";
      maxStock = p.stock != null ? parseInt(p.stock, 10) : 0;
      if (!Number.isFinite(maxStock) || maxStock < 0) {
        maxStock = 0;
      }

      document.getElementById("pd-bc-title").textContent = productName.slice(0, 24) + (productName.length > 24 ? "…" : "");
      document.getElementById("pd-title").textContent = productName;
      document.getElementById("pd-price").textContent = formatPrice(p.price);
      document.getElementById("pd-tag").textContent = p.tag || "";
      document.getElementById("pd-stock").textContent = maxStock > 0 ? String(maxStock) : "暂不可售";
      document.getElementById("pd-desc").innerHTML =
        "<strong>" +
        escapeHtml(productName) +
        "</strong><br/>以上为演示详情文案。规格、促销、评价等可由 <code>mall-product</code> 扩展字段或其它微服务提供。";

      var imgPath = p.coverImage || p.cover_image;
      if (imgPath && String(imgPath).trim()) {
        coverSrc = apiUrl(String(imgPath).trim());
        var mainEl = document.getElementById("pd-main-img");
        mainEl.style.display = "";
        setMainImg(coverSrc);
        renderThumbs(coverSrc);
      } else {
        coverSrc = "";
        document.getElementById("pd-main-img").style.display = "none";
        document.getElementById("pd-thumbs").innerHTML =
          '<div class="pd-gallery-placeholder ' +
          escapeHtml(p.coverClass || "cover-a") +
          '">暂无图片</div>';
      }

      document.getElementById("pd-root").hidden = false;
      status.textContent = "";
      status.className = "status-bar ok";
      setQty(1);
    } catch (e) {
      console.warn(e);
      status.textContent = "加载失败，请确认 mall-gateway、mall-product 已启动";
      status.className = "status-bar err";
    }
  }

  document.getElementById("pd-qty-minus").addEventListener("click", function () {
    setQty(readQty() - 1);
  });
  document.getElementById("pd-qty-plus").addEventListener("click", function () {
    setQty(readQty() + 1);
  });

  document.getElementById("pd-add-cart").addEventListener("click", async function () {
    if (!getAccessToken()) {
      showToast("请先登录");
      window.location.href = "login.html";
      return;
    }
    var q = readQty();
    var r = await postAddToCart(q);
    if (r.unauthorized) {
      showToast("登录已失效");
      return;
    }
    if (!r.ok) {
      showToast(r.message || "失败");
      return;
    }
    showToast("已加入购物车");
  });

  document.getElementById("pd-buy-now").addEventListener("click", async function () {
    if (!getAccessToken()) {
      window.location.href = "login.html";
      return;
    }
    var q = readQty();
    var r = await postAddToCart(q);
    if (!r.ok) {
      showToast(r.message || "无法下单");
      return;
    }
    window.location.href = "cart.html";
  });

  document.querySelectorAll(".pd-tab").forEach(function (tab) {
    tab.addEventListener("click", function () {
      var name = tab.getAttribute("data-tab");
      document.querySelectorAll(".pd-tab").forEach(function (t) {
        t.classList.remove("pd-tab-active");
        t.setAttribute("aria-selected", "false");
      });
      tab.classList.add("pd-tab-active");
      tab.setAttribute("aria-selected", "true");
      var d = document.getElementById("pd-panel-detail");
      var r = document.getElementById("pd-panel-review");
      if (name === "review") {
        d.hidden = true;
        d.classList.add("pd-panel-hidden");
        r.hidden = false;
        r.classList.remove("pd-panel-hidden");
      } else {
        r.hidden = true;
        r.classList.add("pd-panel-hidden");
        d.hidden = false;
        d.classList.remove("pd-panel-hidden");
      }
    });
  });

  load();
})();
