const canvas = document.getElementById('canvas');
const ctx = canvas.getContext('2d');
const centerX = canvas.width / 2;
const centerY = canvas.height / 2;
const scale = 50;
const form = document.getElementById('pointForm');
const tableClearBtn = document.getElementById('tableClearBtn');
const graphClearBtn = document.getElementById('graphClearBtn');
const addBtn = document.getElementById('addBtn');

const LStorage = {
    get(key) {
        try {
            const data = localStorage.getItem(key);
            return data ? JSON.parse(data) : null;
        } catch (e) {
            console.error(e);
            return null;
        }
    },
    set(key, value) {
        try {
            localStorage.setItem(key, value);
        } catch (e) {
            console.error(e);
        }
    },
    remove(key) {
        try {
            localStorage.removeItem(key);
        } catch (e) {
            console.error(e);
        }
    },
    clear() {
        try {
            localStorage.clear();
        } catch (e) {
            console.error(e);
        }
    }
}

const cookieStorage = {
    get(key) {
        try {
            const cookies = document.cookie.split(';');
            for (let cookie of cookies) {
                let values = cookie.split('=')[1];
                if (cookie.split('=')[0].trim() === key) {
                    const data = JSON.parse(decodeURIComponent(values));
                    return data;
                }
            }
            return null;
        } catch (e) {
            console.error(e);
            return null;
        }
    },
    set(name, value, options = {}) {
        options = {
            path: '/',
            ...options
        };

        if (options.expires instanceof Date) {
            options.expires = options.expires.toUTCString();
        }

        let updatedCookie = encodeURIComponent(name) + "=" + encodeURIComponent(JSON.stringify(value));

        for (let optionKey in options) {
            updatedCookie += "; " + optionKey;
            let optionValue = options[optionKey];
            if (optionValue !== true) {
                updatedCookie += "=" + optionValue;
            }
        }

        document.cookie = updatedCookie;
    },
    remove(key) {
        try {
            cookieStorage.set(key, "", {
                'max-age': -1
            })
        } catch (e) {
            console.error(e);
        }
    },
    clear() {
        try {
            const cookies = document.cookie.split(';');
            for (let cookie of cookies) {
                cookieStorage.set(cookie.split('=')[0].trim(), "", {
                    'max-age': -1
                })
            }
        } catch (e) {
            console.error(e);
        }
    }
}

const storage = cookieStorage


function toCanvasX(x) { return centerX + x * scale; }
function toCanvasY(y) { return centerY - y * scale; }
function toMathX(px) { return (px - centerX) / scale; }
function toMathY(py) { return (centerY - py) / scale; }

let points = [];
let results = [];


function drawGrid(R) {
    ctx.strokeStyle = '#cecdcd';
    ctx.fillStyle = '#cecdcd';
    ctx.lineWidth = 1.5;

    ctx.beginPath();
    for (let i = -5; i < 6; i++) {
        ctx.moveTo(10, centerY + scale * i);
        ctx.lineTo(canvas.width - 10, centerY + scale * i);
        ctx.moveTo(centerX + scale * i, 10);
        ctx.lineTo(centerX + scale * i, canvas.height - 10);
    }
    ctx.stroke();

    ctx.strokeStyle = '#333';
    ctx.fillStyle = '#333';

    ctx.beginPath();
    ctx.moveTo(0, centerY);
    ctx.lineTo(canvas.width, centerY);
    ctx.moveTo(centerX, 0);
    ctx.lineTo(centerX, canvas.height);
    ctx.stroke();

    ctx.beginPath();
    ctx.fillStyle = '#333';
    ctx.moveTo(canvas.width, centerY);
    ctx.lineTo(canvas.width - 10, centerY - 5);
    ctx.lineTo(canvas.width - 10, centerY + 5);
    ctx.closePath();
    ctx.fill();

    ctx.beginPath();
    ctx.moveTo(centerX, 0);
    ctx.lineTo(centerX - 5, 10);
    ctx.lineTo(centerX + 5, 10);
    ctx.closePath();
    ctx.fill();

    ctx.font = '13px Arial';

    ctx.textAlign = 'center';
    ctx.textBaseline = 'top';

    function drawX(value, label) {
        const px = toCanvasX(value);

        ctx.beginPath();
        ctx.moveTo(px, centerY - 5);
        ctx.lineTo(px, centerY + 5);
        ctx.stroke();
        ctx.fillText(label, px, centerY + 8);
    }

    drawX(-R, '-R');
    drawX(-R / 2, '-R/2');
    drawX(R / 2, 'R/2');
    drawX(R, 'R');

    ctx.textAlign = 'right';
    ctx.textBaseline = 'middle';

    function drawY(value, label) {
        const py = toCanvasY(value);

        ctx.beginPath();
        ctx.moveTo(centerX - 5, py);
        ctx.lineTo(centerX + 5, py);
        ctx.stroke();
        ctx.fillText(label, centerX - 8, py);
    }

    drawY(-R, '-R');
    drawY(-R / 2, '-R/2');
    drawY(R / 2, 'R/2');
    drawY(R, 'R');

    ctx.textAlign = 'right';
    ctx.textBaseline = 'top';
    ctx.fillText('0', centerX - 5, centerY + 5);

    ctx.textAlign = 'center';
    ctx.textBaseline = 'bottom';
    ctx.fillText('1', centerX + scale - 5, centerY);
    ctx.fillText('1', centerX + 5, centerY - scale);
}

