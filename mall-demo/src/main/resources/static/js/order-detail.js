(function () {
  function getAccessToken() {
    return sessionStorage.getItem("mall_access_token");
  }

  function apiUrl(path) {
    if (!path.startsWith("/")) path = "/" + path;
    var m = document.querySelector('meta[name="mall-api-base"]');
    var base = m && m.content && m.content.trim();
    if (!base) return path;
    return base.replace(/\/$/, "") + path;
  }

  function authHeaders() {
    var t = getAccessToken();
    var h = {};
    if (t) h.Authorization = "Bearer " + t;
    return h;
  }

  async function fetchJsonBody(res) {
    var text = await res.text();
    if (!text) return { parseOk: true, body: null };
    try {
      return { parseOk: true, body: JSON.parse(text) };
    } catch (e) {
      return { parseOk: false, body: null };
    }
  }

  function escapeHtml(s) {
    var d = document.createElement("div");
    d.textContent = s == null ? "" : String(s);
    return d.innerHTML;
  }

  function formatPrice(n) {
    var num = typeof n === "number" ? n : parseFloat(n);
    return (isNaN(num) ? 0 : num).toFixed(2);
  }

  function formatDateTime(v) {
    if (v == null || v === "") return "—";
    try {
      var d = new Date(v);
      if (isNaN(d.getTime())) return String(v);
      var y = d.getFullYear();
      var m = String(d.getMonth() + 1).padStart(2, "0");
      var day = String(d.getDate()).padStart(2, "0");
      var h = String(d.getHours()).padStart(2, "0");
      var mi = String(d.getMinutes()).padStart(2, "0");
      var s = String(d.getSeconds()).padStart(2, "0");
      return y + "-" + m + "-" + day + " " + h + ":" + mi + ":" + s;
    } catch (e) {
      return String(v);
    }
  }

  function statusHeadline(st) {
    if (st === "PAID") return "交易成功";
    if (st === "PENDING") return "等待买家付款";
    if (st === "EXPIRED") return "订单已关闭";
    return "订单详情";
  }

  function statusSubline(st) {
    if (st === "PAID") return "商家将尽快为您发货（演示物流文案）。";
    if (st === "PENDING")
      return "请在规定时间内完成支付；超时未支付订单将自动关闭。您可在「我的订单」待付款中点击「立即支付」。";
    if (st === "EXPIRED") return "该订单因超时未支付已关闭，如需购买请重新下单。";
    return "";
  }

  function showMsg(el, text, isErr) {
    if (!el) return;
    el.hidden = !text;
    el.textContent = text || "";
    el.className = "od-msg" + (isErr ? " err" : "");
  }

  function copyText(text) {
    if (!text) return;
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).then(
        function () {
          window.alert("已复制到剪贴板");
        },
        function () {
          window.prompt("请手动复制：", text);
        }
      );
    } else {
      window.prompt("请手动复制：", text);
    }
  }

  function renderOrder(d) {
    var id = d.id != null ? d.id : "";
    var out = (d.outTradeNo != null ? d.outTradeNo : d.out_trade_no) || "—";
    var amt = d.amount != null ? d.amount : 0;
    var cur = d.currency != null ? d.currency : "CNY";
    var st = d.status != null ? d.status : "";
    var ship = d.shipToSummary != null ? d.shipToSummary : d.ship_to_summary != null ? d.ship_to_summary : "";
    var paidAt = formatDateTime(d.paidAt || d.paid_at);
    var createdAt = formatDateTime(d.createdAt || d.created_at);
    var headline = statusHeadline(st);
    var sub = statusSubline(st);
    var payTimeLine = st === "PAID" ? paidAt : st === "PENDING" ? "—" : "—";

    var iconClass = "od-status-icon";
    if (st === "PAID") iconClass += " is-success";
    else if (st === "PENDING") iconClass += " is-pending";
    else if (st === "EXPIRED") iconClass += " is-closed";

    return (
      '<div class="od-layout">' +
      '<div class="od-col-main">' +
      '<section class="od-hero">' +
      '<div class="' +
      iconClass +
      '" aria-hidden="true">' +
      (st === "PAID" ? "✓" : st === "PENDING" ? "!" : "×") +
      "</div>" +
      "<h2 class=\"od-headline\">" +
      escapeHtml(headline) +
      "</h2>" +
      '<p class="od-sub">' +
      escapeHtml(sub) +
      "</p>" +
      '<div class="od-addr-block">' +
      '<span class="od-addr-icon" aria-hidden="true">📍</span>' +
      '<div class="od-addr-text">' +
      escapeHtml(ship || "—") +
      "</div></div>" +
      '<div class="od-actions-row">' +
      '<a href="index.html" class="od-btn od-btn-orange">加入购物车</a>' +
      '<button type="button" class="od-btn od-btn-ghost" disabled>评价</button>' +
      '<button type="button" class="od-btn od-btn-ghost" disabled>查看物流</button>' +
      '<a href="user-center.html#orders" class="od-btn od-btn-ghost">返回订单列表</a>' +
      "</div>" +
      "</section>" +
      '<section class="od-card od-card-goods">' +
      '<div class="od-card-hd"><span class="od-card-hd-title">包裹 1（共 1 件）</span><span class="od-card-hd-muted">演示</span></div>' +
      '<div class="od-shop-row"><span class="od-shop-name">OnlineMall 官方旗舰店</span></div>' +
      '<div class="od-goods-row">' +
      '<div class="od-goods-thumb" aria-hidden="true">商品<br/>示意</div>' +
      '<div class="od-goods-meta">' +
      '<p class="od-goods-title">在线商城支付单 · 商户单号 ' +
      escapeHtml(String(out)) +
      "</p>" +
      '<p class="od-goods-spec">支付单号 ' +
      escapeHtml(String(id)) +
      " · 规格以结算快照为准</p>" +
      '<p class="od-goods-policy">7天无理由退货（演示文案）</p></div>' +
      '<div class="od-goods-side">' +
      "<strong>¥" +
      escapeHtml(formatPrice(amt)) +
      "</strong>" +
      '<span class="od-goods-qty">×1</span></div></div>' +
      '<div class="od-goods-foot">' +
      '<a href="index.html" class="od-link">加入购物车</a>' +
      '<span class="od-link-muted">申请售后（演示）</span>' +
      "</div></section></div>" +
      '<aside class="od-col-side">' +
      '<section class="od-card od-card-pay">' +
      '<h3 class="od-side-title">付款详情</h3>' +
      '<dl class="od-pay-dl">' +
      "<div><dt>商品总额</dt><dd>¥" +
      escapeHtml(formatPrice(amt)) +
      " " +
      escapeHtml(String(cur)) +
      "</dd></div>" +
      '<div><dt>运费</dt><dd>¥0.00</dd></div>' +
      '<div class="od-pay-total"><dt>实付款</dt><dd>¥' +
      escapeHtml(formatPrice(amt)) +
      " " +
      escapeHtml(String(cur)) +
      "</dd></div></dl></section>" +
      '<section class="od-card od-card-info">' +
      '<h3 class="od-side-title">订单信息</h3>' +
      '<dl class="od-info-dl">' +
      '<div><dt>订单号</dt><dd><span class="od-mono">' +
      escapeHtml(String(id)) +
      '</span> <button type="button" class="od-copy" data-copy="' +
      escapeHtml(String(id)) +
      '">复制</button></dd></div>' +
      '<div><dt>支付方式</dt><dd>在线支付 / ' +
      escapeHtml(String(cur)) +
      "</dd></div>" +
      '<div><dt>商户单号</dt><dd class="od-mono od-break">' +
      escapeHtml(String(out)) +
      "</dd></div>" +
      '<div><dt>收货信息</dt><dd class="od-break">' +
      escapeHtml(ship || "—") +
      "</dd></div>" +
      '<div><dt>创建时间</dt><dd>' +
      escapeHtml(createdAt) +
      "</dd></div>" +
      '<div><dt>付款时间</dt><dd>' +
      escapeHtml(payTimeLine) +
      "</dd></div>" +
      "</dl></section></aside></div>"
    );
  }

  var params = new URLSearchParams(window.location.search || "");
  var orderId = params.get("id") || params.get("orderId");
  var loadingEl = document.getElementById("od-loading");
  var rootEl = document.getElementById("od-root");
  var msgEl = document.getElementById("od-msg");

  if (!getAccessToken()) {
    window.location.replace("login.html?next=" + encodeURIComponent("order-detail.html?id=" + encodeURIComponent(orderId || "")));
    return;
  }

  if (!orderId) {
    if (loadingEl) loadingEl.hidden = true;
    showMsg(msgEl, "缺少订单参数：请在订单列表点击「订单详情」进入。", true);
    return;
  }

  rootEl.addEventListener("click", function (e) {
    var btn = e.target.closest(".od-copy");
    if (!btn) return;
    var t = btn.getAttribute("data-copy");
    if (t) copyText(t);
  });

  (async function load() {
    try {
      var res = await fetch(apiUrl("/api/payment/orders/" + encodeURIComponent(orderId)), {
        headers: authHeaders(),
      });
      if (res.status === 401) {
        window.location.replace("login.html?next=" + encodeURIComponent(window.location.pathname + window.location.search));
        return;
      }
      var parsed = await fetchJsonBody(res);
      if (!parsed.parseOk) {
        if (loadingEl) loadingEl.hidden = true;
        showMsg(msgEl, "HTTP " + res.status + "，响应非 JSON", true);
        return;
      }
      var body = parsed.body;
      if (!body || body.code !== 0 || !body.data) {
        if (loadingEl) loadingEl.hidden = true;
        showMsg(msgEl, (body && body.message) || "加载订单失败", true);
        return;
      }
      if (loadingEl) loadingEl.hidden = true;
      rootEl.innerHTML = renderOrder(body.data);
      rootEl.hidden = false;
      var tidEl = document.getElementById("od-title");
      if (tidEl && body.data && body.data.id != null) {
        tidEl.textContent = "订单详情 · #" + body.data.id;
      }
      document.title = "订单详情 · #" + orderId + " · OnlineMall";
    } catch (e) {
      console.warn(e);
      if (loadingEl) loadingEl.hidden = true;
      showMsg(msgEl, "无法连接支付服务", true);
    }
  })();
})();
