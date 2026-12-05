let previousStats = { reqs: -1, stock: -1, crit: -1, closed: -1 };

async function loadData() {
    try {
        const res = await fetch('/api/data');
        const data = await res.json();

        // Update Raw JSON log
        document.getElementById('jsonLog').textContent = JSON.stringify(data, null, 2);

        // Calculate Stats
        const newReqs = data.requests.length;
        const newCrit = data.areas.filter(a => a.danger === 'CRITICAL').length;
        const newClosed = data.areas.filter(a => !a.road).length;
        let newStock = 0;
        data.warehouses.forEach(w => newStock += (w.food + w.water + w.med));

        // Trigger Animations only if data actually changed
        animateStat('stat-requests', newReqs, 'reqs');
        animateStat('stat-stock', newStock.toLocaleString(), 'stock');
        animateStat('stat-critical', newCrit, 'crit');
        animateStat('stat-closed', newClosed, 'closed');

        // Render Neighborhoods
        let areaHtml = '';
        let areaOptions = '';
        data.areas.forEach(a => {
            const roadTag = a.road
                ? `<span style="color:var(--success);cursor:pointer;font-weight:600;" onclick="doAction('toggle_road&area=${encodeURIComponent(a.name)}', 'Road Opened')">OPEN</span>`
                : `<span style="color:var(--danger);cursor:pointer;font-weight:600;" onclick="doAction('toggle_road&area=${encodeURIComponent(a.name)}', 'Road Closed')">CLOSED</span>`;

            areaHtml += `<tr>
                <td style="font-weight:500;">${a.name}</td>
                <td><span class="tag ${a.danger}">${a.danger}</span></td>
                <td>${a.score}</td>
                <td>${roadTag}</td>
            </tr>`;
            areaOptions += `<option value="${a.name}">${a.name}</option>`;
        });
        document.getElementById('areaBody').innerHTML = areaHtml;

        const reqAreaSelect = document.getElementById('reqArea');
        if (reqAreaSelect) reqAreaSelect.innerHTML = areaOptions;

        // Render Warehouses
        let wHtml = '';
        let wOptions = '';
        data.warehouses.forEach(w => {
            wHtml += `<div class="warehouse-item">
                <div style="display:flex; justify-content:space-between; font-size: 14px; font-weight: 500; margin-bottom: 4px;">
                    <span>${w.name}</span>
                </div>
                <div style="font-size: 12px; color: var(--text-muted);">Food: ${w.food}</div>
                <div class="progress-container"><div class="progress-bar bar-food" style="width:${Math.min(100, w.food/5)}%"></div></div>
                
                <div style="font-size: 12px; color: var(--text-muted);">Water: ${w.water}</div>
                <div class="progress-container"><div class="progress-bar bar-water" style="width:${Math.min(100, w.water/5)}%"></div></div>
                
                <div style="font-size: 12px; color: var(--text-muted);">Medical: ${w.med}</div>
                <div class="progress-container"><div class="progress-bar bar-med" style="width:${Math.min(100, w.med*2)}%"></div></div>
            </div>`;
            wOptions += `<option value="${w.name}">${w.name}</option>`;
        });
        document.getElementById('warehouseList').innerHTML = wHtml;

        const restockWSelect = document.getElementById('restockW');
        if (restockWSelect) restockWSelect.innerHTML = wOptions;

        // Render Requests
        let reqHtml = '';
        if (data.requests.length === 0) {
            reqHtml = '<tr><td colspan="4" style="text-align:center; color:var(--text-muted); padding: 24px;">No active requests.</td></tr>';
        } else {
            data.requests.forEach(r => {
                reqHtml += `<tr>
                    <td style="font-weight:500;">${r.area}</td>
                    <td>${r.item}</td>
                    <td>${r.delivered} / ${r.needed}</td>
                    <td><span class="tag ${r.status === 'DONE' ? 'DONE' : r.status}">${r.status}</span></td>
                </tr>`;
            });
        }
        document.getElementById('requestBody').innerHTML = reqHtml;

        // Initialize scroll animations for the newly rendered elements
        setupScrollAnimations();

    } catch (err) {
        showToast("Error connecting to backend", "error");
    }
}