function drawArea(R) {
    ctx.fillStyle = 'rgba(0, 102, 255, 0.69)';
    ctx.lineWidth = 2;

    ctx.beginPath();
    ctx.moveTo(centerX, centerY);
    ctx.lineTo(toCanvasX(-R), centerY);
    ctx.arc(
        centerX,
        centerY,
        R * scale,
        Math.PI,
        Math.PI / 2,
        true
    );
    ctx.closePath();
    ctx.fill();

    ctx.beginPath();
    ctx.rect(
        toCanvasX(0),
        toCanvasY(R),
        R / 2 * scale,
        R * scale
    );
    ctx.fill();

    ctx.beginPath();
    ctx.moveTo(toCanvasX(0), toCanvasY(0));
    ctx.lineTo(toCanvasX(R / 2), toCanvasY(0));
    ctx.lineTo(toCanvasX(0), toCanvasY(-R / 2));
    ctx.closePath();
    ctx.fill();
}

function drawPoint(p) {
    const px = toCanvasX(p.x);
    const py = toCanvasY(p.y);
    const hit = p.hit;

    ctx.beginPath();
    ctx.arc(px, py, 6, 0, Math.PI * 2);
    if (hit) {
        ctx.fillStyle = '#07b624'
    } else {
        ctx.fillStyle = '#c21129'
    }
    ctx.fill();
    ctx.strokeStyle = '#fff';
    ctx.lineWidth = 2;
    ctx.stroke();

    ctx.fillStyle = '#000000';
    ctx.font = '12px Arial';
    ctx.textAlign = 'left';
    ctx.textBaseline = 'bottom';
    ctx.fillText('(' + p.x + ', ' + p.y + ')', px + 10, py - 10);
}

function drawScene(R) {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    drawArea(R);
    drawGrid(R);

    if (points) {
        points.forEach(function (p) {
            drawPoint(p, R)
        });
    }
}


function isHit(x, y, R) {
    const inCircle = (x <= 0 && y <= 0 && x * x + y * y <= R * R);

    const inRect = (x >= 0 && x <= R / 2 && y >= 0 && y <= R);

    const inTriangle = (x >= 0 && x <= R / 2 && y >= -R / 2 && y <= 0 && y >= x - R / 2);

    return inCircle || inRect || inTriangle;
}



function addRowToTable(point) {
    const tbody = document.getElementById('resultsBody');

    const row = document.createElement('tr');

    const tdX = document.createElement('td');
    tdX.textContent = point.x;
    row.appendChild(tdX);

    const tdY = document.createElement('td');
    tdY.textContent = point.y;
    row.appendChild(tdY);

    const tdR = document.createElement('td');
    tdR.textContent = point.r;
    row.appendChild(tdR);

    const tdHit = document.createElement('td');
    tdHit.textContent = point.hit ? 'Yes' : 'No';
    row.appendChild(tdHit);

    const tdTime = document.createElement('td');
    tdTime.textContent = new Date(point.timestamp).toLocaleString('ru-RU');
    row.appendChild(tdTime);

    tbody.appendChild(row);
}

form.addEventListener('submit', async function (event) {
    event.preventDefault();

    const rChecked = document.querySelector('input[name="r"]:checked');
    if (!rChecked) {
        showToast('Выберите R');
        return;
    }
    const R = parseFloat(rChecked.value);
    const requestData = { r: R };


    try {
        let response = await fetch("api/check", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(requestData)
        });

        if (!response.ok) {
            throw new Error("Ошибка сервера: " + response.status);
        }

        let responseData = await response.json();

        ctx.clearRect(0, 0, canvas.width, canvas.height);
        drawArea(R);
        drawGrid(R);
        responseData.forEach(function (r) {
            drawPoint(r);
        })

        responseData.forEach(function (r) {
            addRowToTable(r);
        })
    } catch (e) {
        console.error("Error", e);
    }
});

