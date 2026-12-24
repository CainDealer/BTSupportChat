const $ = id => document.getElementById(id);

async function getJson(url, options) {
    const response = await fetch(url, options);
    if (!response.ok) throw new Error(response.status);
    return response.json();
}

function renderMessage(message, myRole) {
    if (document.querySelector(`[data-id="${message.id}"]`)) return;
    const box = document.createElement("div");
    box.className = message.role === myRole ? "msg mine" : "msg";
    box.dataset.id = message.id;
    const meta = document.createElement("small");
    meta.textContent = `${message.sender}, ${new Date(message.sentAt).toLocaleTimeString("vi-VN")}`;
    box.append(meta, message.content);
    $("messages").append(box);
    $("messages").scrollTop = $("messages").scrollHeight;
}

function connect(onConnected) {
    const client = new StompJs.Client({
        brokerURL: `${location.protocol === "https:" ? "wss" : "ws"}://${location.host}/ws`,
        reconnectDelay: 3000,
        onConnect: () => {
            $("status").textContent = "Đã kết nối";
            $("send").disabled = false;
            onConnected(client);
        },
        onWebSocketClose: () => {
            $("status").textContent = "Mất kết nối, đang thử lại";
            $("send").disabled = true;
        }
    });
    client.activate();
    return client;
}

function bindSend(getClient, getRoomId, role) {
    $("form").onsubmit = event => {
        event.preventDefault();
        const content = $("input").value.trim();
        const client = getClient();
        if (!content || !getRoomId() || !client?.connected) return;
        client.publish({ destination: `/app/chat/${getRoomId()}`, body: JSON.stringify({ role, content }) });
        $("input").value = "";
    };
}