// Triggers the flash animation if the number changed
function animateStat(id, newValue, key) {
    const el = document.getElementById(id);
    if (!el) return;

    if (previousStats[key] !== newValue) {
        el.innerText = newValue;
        el.classList.remove('flash');
        void el.offsetWidth; // Force DOM reflow
        el.classList.add('flash');
        previousStats[key] = newValue;
    }
}

async function doAction(params, successMsg = "Action successful", type = "success") {
    try {
        document.body.style.opacity = '0.8';

        const res = await fetch('/api/action?type=' + params, { method: 'POST' });
        const data = await res.json();

        document.body.style.opacity = '1';

        if (data.log) {
            document.getElementById('systemLog').textContent = data.log;
        }

        if (successMsg) {
            showToast(successMsg, type);
        }

        loadData();
    } catch (e) {
        document.body.style.opacity = '1';
        showToast("Failed to execute action", "error");
    }
}

function resetSystem() {
    if (confirm("Are you sure you want to clear all data and re-run the simulation? This cannot be undone.")) {
        doAction('reset', 'System reset to default state', 'success');
    }
}

async function addRequest() {
    const area = encodeURIComponent(document.getElementById('reqArea').value);
    const item = document.getElementById('reqItem').value;
    const amount = document.getElementById('reqAmount').value;
    if(!amount || amount <= 0) return showToast("Enter a valid amount", "error");
    await doAction(`add_request&area=${area}&item=${item}&amount=${amount}`, `Request submitted`);
}

async function restock() {
    const w = encodeURIComponent(document.getElementById('restockW').value);
    const item = document.getElementById('restockItem').value;
    const amt = document.getElementById('restockAmt').value;
    if(!amt || amt <= 0) return showToast("Enter a valid amount", "error");
    await doAction(`restock&warehouse=${w}&item=${item}&amount=${amt}`, `Inventory updated`);
}

async function addArea() {
    const name = document.getElementById('newAreaName').value;
    const pop = document.getElementById('newAreaPop').value;
    const danger = document.getElementById('newAreaDanger').value;
    if(!name.trim()) return showToast("Enter an area name", "error");
    await doAction(`add_area&name=${encodeURIComponent(name)}&pop=${pop}&danger=${danger}`, `Zone added`);
    document.getElementById('newAreaName').value = '';
}

async function addWarehouse() {
    const name = document.getElementById('newWName').value;
    const f = document.getElementById('newWFood').value;
    const w = document.getElementById('newWWater').value;
    const m = document.getElementById('newWMed').value;
    if(!name.trim()) return showToast("Enter a warehouse name", "error");
    await doAction(`add_warehouse&name=${encodeURIComponent(name)}&food=${f}&water=${w}&med=${m}`, `Depot added`);
    document.getElementById('newWName').value = '';
}

function showToast(message, type = "success") {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.textContent = message;
    container.appendChild(toast);

    setTimeout(() => {
        toast.style.animation = 'none';
        toast.style.transition = 'all 0.3s ease';
        toast.style.opacity = '0';
        toast.style.transform = 'translateX(100%) scale(0.9)';
        setTimeout(() => { toast.remove(); }, 300);
    }, 3000);
}

// --- SCROLL ANIMATION OBSERVER ---
const observer = new IntersectionObserver((entries) => {
    entries.forEach((entry, index) => {
        if (entry.isIntersecting) {
            setTimeout(() => {
                entry.target.classList.add('visible');
            }, index * 50);
            observer.unobserve(entry.target);
        }
    });
}, {
    threshold: 0.1,
    rootMargin: "0px 0px -50px 0px"
});

function setupScrollAnimations() {
    document.querySelectorAll('.panel').forEach(panel => {
        // Only observe if it doesn't already have the visible class
        if (!panel.classList.contains('visible')) {
            observer.observe(panel);
        }
    });
}

// Initial load
loadData();