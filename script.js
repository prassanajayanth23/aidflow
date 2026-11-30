async function loadData() {
    try {
        const res = await fetch('/api/data');
        const data = await res.json();

        // Render Areas Table
        let areaHtml = '';
        let areaSelectOptions = '';
        data.areas.forEach(a => {
            const roadTag = a.road ? '<span style="color:var(--neon-green);cursor:pointer;" onclick="doAction(\'toggle_road&area=' + encodeURIComponent(a.name) + '\')">OPEN</span>'
                : '<span style="color:var(--neon-red);cursor:pointer;" onclick="doAction(\'toggle_road&area=' + encodeURIComponent(a.name) + '\')">CLOSED</span>';
            areaHtml += `<tr>
                <td style="font-weight:600">${a.name}</td>
                <td><span class="tag ${a.danger}">${a.danger}</span></td>
                <td>${a.pop}</td>
                <td>${a.score}</td>
                <td>${roadTag}</td>
                <td>${a.depot}</td>
            </tr>`;
            // Populate dropdown for adding request
            areaSelectOptions += `<option value="${a.name}">${a.name}</option>`;
        });
        document.getElementById('areaBody').innerHTML = areaHtml;
        document.getElementById('reqArea').innerHTML = areaSelectOptions;

        // Render Warehouses
        let wHtml = '';
        let wSelect = '';
        data.warehouses.forEach(w => {
            wHtml += `<div style="margin-bottom: 15px; border-bottom: 1px solid rgba(255,255,255,0.05); padding-bottom: 10px;">
                <div style="display:flex; justify-content:space-between; font-size: 14px; font-weight: 600; margin-bottom: 8px;">
                    <span>${w.name}</span>
                </div>
                <div style="font-size: 11px; color: var(--text-muted); margin-bottom: 4px;">Food: ${w.food}</div>
                <div class="progress-container" style="margin-bottom: 8px;"><div class="progress-bar bar-food" style="width:${Math.min(100, w.food/5)}%"></div></div>
                
                <div style="font-size: 11px; color: var(--text-muted); margin-bottom: 4px;">Water: ${w.water}</div>
                <div class="progress-container" style="margin-bottom: 8px;"><div class="progress-bar bar-water" style="width:${Math.min(100, w.water/5)}%"></div></div>
                
                <div style="font-size: 11px; color: var(--text-muted); margin-bottom: 4px;">Medical: ${w.med}</div>
                <div class="progress-container"><div class="progress-bar bar-med" style="width:${Math.min(100, w.med*2)}%"></div></div>
            </div>`;
            wSelect += `<option value="${w.name}">${w.name}</option>`;
        });
        document.getElementById('warehouseList').innerHTML = wHtml;
        document.getElementById('restockW').innerHTML = wSelect;

        // Render Requests
        let reqHtml = '';
        if (data.requests.length === 0) {
            reqHtml = '<tr><td colspan="4" style="text-align:center; color:var(--text-muted); padding: 30px;">No active requests. The city is stable.</td></tr>';
        } else {
            data.requests.forEach(r => {
                reqHtml += `<tr>
                    <td style="font-weight:600">${r.area}</td>
                    <td>${r.item}</td>
                    <td>${r.delivered} / ${r.needed}</td>
                    <td><span class="tag ${r.status === 'DONE' ? 'LOW' : r.status}">${r.status}</span></td>
                </tr>`;
            });
        }
        document.getElementById('requestBody').innerHTML = reqHtml;

    } catch (err) {
        showToast("Error connecting to backend", "red");
    }
}

async function doAction(params, msg = "Action successful") {
    try {
        const res = await fetch('/api/action?type=' + params, { method: 'POST' });
        const data = await res.json();

        if (data.log) {
            document.getElementById('systemLog').textContent = data.log;
        }

        if (msg) showToast(msg, "green");
        loadData();
    } catch (e) {
        showToast("Failed to execute action", "red");
    }
}

async function addRequest() {
    const area = encodeURIComponent(document.getElementById('reqArea').value);
    const item = document.getElementById('reqItem').value;
    const amount = document.getElementById('reqAmount').value;
    if(!amount || amount <= 0) return showToast("Enter a valid amount", "red");
    await doAction(`add_request&area=${area}&item=${item}&amount=${amount}`, `Request submitted for ${area}`);
}

async function restock() {
    const w = encodeURIComponent(document.getElementById('restockW').value);
    const item = document.getElementById('restockItem').value;
    const amt = document.getElementById('restockAmt').value;
    await doAction(`restock&warehouse=${w}&item=${item}&amount=${amt}`, `Restocked ${amt} ${item}`);
}

async function addArea() {
    const name = encodeURIComponent(document.getElementById('newAreaName').value);
    const pop = document.getElementById('newAreaPop').value;
    const danger = document.getElementById('newAreaDanger').value;
    if(!name) return showToast("Enter an area name", "red");
    await doAction(`add_area&name=${name}&pop=${pop}&danger=${danger}`, `Neighborhood added`);
    document.getElementById('newAreaName').value = '';
}

async function addWarehouse() {
    const name = encodeURIComponent(document.getElementById('newWName').value);
    const f = document.getElementById('newWFood').value;
    const w = document.getElementById('newWWater').value;
    const m = document.getElementById('newWMed').value;
    if(!name) return showToast("Enter a warehouse name", "red");
    await doAction(`add_warehouse&name=${name}&food=${f}&water=${w}&med=${m}`, `Warehouse added`);
    document.getElementById('newWName').value = '';
}

function showToast(message, color = "blue") {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = 'toast';
    if(color === "green") toast.style.borderLeftColor = 'var(--neon-green)';
    if(color === "red") toast.style.borderLeftColor = 'var(--neon-red)';

    toast.innerHTML = message;
    container.appendChild(toast);
    setTimeout(() => { toast.remove(); }, 3000);
}

loadData();