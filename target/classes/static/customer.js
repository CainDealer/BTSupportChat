let client;
let roomId;

$("join").onsubmit = async event => {
    event.preventDefault();
    const name = $("name").value.trim();
    if (!name) return;
    const room = await getJson("/api/rooms", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name })
    });
    roomId = room.id;
    $("join").hidden = true;
    client = connect(async stomp => {
        stomp.subscribe(`/topic/room/${roomId}`, frame => renderMessage(JSON.parse(frame.body), "CUSTOMER"));
        const history = await getJson(`/api/rooms/${roomId}/messages`);
        history.forEach(message => renderMessage(message, "CUSTOMER"));
    });
};

bindSend(() => client, () => roomId, "CUSTOMER");
