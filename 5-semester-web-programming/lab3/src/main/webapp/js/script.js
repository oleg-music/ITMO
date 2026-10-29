const canvas = document.getElementById("graph");
const form = document.getElementById("point-form");
const xInput = document.getElementById("x");
const yInput = document.getElementById("y");
const rInput = document.getElementById("r");
const errorBox = document.getElementById("form-error");
const resultsBody = document.getElementById("results-body");

const rScale = 150;
const halfRScale = rScale / 2;
const halfTickLength = 5;

function drawGraph() {
    const context = canvas.getContext("2d");
    const centerX = canvas.width / 2;
    const centerY = canvas.height / 2;
    const r = Number(rInput.value);

    context.clearRect(0, 0, canvas.width, canvas.height);
    drawArea(context, centerX, centerY);
    drawAxes(context, centerX, centerY);
    drawTicks(context, centerX, centerY);
    drawLabels(context, centerX, centerY, r);
    drawResultPoints(context, centerX, centerY, r);
}

function drawArea(context, centerX, centerY) {
    context.fillStyle = "rgba(128, 90, 213, 0.75)";

    // Прямоугольник в I четверти.
    context.fillRect(
        centerX, centerY - rScale,
        halfRScale, rScale
    );

    // Четверть круга в III четверти.
    context.beginPath();
    context.moveTo(centerX, centerY);
    context.arc(
        centerX, centerY, halfRScale,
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

    context.moveTo(centerX, 450);
    context.lineTo(centerX, 50);

    context.moveTo(50, centerY);
    context.lineTo(450, centerY);

    // Стрелка Y.
    context.moveTo(centerX - 5, 60);
    context.lineTo(centerX, 50);
    context.lineTo(centerX + 5, 60);

    // Стрелка X.
    context.moveTo(440, centerY - 5);
    context.lineTo(450, centerY);
    context.lineTo(440, centerY + 5);

    context.stroke();
}

function drawTicks(context, centerX, centerY) {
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

function drawLabels(context, centerX, centerY, r) {
    context.fillStyle = "black";
    context.font = "25px fantasy";
    context.textAlign = "center";
    context.textBaseline = "bottom";

    context.fillText("X", 445, centerY - 5);
    context.fillText("Y", centerX + 20, 50);

    for (const offset of [
        -rScale, -halfRScale, halfRScale, rScale
    ]) {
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
    const scale = rScale / r;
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

form.addEventListener("submit", event => {
    clearError();

    const xText = xInput.value.trim().replace(",", ".");
    const x = Number(xText);
    const y = Number(yInput.value);
    const r = Number(rInput.value);

    if (!/^-?(\d+(\.\d*)?|\.\d+)$/.test(xText) ||
        x < -5 || x > 5) {
        event.preventDefault();
        showError("X должен быть числом от -5 до 5");
        return;
    }

    if (!Number.isFinite(y) ||
        y < -2 || y > 2 ||
        !Number.isInteger(y * 2)) {
        event.preventDefault();
        showError("Выберите допустимое значение Y");
        return;
    }

    if (!Number.isInteger(r) || r < 1 || r > 5) {
        event.preventDefault();
        showError("Выберите допустимое значение R");
        return;
    }

    xInput.value = xText;
    // При корректных данных форма отправляется методом POST.
});

rInput.addEventListener("change", drawGraph);

form.addEventListener("reset", () => {
    clearError();
    requestAnimationFrame(drawGraph);
});

canvas.addEventListener("click", event => {
    clearError();

    const rect = canvas.getBoundingClientRect();
    const style = getComputedStyle(canvas);

    const paddingLeft = parseFloat(style.paddingLeft);
    const paddingRight = parseFloat(style.paddingRight);
    const paddingTop = parseFloat(style.paddingTop);
    const paddingBottom = parseFloat(style.paddingBottom);

    const contentWidth =
        canvas.clientWidth - paddingLeft - paddingRight;
    const contentHeight =
        canvas.clientHeight - paddingTop - paddingBottom;

    const pixelX = (
        event.clientX - rect.left -
        parseFloat(style.borderLeftWidth) - paddingLeft
    ) * canvas.width / contentWidth;

    const pixelY = (
        event.clientY - rect.top -
        parseFloat(style.borderTopWidth) - paddingTop
    ) * canvas.height / contentHeight;

    const r = Number(rInput.value);
    const centerX = canvas.width / 2;
    const centerY = canvas.height / 2;

    const x = (pixelX - centerX) * r / rScale;
    const y = (centerY - pixelY) * r / rScale;

    if (pixelX < 0 || pixelX > canvas.width ||
        pixelY < 0 || pixelY > canvas.height ||
        !Number.isFinite(x) ||
        !Number.isFinite(y) ||
        x < -5 || x > 5 || y < -2 || y > 2) {
        showError(
            "Невозможно определить допустимые координаты точки"
        );
        return;
    }

    // Приводим Y к ближайшему разрешённому значению.
    const selectedY = Math.round(y * 2) / 2;

    xInput.value = String(Number(x.toFixed(3)));
    yInput.value = String(selectedY);

    form.requestSubmit();
});

drawGraph();
