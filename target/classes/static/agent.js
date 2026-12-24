let currentRoom;

function addRoom(room) {
    if ($(room.id)) return;
    const button = document.createElement("button");
    button.id = room.id;
    button.textContent = room.customerName;
    button.onclick = () => openRoom(room.id);
    $("rooms").append(button);
}

async function openRoom(roomId) {
    currentRoom = roomId;
    document.querySelectorAll("#rooms button").forEach(b => b.classList.toggle("active", b.id === roomId));
    $(roomId).classList.remove("unread");
    $("messages").replaceChildren();
    const history = await getJson(`/api/rooms/${roomId}/messages`);
    if (currentRoom !== roomId) return;
    history.forEach(message => renderMessage(message, "AGENT"));
}

const client = connect(async stomp => {
    stomp.subscribe("/topic/rooms", frame => addRoom(JSON.parse(frame.body)));
    stomp.subscribe("/topic/messages", frame => {
        const message = JSON.parse(frame.body);
        if (message.roomId === currentRoom) renderMessage(message, "AGENT");
        else $(message.roomId)?.classList.add("unread");
    });
    (await getJson("/api/rooms")).forEach(addRoom);
    if (currentRoom && $(currentRoom)) openRoom(currentRoom);
});

bindSend(() => client, () => currentRoom, "AGENT");
