const canvas = document.getElementById("graph");
const form = document.getElementById("point-form");
const xInputs = form.querySelectorAll('input[name="x"]');
const radiusButtons = form.querySelectorAll(".radius-button");
const clickForm = document.getElementById("click-form");
const yInput = document.getElementById("y");
const rInput = document.getElementById("r");
const errorBox = document.getElementById("form-error");
const resultsBody = document.getElementById("results-body");

const unitScale = 45;
const graphRadius = 3;
const graphScale = graphRadius * unitScale;
const allowedR = [1, 1.5, 2, 2.5, 3];
const halfTickLength = 5;

function drawGraph() {
    const context = canvas.getContext("2d");
    const centerX = canvas.width / 2;
    const centerY = canvas.height / 2;
    const r = Number(rInput.value);
    const displayedRadius = allowedR.includes(r) ? r : graphRadius;

    context.clearRect(0, 0, canvas.width, canvas.height);
    drawArea(context, centerX, centerY, graphScale);
    drawAxes(context, centerX, centerY);
    drawTicks(context, centerX, centerY, graphScale);
    drawLabels(context, centerX, centerY, displayedRadius, graphScale);

    if (allowedR.includes(r)) {
        drawResultPoints(context, centerX, centerY, r);
    }
}

function drawArea(context, centerX, centerY, rScale) {
    const halfRScale = rScale / 2;
    context.fillStyle = "rgba(128, 90, 213, 0.75)";

    // Квадрат в I четверти.
    context.fillRect(
        centerX, centerY - rScale,
        rScale, rScale
    );

    // Четверть круга в III четверти.
    context.beginPath();
    context.moveTo(centerX, centerY);
    context.arc(
        centerX, centerY, rScale,
        Math.PI / 2, Math.PI
    );
    context.closePath();
    context.fill();

    // Треугольник в IV четверти.
    context.beginPath();
    context.moveTo(centerX, centerY);
    context.lineTo(centerX + halfRScale, centerY);
    context.lineTo(centerX, centerY + halfRScale);
    context.closePath();
    context.fill();
}

function drawAxes(context, centerX, centerY) {
    context.strokeStyle = "black";
    context.lineWidth = 2;
    context.beginPath();

    context.moveTo(centerX, 485);
    context.lineTo(centerX, 15);

    context.moveTo(15, centerY);
    context.lineTo(485, centerY);

    // Стрелка Y.
    context.moveTo(centerX - 5, 25);
    context.lineTo(centerX, 15);
    context.lineTo(centerX + 5, 25);

    // Стрелка X.
    context.moveTo(475, centerY - 5);
    context.lineTo(485, centerY);
    context.lineTo(475, centerY + 5);

    context.stroke();
}

function drawTicks(context, centerX, centerY, rScale) {
    const halfRScale = rScale / 2;
    context.beginPath();

    for (const offset of [
        -rScale, -halfRScale, halfRScale, rScale
    ]) {
        context.moveTo(
            centerX + offset, centerY - halfTickLength
        );
        context.lineTo(
            centerX + offset, centerY + halfTickLength
        );

        context.moveTo(
            centerX - halfTickLength, centerY + offset
        );
        context.lineTo(
            centerX + halfTickLength, centerY + offset
        );
    }

    context.stroke();
}

function drawLabels(context, centerX, centerY, r, rScale) {
    const halfRScale = rScale / 2;
    context.fillStyle = "black";
    context.font = "13px system-ui, sans-serif";
    context.textAlign = "center";
    context.textBaseline = "bottom";

    context.fillText("X", 480, centerY - 5);
    context.fillText("Y", centerX + 17, 15);

    const offsets = [-rScale, -halfRScale, halfRScale, rScale];
    for (let i = 0; i < offsets.length; i++) {
        const offset = offsets[i];
        context.textAlign = "center";
        context.textBaseline = "bottom";

        context.fillText(
            String(offset / rScale * r),
            centerX + offset, centerY - 5
        );

        context.textAlign = "left";
        context.textBaseline = "middle";

        context.fillText(
            String(-offset / rScale * r),
            centerX + 10, centerY + offset
        );
    }
}

function drawResultPoints(context, centerX, centerY, r) {
    const scale = graphScale / r;
    const rows = resultsBody.querySelectorAll(
        "tr[data-x][data-y][data-r][data-hit]"
    );

    rows.forEach(row => {
        const x = Number(row.dataset.x);
        const y = Number(row.dataset.y);
        const pointR = Number(row.dataset.r);

        if (pointR !== r ||
            !Number.isFinite(x) ||
            !Number.isFinite(y)) {
            return;
        }

        context.beginPath();
        context.arc(
            centerX + x * scale,
            centerY - y * scale,
            5, 0, 2 * Math.PI
        );

        context.fillStyle =
            row.dataset.hit === "true" ? "green" : "red";
        context.fill();
    });
}