addBtn.addEventListener('click', async function () {
    const xChecked = document.querySelector('input[name="x"]:checked');
    if (!xChecked) {
        showToast('Выберите X');
        return;
    }
    const X = parseFloat(xChecked.value);

    const yValue = document.getElementById('yInput').value.trim();
    const Y = Number(yValue);
    if (yValue === '' || isNaN(Y) || Y < -3 || Y > 5) {
        showToast('Y должен быть числом от -3 до 5');
        return;
    }

    const point = {
        x: X,
        y: Y,
    };


    let requestData = point;
    try {
        let response = await fetch("api/add", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(requestData)
        });

        if (!response.ok) {
            if (response.status === 400) {
                throw new Error("Duplicate");
            }
            throw new Error("Ошибка сервера: " + response.status);
        }

        let responseData = await response.json();
        

        drawPoint(responseData);
    } catch (e) {
        if (e.message === "Duplicate") {
            showToast("Точка уже есть на графике");
        } else {
            console.error("Error", e);
        }
    }
});

document.addEventListener('DOMContentLoaded', async function () {
    try {
        let response = await fetch("api/history", {
            method: "GET",
        });

        if (!response.ok) {
            throw new Error("Ошибка сервера: " + response.status);
        }

        let responseData = await response.json();
        let tableData = responseData.table;
        let graphData = responseData.graph;
        let R = responseData.currentR;
        

        ctx.clearRect(0, 0, canvas.width, canvas.height);
        drawArea(R);
        drawGrid(R);
        graphData.forEach(function (p) {
            drawPoint(p);
        })

        const tbody = document.getElementById('resultsBody');
        tbody.innerHTML = '';

        tableData.forEach(function (r) {
            addRowToTable(r);
        })
    } catch (e) {
        console.error("Error", e);
    }
});

tableClearBtn.addEventListener('click', async function () {
    try {
        let response = await fetch("api/clearTable", {
            method: "POST"
        });

        if (!response.ok) {
            throw new Error("Ошибка сервера: " + response.status)
        }


        const tbody = document.getElementById('resultsBody');
        tbody.innerHTML = '';
    } catch (e) {
        console.error("Error", e);
    }
});

graphClearBtn.addEventListener('click', async function () {
    try {
        let response = await fetch("api/clearGraph", {
            method: "POST"
        });

        if (!response.ok) {
            throw new Error("Ошибка сервера: " + response.status)
        }

        let R = await response.json();

        ctx.clearRect(0, 0, canvas.width, canvas.height);
        drawArea(R);
        drawGrid(R);

    } catch (e) {
        console.error("Error", e);
    }
});

function showToast(message, type = 'error') {
    const container = document.getElementById('toastContainer');

    const toast = document.createElement('div');
    toast.className = 'toast' + (type === 'success' ? ' success' : '');
    toast.textContent = message;

    container.appendChild(toast);


    setTimeout(function () {
        toast.classList.add('hiding');
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

canvas.addEventListener('click', async function (event) {
    const rect = canvas.getBoundingClientRect();
    const mouseX = event.clientX - rect.left;
    const mouseY = event.clientY - rect.top;
    const X = Math.round(toMathX(mouseX) * 10) / 10;
    const Y = Math.round(toMathY(mouseY) * 10) / 10;

    let isValid = false;
    if (X < -4 || X > 4) { showToast('X должен быть числом от -4 до 4'); isValid = true; }
    if (Y < -3 || Y > 5) { showToast('Y должен быть числом от -3 до 5'); isValid = true; }
    if (isValid) return;

    const point = {
        x: X,
        y: Y,
    };


    let requestData = point;
    try {
        let response = await fetch("api/add", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(requestData)
        });

        if (!response.ok) {
            if (response.status === 400) {
                throw new Error("Duplicate");
            }
            throw new Error("Ошибка сервера: " + response.status);
        }

        let responseData = await response.json();
        

        drawPoint(responseData);
    } catch (e) {
        if (e.message === "Duplicate") {
            showToast("Точка уже есть на графике");
        } else {
            console.error("Error", e);
        }
    }
})

