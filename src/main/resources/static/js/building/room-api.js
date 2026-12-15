async function saveRoom(roomId, roomData) {

    const response = await fetch(`/room/${roomId}/edit`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            ...getCsrfHeaders()
        },
        body: JSON.stringify(roomData)
    });

    const responseText = await response.text();

    if (!response.ok) {
        throw new Error('저장에 실패했습니다.');
    }

    return JSON.parse(responseText);
}