function showError(message) {
    errorBox.textContent = message;
    errorBox.classList.add("error-active");
}

function clearError() {
    errorBox.textContent =
        "Тут будут сообщения об ошибках...";
    errorBox.classList.remove("error-active");
}

function updateRadiusButtons() {
    radiusButtons.forEach(button => {
        const selected = button.dataset.r === rInput.value;
        button.classList.toggle("selected", selected);
        button.setAttribute("aria-pressed", String(selected));
    });
}

radiusButtons.forEach(button => {
    button.addEventListener("click", () => {
        rInput.value = button.dataset.r;
        updateRadiusButtons();
        clearError();
        drawGraph();
    });
});

form.addEventListener("submit", event => {
    clearError();

    const selectedX = [...xInputs].filter(input => input.checked);
    const yText = yInput.value.trim().replace(",", ".");
    const y = Number(yText);
    const r = Number(rInput.value);

    let error = "";
    if (selectedX.length === 0 || selectedX.some(input =>
        !Number.isInteger(Number(input.value)) || Number(input.value) < -3 || Number(input.value) > 5)) {
        error = "Выберите хотя бы одно допустимое значение X";
    } else if (!/^-?(\d+(\.\d*)?|\.\d+)$/.test(yText) ||
        !Number.isFinite(y) || y <= -3 || y >= 3) {
        error = "Y должен быть числом из интервала (-3; 3)";
    } else if (!allowedR.includes(r)) {
        error = "Выберите допустимое значение R";
    }

    if (error) {
        event.preventDefault();
        showError(error);
        return;
    }
    yInput.value = yText;
});

form.addEventListener("reset", () => {
    requestAnimationFrame(() => {
        // Hidden input не сбрасывается браузером как обычное текстовое поле.
        rInput.value = "";
        clearError();
        updateRadiusButtons();
        drawGraph();
    });
});

canvas.addEventListener("click", event => {
    clearError();
    const r = Number(rInput.value);
    if (!allowedR.includes(r)) {
        showError("Невозможно определить координаты точки: выберите R");
        return;
    }

    const rect = canvas.getBoundingClientRect();
    const style = getComputedStyle(canvas);
    const paddingLeft = parseFloat(style.paddingLeft);
    const paddingRight = parseFloat(style.paddingRight);
    const paddingTop = parseFloat(style.paddingTop);
    const paddingBottom = parseFloat(style.paddingBottom);
    const contentWidth = rect.width - parseFloat(style.borderLeftWidth)
        - parseFloat(style.borderRightWidth) - paddingLeft - paddingRight;
    const contentHeight = rect.height - parseFloat(style.borderTopWidth)
        - parseFloat(style.borderBottomWidth) - paddingTop - paddingBottom;

    const pixelX = (event.clientX - rect.left -
        parseFloat(style.borderLeftWidth) - paddingLeft) * canvas.width / contentWidth;
    const pixelY = (event.clientY - rect.top -
        parseFloat(style.borderTopWidth) - paddingTop) * canvas.height / contentHeight;

    if (pixelX < 0 || pixelX > canvas.width || pixelY < 0 || pixelY > canvas.height ||
        !Number.isFinite(pixelX) || !Number.isFinite(pixelY)) {
        showError("Невозможно определить координаты точки");
        return;
    }

    const displayScale = graphScale / r;
    const x = (pixelX - canvas.width / 2) / displayScale;
    const y = (canvas.height / 2 - pixelY) / displayScale;

    // Клик отправляет одну точку, не меняя допустимые значения checkbox.
    document.getElementById("click-x").value = String(Number(x.toFixed(3)));
    document.getElementById("click-y").value = String(Number(y.toFixed(3)));
    document.getElementById("click-r").value = rInput.value;
    void submitClickPoint();
});

async function submitClickPoint() {
    try {
        const response = await fetch(clickForm.action, {
            method: "POST",
            body: new URLSearchParams(new FormData(clickForm)),
            headers: {"X-Requested-With": "XMLHttpRequest"}
        });
        const html = await response.text();
        const page = new DOMParser().parseFromString(html, "text/html");
        const nextResultsBody = page.querySelector("#results-body");

        if (nextResultsBody) {
            resultsBody.replaceChildren(
                ...[...nextResultsBody.childNodes].map(node =>
                    document.importNode(node, true))
            );
        }

        if (!response.ok) {
            showError(page.querySelector("#form-error")?.textContent.trim() ||
                "Не удалось проверить точку");
            drawGraph();
            return;
        }

        if (response.redirected) {
            const responseUrl = new URL(response.url);
            history.replaceState(null, "", responseUrl.pathname + responseUrl.search);
        }
        clearError();
        drawGraph();
    } catch (error) {
        showError("Не удалось отправить точку");
    }
}

updateRadiusButtons();
drawGraph();
