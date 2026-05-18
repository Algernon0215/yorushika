(function () {
  function escapeHtml(s) {
    const d = document.createElement("div");
    d.textContent = s == null ? "" : String(s);
    return d.innerHTML;
  }

  function formatPrice(n) {
    const num = typeof n === "number" ? n : parseFloat(String(n).replace(/,/g, ""));
    return (isNaN(num) ? 0 : num).toFixed(2);
  }

  var params = new URLSearchParams(window.location.search || "");
  var orderId = params.get("orderId");
  var amount = params.get("amount");
  var out = params.get("out") || params.get("outTradeNo");

  var idEl = document.getElementById("ps-order-id");
  var outEl = document.getElementById("ps-out-trade");
  var amtLine = document.getElementById("ps-amount-line");

  if (orderId) {
    idEl.textContent = orderId;
  }
  if (out) {
    outEl.textContent = out;
  }
  if (amount != null && amount !== "") {
    amtLine.hidden = false;
    amtLine.innerHTML = "实付金额：<strong>¥" + escapeHtml(formatPrice(amount)) + "</strong>";
  }
})();
