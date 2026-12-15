// 호실 정보 저장 공통 함수
async function saveRoom(roomId, roomData) {

    const response = await fetch(`/room/${roomId}/edit`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            ...getCsrfHeaders()
        },
        body: JSON.stringify(roomData)
    });

    if (!response.ok) {
        throw new Error('저장에 실패했습니다.');
    }

    return await response.json();
}