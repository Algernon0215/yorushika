(function () {
  if (!sessionStorage.getItem("mall_access_token")) {
    window.location.replace("login.html?next=" + encodeURIComponent("order-confirm.html"));
    return;
  }

  const msgEl = document.getElementById("oc-msg");
  const loadingEl = document.getElementById("oc-loading");
  const contentEl = document.getElementById("oc-content");
  const stickyEl = document.getElementById("oc-sticky");
  const linesEl = document.getElementById("oc-lines");
  const totalAmtEl = document.getElementById("oc-total-amt");
  const payBtn = document.getElementById("oc-btn-pay");

  function isOk(body) {
    return body && body.code === 0;
  }

  function authHeaders() {
    const t = sessionStorage.getItem("mall_access_token");
    const h = {};
    if (t) h.Authorization = "Bearer " + t;
    return h;
  }

  function apiUrl(path) {
    if (!path.startsWith("/")) path = "/" + path;
    const m = document.querySelector('meta[name="mall-api-base"]');
    const base = m && m.content && m.content.trim();
    if (!base) return path;
    return base.replace(/\/$/, "") + path;
  }

  function formatPrice(n) {
    const num = typeof n === "number" ? n : parseFloat(n);
    return (isNaN(num) ? 0 : num).toFixed(2);
  }

  function escapeHtml(s) {
    const d = document.createElement("div");
    d.textContent = s == null ? "" : String(s);
    return d.innerHTML;
  }

  function maskPhone(p) {
    const s = (p == null ? "" : String(p)).replace(/\D/g, "");
    if (s.length === 11) return s.slice(0, 3) + "****" + s.slice(7);
    return p == null ? "" : String(p);
  }

  async function readJsonRes(res) {
    const text = await res.text();
    if (!text) return { parseOk: true, body: null };
    try {
      return { parseOk: true, body: JSON.parse(text) };
    } catch (e) {
      console.error("order-confirm API 非 JSON", res.status, (text || "").slice(0, 400), e);
      return { parseOk: false, body: null, raw: text };
    }
  }

  function showMsg(text, isErr) {
    if (!msgEl) return;
    msgEl.hidden = !text;
    msgEl.textContent = text || "";
    msgEl.className = "oc-msg" + (isErr ? " err" : "");
  }

  function redirectToPaymentSuccess(paid) {
    const q = new URLSearchParams();
    if (paid && paid.id != null) q.set("orderId", String(paid.id));
    if (paid && paid.amount != null) q.set("amount", String(paid.amount));
    const outNo = paid && (paid.outTradeNo || paid.out_trade_no);
    if (outNo) q.set("out", String(outNo));
    window.location.href = "payment-success.html?" + q.toString();
  }

  function redirectToOrdersCenter() {
    window.location.href = "user-center.html#orders";
  }

  let cartItems = [];
  let address = null;

  async function loadProductMeta(productId) {
    try {
      const res = await fetch(apiUrl("/api/product/products/" + productId));
      const pr = await readJsonRes(res);
      if (!pr.parseOk || !isOk(pr.body) || !pr.body.data) return null;
      return pr.body.data;
    } catch (e) {
      return null;
    }
  }

  async function init() {
    showMsg("", false);
    const [cartRes, addrRes] = await Promise.all([
      fetch(apiUrl("/api/cart"), { headers: authHeaders() }),
      fetch(apiUrl("/api/address/default"), { headers: authHeaders() }),
    ]);
    if (cartRes.status === 401 || addrRes.status === 401) {
      window.location.replace("login.html?next=" + encodeURIComponent("order-confirm.html"));
      return;
    }
    const cartPr = await readJsonRes(cartRes);
    if (!cartPr.parseOk || !isOk(cartPr.body)) {
      loadingEl.hidden = true;
      showMsg((cartPr.body && cartPr.body.message) || "购物车加载失败", true);
      return;
    }
    cartItems = Array.isArray(cartPr.body.data) ? cartPr.body.data : [];
    if (!cartItems.length) {
      loadingEl.hidden = true;
      showMsg("购物车为空，请先选购商品", true);
      return;
    }
    const addrPr = await readJsonRes(addrRes);
    if (!addrPr.parseOk || !isOk(addrPr.body)) {
      loadingEl.hidden = true;
      showMsg((addrPr.body && addrPr.body.message) || "请先在用户中心维护收货地址", true);
      return;
    }
    address = addrPr.body.data;
    if (!address) {
      loadingEl.hidden = true;
      showMsg("请先在用户中心添加收货地址后再结算", true);
      return;
    }

    const tagEl = document.getElementById("oc-addr-tag");
    const def = !!(address.defaultAddress != null ? address.defaultAddress : address.default_address);
    if (tagEl) tagEl.hidden = !def;

    const region =
      (address.province || "") +
      " " +
      (address.city || "") +
      " " +
      (address.district || "") +
      " " +
      (address.detailLine || address.detail_line || "");
    const line1El = document.getElementById("oc-addr-line1");
    if (line1El) line1El.textContent = region.trim() || "—";
    const nameEl = document.getElementById("oc-addr-name");
    if (nameEl) nameEl.textContent = address.receiverName || address.receiver_name || "";
    const phoneEl = document.getElementById("oc-addr-phone");
    if (phoneEl) phoneEl.textContent = maskPhone(address.phone);

    let sum = 0;
    linesEl.innerHTML = "";
    for (const line of cartItems) {
      const pid = line.productId;
      const meta = await loadProductMeta(pid);
      const img =
        meta && (meta.coverImage || meta.cover_image)
          ? meta.coverImage || meta.cover_image
          : "";
      const spec =
        meta && (meta.tag || meta.promoLine || meta.promo_line)
          ? meta.tag || meta.promoLine || meta.promo_line || ""
          : "规格以购物车为准";
      const sub = Number(line.unitPrice) * line.quantity;
      sum += sub;
      const row = document.createElement("div");
      row.className = "oc-line";
      const thumb = img
        ? '<img class="oc-thumb" src="' + escapeHtml(img) + '" alt="" />'
        : '<div class="oc-thumb oc-thumb-ph" aria-hidden="true"></div>';
      row.innerHTML =
        thumb +
        '<div class="oc-line-meta"><div class="oc-line-title">' +
        escapeHtml(line.productName || "") +
        '</div><div class="oc-line-spec">' +
        escapeHtml(spec) +
        '</div><div class="oc-line-policy">7天无理由退货（演示文案）</div></div></div><div class="oc-line-side"><div class="oc-line-price">¥' +
        escapeHtml(formatPrice(line.unitPrice)) +
        '</div><div class="oc-line-qty">×' +
        escapeHtml(String(line.quantity)) +
        "</div></div></div>";
      linesEl.appendChild(row);
    }
    totalAmtEl.textContent = "¥" + formatPrice(sum);

    loadingEl.hidden = true;
    contentEl.hidden = false;
    stickyEl.hidden = false;
  }

  /** 创建待支付单 */
  async function createPayOrder() {
    const res = await fetch(apiUrl("/api/payment/orders"), {
      method: "POST",
      headers: Object.assign({ "Content-Type": "application/json" }, authHeaders()),
    });
    if (res.status === 401) {
      window.location.replace("login.html");
      return null;
    }
    const pr = await readJsonRes(res);
    if (!pr.parseOk) {
      showMsg("创建支付单失败：HTTP " + res.status + "，响应非 JSON", true);
      return null;
    }
    if (!isOk(pr.body) || !pr.body.data || pr.body.data.id == null) {
      showMsg((pr.body && pr.body.message) || "创建支付单失败", true);
      return null;
    }
    return pr.body.data;
  }

  /** 假支付（Seata 扣库存 + 置 PAID） */
  async function mockPayOrder(orderId) {
    const res = await fetch(apiUrl("/api/payment/orders/" + orderId + "/mock-pay"), {
      method: "POST",
      headers: Object.assign({ "Content-Type": "application/json" }, authHeaders()),
    });
    if (res.status === 401) {
      window.location.replace("login.html");
      return null;
    }
    const pr = await readJsonRes(res);
    if (!pr.parseOk) {
      showMsg("支付失败：HTTP " + res.status + "，响应非 JSON", true);
      return null;
    }
    if (!isOk(pr.body)) {
      showMsg((pr.body && pr.body.message) || "支付失败", true);
      return null;
    }
    return pr.body.data;
  }

  /** 确定：创建订单 + 假支付 → 支付成功页 */
  async function confirmPayAndSuccess() {
    if (!cartItems.length) return;
    payBtn.disabled = true;
    showMsg("正在支付…", false);
    try {
      const created = await createPayOrder();
      if (!created) {
        payBtn.disabled = false;
        return;
      }
      const paid = await mockPayOrder(created.id);
      if (!paid) {
        payBtn.disabled = false;
        return;
      }
      redirectToPaymentSuccess(paid);
    } catch (e) {
      console.warn(e);
      showMsg("网络或服务异常，请稍后重试", true);
      payBtn.disabled = false;
    }
  }

  /** 取消：仅创建待支付单 → 我的订单 */
  async function cancelToOrdersCenter() {
    if (!cartItems.length) return;
    payBtn.disabled = true;
    showMsg("正在提交订单…", false);
    try {
      const created = await createPayOrder();
      if (!created) {
        payBtn.disabled = false;
        return;
      }
      redirectToOrdersCenter();
    } catch (e) {
      console.warn(e);
      showMsg("网络或服务异常，请稍后重试", true);
      payBtn.disabled = false;
    }
  }

  payBtn.addEventListener("click", async function () {
    if (!cartItems.length) return;
    const ok = window.confirm(
      "是否确认支付？\n\n【确定】提交订单并完成支付，跳转支付成功页。\n【取消】仍提交订单并进入「我的订单」待付款，可稍后在订单中心点击「立即支付」。"
    );
    if (ok) {
      await confirmPayAndSuccess();
    } else {
      await cancelToOrdersCenter();
    }
  });

  init();
})();
