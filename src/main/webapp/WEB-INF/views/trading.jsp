<%@ page import="java.math.BigDecimal"%>
<%@ page import="java.math.RoundingMode"%>
<%@ page import="com.ignishers.pojo.Stock"%>
<%@ page import="com.ignishers.pojo.Wallet"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Trade Stock | VestaTrade</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"/>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"/>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@300;400;500;600;700&family=DM+Mono:wght@300;400;500&display=swap"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"/>
  <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
  <style>
    .trade-tabs { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; margin-bottom: 18px; }
    .trade-tab {
      border: 1.5px solid var(--border);
      background: var(--bg);
      color: var(--text2);
      font-weight: 700;
      padding: 10px 14px;
      border-radius: 9px;
      cursor: pointer;
      transition: all 0.2s;
    }
    .trade-tab.active-buy { background: var(--green); border-color: var(--green); color: #fff; }
    .trade-tab.active-sell { background: var(--red); border-color: var(--red); color: #fff; }
    .metric-pill {
      background: var(--bg2);
      border: 1px solid var(--border);
      border-radius: 10px;
      padding: 10px 14px;
    }
    .metric-pill .lbl { font-size: 0.72rem; text-transform: uppercase; letter-spacing: 0.6px; color: var(--muted); font-family: var(--mono); }
    .metric-pill .val { font-size: 1rem; font-weight: 700; font-family: var(--mono); color: var(--text); margin-top: 2px; }
    .chart-box { position: relative; height: 310px; width: 100%; }
  </style>
</head>
<body>

<%@include file="headeruser.jsp" %>

<%
  Stock stk = (Stock) request.getAttribute("stock");
  Wallet wallet = (Wallet) request.getAttribute("wallet");
  Integer heldQtyObj = (Integer) request.getAttribute("heldQuantity");
  int heldQty = (heldQtyObj != null) ? heldQtyObj : 0;
  String msg1 = (String) request.getAttribute("msg1");
  String errorMsg = (String) request.getAttribute("errorMsg");
  String chartLabelsJson = (String) request.getAttribute("chartLabelsJson");
  String chartPricesJson = (String) request.getAttribute("chartPricesJson");
  if (chartLabelsJson == null) chartLabelsJson = "[]";
  if (chartPricesJson == null) chartPricesJson = "[]";
%>

<div class="container py-4 py-md-5">
  <div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
    <a href="${pageContext.request.contextPath}/customerhome" class="btn-outline btn-sm">
      <i class="bi bi-arrow-left me-1"></i> Back to Markets
    </a>
    <% if (wallet != null) { %>
      <div class="d-flex align-items-center gap-3">
        <span class="badge bg-light text-dark border px-3 py-2 mono" style="font-size:0.85rem;">
          <i class="bi bi-wallet2 text-accent me-1"></i> Wallet: <strong>₹<%=wallet.getBalance()%></strong>
        </span>
        <% if (stk != null) { %>
          <span class="badge bg-light text-dark border px-3 py-2 mono" style="font-size:0.85rem;">
            <i class="bi bi-briefcase text-green me-1"></i> Held: <strong><%=heldQty%></strong> shares
          </span>
        <% } %>
      </div>
    <% } %>
  </div>

  <% if (msg1 != null) { %>
    <div class="alert alert-success alert-dismissible fade show d-flex align-items-center gap-2" role="alert">
      <i class="bi bi-check-circle-fill"></i>
      <span><%=msg1%></span>
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  <% } %>
  <% if (errorMsg != null) { %>
    <div class="alert alert-danger alert-dismissible fade show d-flex align-items-center gap-2" role="alert">
      <i class="bi bi-exclamation-triangle-fill"></i>
      <span><%=errorMsg%></span>
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  <% } %>

  <% if (stk != null) {
       BigDecimal curr = stk.getCurrentPrice();
       BigDecimal prev = stk.getPreviousClose() != null ? stk.getPreviousClose() : curr;
       BigDecimal diff = curr.subtract(prev);
       BigDecimal pct = BigDecimal.ZERO;
       if (prev.compareTo(BigDecimal.ZERO) > 0) {
           pct = diff.divide(prev, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);
       }
       boolean isUp = diff.compareTo(BigDecimal.ZERO) >= 0;
  %>
  <div class="row g-4 align-items-stretch">
    <!-- LEFT: Interactive Stock Price Graph -->
    <div class="col-lg-8">
      <div class="card">
        <div class="d-flex justify-content-between align-items-start flex-wrap gap-3 mb-3">
          <div>
            <div class="d-flex align-items-center gap-2">
              <h3 class="mb-0 fw-bold mono"><%=stk.getSymbol()%></h3>
              <span class="sector-tag">NSE</span>
            </div>
            <div class="text-muted mt-1"><%=stk.getCompanyName()%></div>
          </div>
          <div class="text-end">
            <div class="mono fw-bold" style="font-size:1.8rem;line-height:1.1;">₹<%=curr%></div>
            <div class="<%= isUp ? "chg-up" : "chg-dn" %> mt-1">
              <%= isUp ? "▲ +" : "▼ " %>₹<%=diff.abs()%> (<%= isUp ? "+" : "" %><%=pct%>%) vs prev close
            </div>
          </div>
        </div>

        <div class="chart-box">
          <canvas id="stockPriceChart"></canvas>
        </div>

        <div class="row g-2 mt-3">
          <div class="col-6 col-sm-3">
            <div class="metric-pill">
              <div class="lbl">Prev Close</div>
              <div class="val">₹<%=prev%></div>
            </div>
          </div>
          <div class="col-6 col-sm-3">
            <div class="metric-pill">
              <div class="lbl">Chart High</div>
              <div class="val" id="chartHigh">—</div>
            </div>
          </div>
          <div class="col-6 col-sm-3">
            <div class="metric-pill">
              <div class="lbl">Chart Low</div>
              <div class="val" id="chartLow">—</div>
            </div>
          </div>
          <div class="col-6 col-sm-3">
            <div class="metric-pill">
              <div class="lbl">Avail. Shares</div>
              <div class="val"><%=stk.getAvailableShares()%></div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- RIGHT: Buy / Sell Order Ticket -->
    <div class="col-lg-4">
      <div class="card">
        <h5 class="mb-3"><i class="bi bi-arrow-left-right text-accent me-2"></i>Order Ticket</h5>

        <div class="trade-tabs">
          <button type="button" id="tabBuy" class="trade-tab active-buy" onclick="selectTradeType('BUY')">
            <i class="bi bi-graph-up-arrow me-1"></i> BUY
          </button>
          <button type="button" id="tabSell" class="trade-tab" onclick="selectTradeType('SELL')">
            <i class="bi bi-graph-down-arrow me-1"></i> SELL
          </button>
        </div>

        <form action="${pageContext.request.contextPath}/processTrade" method="post">
          <input type="hidden" name="symbol" value="<%=stk.getSymbol()%>"/>
          <input type="hidden" name="tradeType" id="tradeTypeInput" value="BUY"/>

          <div class="mb-3">
            <label for="quantity" class="form-label">Quantity (Shares)</label>
            <input type="number" class="form-control mono" id="quantity" name="quantity"
                   value="1" min="1" required oninput="updateOrderEstimate()">
          </div>

          <div class="metric-pill mb-3">
            <div class="d-flex justify-content-between small mb-1">
              <span class="text-muted">Market Price</span>
              <span class="mono fw-semibold">₹<%=curr%></span>
            </div>
            <div class="d-flex justify-content-between small mb-1">
              <span class="text-muted">Brokerage (Delivery)</span>
              <span class="mono text-green fw-semibold">₹0.00</span>
            </div>
            <hr class="my-2"/>
            <div class="d-flex justify-content-between align-items-center">
              <span class="fw-semibold">Estimated Total</span>
              <span class="mono fw-bold fs-5 text-accent" id="estimatedTotal">₹<%=curr%></span>
            </div>
          </div>

          <button id="submitTradeBtn" class="btn btn-success btn-lg w-100 fw-bold" type="submit">
            Place BUY Order
          </button>
        </form>

        <div class="sec-badge mt-3">
          <i class="bi bi-lightning-charge-fill"></i> Instant simulated execution · Zero brokerage
        </div>
      </div>
    </div>
  </div>
  <% } else { %>
    <div class="card text-center py-5">
      <h4 class="mb-2">Stock Not Found</h4>
      <p class="text-muted mb-4">We couldn't find the requested stock symbol.</p>
      <div>
        <a href="${pageContext.request.contextPath}/customerhome" class="btn-primary">Return to Markets</a>
      </div>
    </div>
  <% } %>
</div>

<%@include file="footer.jsp" %>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/main.js"></script>
<% if (stk != null) { %>
<script>
  const unitPrice = <%=stk.getCurrentPrice()%>;
  const chartLabels = <%=chartLabelsJson%>;
  const chartPrices = <%=chartPricesJson%>;

  function selectTradeType(type) {
    document.getElementById('tradeTypeInput').value = type;
    const buyTab = document.getElementById('tabBuy');
    const sellTab = document.getElementById('tabSell');
    const btn = document.getElementById('submitTradeBtn');
    if (type === 'BUY') {
      buyTab.className = 'trade-tab active-buy';
      sellTab.className = 'trade-tab';
      btn.className = 'btn btn-success btn-lg w-100 fw-bold';
      btn.textContent = 'Place BUY Order';
    } else {
      buyTab.className = 'trade-tab';
      sellTab.className = 'trade-tab active-sell';
      btn.className = 'btn btn-danger btn-lg w-100 fw-bold';
      btn.textContent = 'Place SELL Order';
    }
  }

  function updateOrderEstimate() {
    const qty = Math.max(0, parseInt(document.getElementById('quantity').value || '0', 10));
    const total = (qty * unitPrice).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    document.getElementById('estimatedTotal').textContent = '₹' + total;
  }

  (function renderStockChart() {
    if (!chartPrices || chartPrices.length === 0) return;
    const high = Math.max(...chartPrices);
    const low = Math.min(...chartPrices);
    document.getElementById('chartHigh').textContent = '₹' + high.toLocaleString('en-IN', { minimumFractionDigits: 2 });
    document.getElementById('chartLow').textContent = '₹' + low.toLocaleString('en-IN', { minimumFractionDigits: 2 });

    const isPositive = chartPrices[chartPrices.length - 1] >= chartPrices[0];
    const lineColor = isPositive ? '#0a7c45' : '#c0392b';
    const ctx = document.getElementById('stockPriceChart').getContext('2d');
    const gradient = ctx.createLinearGradient(0, 0, 0, 300);
    gradient.addColorStop(0, isPositive ? 'rgba(10, 124, 69, 0.25)' : 'rgba(192, 57, 43, 0.25)');
    gradient.addColorStop(1, 'rgba(255, 255, 255, 0.0)');

    new Chart(ctx, {
      type: 'line',
      data: {
        labels: chartLabels,
        datasets: [{
          label: '<%=stk.getSymbol()%> Price (₹)',
          data: chartPrices,
          borderColor: lineColor,
          backgroundColor: gradient,
          borderWidth: 2.5,
          fill: true,
          tension: 0.35,
          pointRadius: 3,
          pointHoverRadius: 6,
          pointBackgroundColor: lineColor
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        interaction: { mode: 'index', intersect: false },
        plugins: {
          legend: { display: false },
          tooltip: {
            callbacks: {
              label: function(c) {
                return ' ₹' + Number(c.parsed.y).toLocaleString('en-IN', { minimumFractionDigits: 2 });
              }
            }
          }
        },
        scales: {
          x: {
            grid: { display: false },
            ticks: { maxTicksLimit: 7, font: { family: 'DM Mono', size: 11 } }
          },
          y: {
            grid: { color: 'rgba(0,0,0,0.06)' },
            ticks: {
              font: { family: 'DM Mono', size: 11 },
              callback: function(v) { return '₹' + Number(v).toLocaleString('en-IN'); }
            }
          }
        }
      }
    });
  })();
</script>
<% } %>
</body>
</html>
