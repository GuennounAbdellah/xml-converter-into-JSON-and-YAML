const $ = id => document.getElementById(id);

let result = "";          // last successful output
let resultFormat = "json";

function sendRequest(format) {
    if ($("mode-text").checked) {
        return fetch("/api/convert/text", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ xml: $("xml-text").value, xsd: $("xsd-text").value, format })
        });
    }

    const data = new FormData();
    const xml = $("xml-file").files[0];
    const xsd = $("xsd-file").files[0];
    if (xml) data.append("xml", xml);
    if (xsd) data.append("xsd", xsd);
    data.append("format", format);
    // No Content-Type header here: the browser sets it for FormData
    return fetch("/api/convert/files", { method: "POST", body: data });
}

function showResult(text) {
    result = text;
    $("output").textContent = text;
    $("copy").disabled = !text;
    $("download").disabled = !text;
}

function showErrors(errors) {
    const box = $("errors");
    box.replaceChildren(...errors.map(message => {
        const line = document.createElement("p");
        line.textContent = message; // textContent never runs HTML
        return line;
    }));
    box.hidden = errors.length === 0;
}

$("convert").addEventListener("click", async () => {
    const format = $("format").value;
    showResult("");       // never keep an old result on screen
    showErrors([]);
    $("convert").disabled = true;

    try {
        const response = await sendRequest(format);
        const data = await response.json();
        if (data.success) {
            resultFormat = format;
            showResult(data.result);
        } else {
            showErrors(data.errors ?? [`The request failed (HTTP ${response.status}).`]);
        }
    } catch (error) {
        showErrors(["Could not get an answer from the server. Is Spring Boot running?"]);
    } finally {
        $("convert").disabled = false;
    }
});

$("copy").addEventListener("click", async () => {
    try {
        await navigator.clipboard.writeText(result);
        $("copy").textContent = "Copied";
        setTimeout(() => $("copy").textContent = "Copy", 1500);
    } catch (error) {
        showErrors(["Copying failed. Select the text and copy it manually."]);
    }
});

$("download").addEventListener("click", () => {
    const url = URL.createObjectURL(new Blob([result], { type: "text/plain" }));
    const link = document.createElement("a");
    link.href = url;
    link.download = `converted.${resultFormat}`;
    link.click();
    URL.revokeObjectURL(url);
});