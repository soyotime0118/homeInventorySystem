const $ = selector => document.querySelector(selector);

let locations = [];
let items = [];
let selected = null;

async function api(method, url, body) {
    const response = await fetch(url, {
        method,
        headers: body ? {'Content-Type': 'application/json'} : {},
        body: body ? JSON.stringify(body) : undefined
    });
    const text = await response.text();
    let data = null;
    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = text;
    }
    if (!response.ok) {
        throw new Error(data?.message || (response.status === 409 ? '이미 있는 이름입니다' : '요청을 처리하지 못했습니다'));
    }
    return data;
}

function toast(message) {
    const element = $('#toast');
    element.textContent = message;
    element.hidden = false;
    clearTimeout(toast.timer);
    toast.timer = setTimeout(() => element.hidden = true, 3000);
}

/** 요청을 실행하고 목록을 다시 읽는다. 실패하면 이유를 보여 준다. */
async function run(action, done) {
    try {
        await action();
        if (done) toast(done);
    } catch (error) {
        toast(error.message);
    }
    try {
        await refresh();
    } catch {
        toast('서버에 연결할 수 없습니다');
    }
}

function element(tag, text, className) {
    const node = document.createElement(tag);
    if (text !== undefined) node.textContent = text;
    if (className) node.className = className;
    return node;
}

function button(label, onClick, title) {
    const node = element('button', label);
    node.type = 'button';
    node.setAttribute('aria-label', title);
    node.addEventListener('click', onClick);
    return node;
}

function daysUntil(date) {
    const [year, month, day] = date.split('-').map(Number);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    return Math.round((new Date(year, month - 1, day) - today) / 86400000);
}

function expiryText(date) {
    const days = daysUntil(date);
    if (days < 0) return `${date} (${-days}일 지남)`;
    if (days === 0) return `${date} (오늘까지)`;
    return `${date} (${days}일 남음)`;
}

function itemRow(item) {
    const row = element('li');
    const info = element('button', undefined, 'info');
    info.type = 'button';
    info.addEventListener('click', () => openEdit(item));
    info.append(element('strong', item.itemName));

    const place = locations.find(location => location.id === item.locationId)?.name;
    info.append(element('span', [place, item.brand].filter(Boolean).join(' · ')));
    if (item.expiryDate) {
        info.append(element('span', expiryText(item.expiryDate), daysUntil(item.expiryDate) <= 7 ? 'warn' : ''));
    }

    const count = element('b', String(item.quantity), item.quantity < item.minQuantity ? 'warn' : '');
    const use = button('−1', () => run(() => api('PATCH', `/inventory/use/${item.inventoryId}/1`)), `${item.itemName} 1개 사용`);
    use.disabled = item.quantity < 1;
    const buy = button('구입', () => openPurchase(item), `${item.itemName} 구입`);

    row.append(info, count, use, buy);
    return row;
}

function fill(list, rows, emptyText) {
    $(list).replaceChildren(...(rows.length ? rows.map(itemRow) : [element('li', emptyText, 'empty')]));
}

function renderStock() {
    const keyword = $('#keyword').value.trim().toLowerCase();
    const locationId = Number($('#locationFilter').value);
    const rows = items
        .filter(item => item.itemName.toLowerCase().includes(keyword))
        .filter(item => !locationId || item.locationId === locationId)
        .sort((a, b) => a.itemName.localeCompare(b.itemName, 'ko'));
    fill('#stockList', rows, items.length ? '조건에 맞는 물품이 없습니다' : '등록된 물품이 없습니다');
}

function fillOptions(select, first) {
    const value = select.value;
    const options = locations.map(location => new Option(location.name, location.id));
    select.replaceChildren(new Option(first, ''), ...options);
    select.value = value;
}

async function refresh() {
    const [places, all, low, expiring] = await Promise.all([
        api('GET', '/locations'),
        api('GET', '/inventory'),
        api('GET', '/inventory/low-stock'),
        api('GET', '/inventory/expiring?days=7')
    ]);
    locations = places;
    items = all;

    fillOptions($('#locationFilter'), '모든 위치');
    fillOptions($('#addForm').locationId, '선택하세요');
    fillOptions($('#editForm').locationId, '선택하세요');
    renderStock();
    fill('#lowList', low, '부족한 물품이 없습니다');
    fill('#expiringList', expiring, '곧 만료되는 물품이 없습니다');
    $('#placeList').replaceChildren(...(locations.length
        ? locations.map(location => element('li', location.name))
        : [element('li', '위치를 먼저 추가해 주세요', 'empty')]));
}

function values(form) {
    const data = Object.fromEntries(new FormData(form));
    for (const key of Object.keys(data)) {
        data[key] = data[key].trim() || null;
    }
    return data;
}

function openPurchase(item) {
    selected = item;
    const form = $('#purchaseForm');
    form.reset();
    form.querySelector('h2').textContent = `${item.itemName} 구입`;
    $('#purchaseDialog').returnValue = '';
    $('#purchaseDialog').showModal();
}

function openEdit(item) {
    selected = item;
    const form = $('#editForm');
    form.reset();
    for (const key of ['itemName', 'locationId', 'minQuantity', 'expiryDate', 'brand', 'purchaseLocation']) {
        form[key].value = item[key] ?? '';
    }
    $('#editDialog').returnValue = '';
    $('#editDialog').showModal();
}

$('#purchaseDialog').addEventListener('close', event => {
    if (event.target.returnValue !== 'ok') return;
    const {quantity, expiryDate} = values($('#purchaseForm'));
    const query = expiryDate ? `?expiryDate=${expiryDate}` : '';
    run(() => api('PUT', `/inventory/purchase/${selected.inventoryId}/${quantity}${query}`), '구입했습니다');
});

$('#editDialog').addEventListener('close', event => {
    const choice = event.target.returnValue;
    if (choice === 'ok') {
        run(() => api('PUT', '/inventory/update', {...values($('#editForm')), inventoryId: selected.inventoryId}), '저장했습니다');
    } else if (choice === 'delete' && confirm(`${selected.itemName}을(를) 삭제할까요?`)) {
        run(() => api('DELETE', `/inventory/${selected.inventoryId}`), '삭제했습니다');
    }
});

$('#addForm').addEventListener('submit', event => {
    event.preventDefault();
    const form = event.target;
    run(async () => {
        await api('POST', '/inventory/register', values(form));
        form.reset();
    }, '등록했습니다');
});

$('#placeForm').addEventListener('submit', event => {
    event.preventDefault();
    const form = event.target;
    run(async () => {
        await api('POST', '/locations', values(form));
        form.reset();
    }, '추가했습니다');
});

$('#keyword').addEventListener('input', renderStock);
$('#locationFilter').addEventListener('change', renderStock);

document.querySelectorAll('nav button').forEach(tab => tab.addEventListener('click', () => {
    document.querySelectorAll('nav button').forEach(other => other.removeAttribute('aria-current'));
    tab.setAttribute('aria-current', 'page');
    document.querySelectorAll('main section').forEach(section => section.hidden = section.id !== tab.dataset.tab);
}));

document.addEventListener('visibilitychange', () => {
    if (!document.hidden) run(async () => {});
});

run(async () => {});
