const dialog = document.getElementById("clear-dialog");

document.getElementById("open-clear-dialog").addEventListener("click", () => {
    dialog.showModal();
});

document.getElementById("cancel-clear").addEventListener("click", () => {
    dialog.close();
});
