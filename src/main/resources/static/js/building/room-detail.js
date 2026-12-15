// 사이드 패널 호실정보 불러오기
const roomDetailPanel = document.getElementById('roomDetailPanel');

roomDetailPanel.addEventListener('show.bs.offcanvas', async function (event) {

    const roomId = event.relatedTarget.dataset.roomId;

    try {

        const response = await fetch(`/room/${roomId}/detail`);

        if (!response.ok) {
            throw new Error('호실 정보를 불러오지 못했습니다.');
        }

        const room = await response.json();

        document.getElementById('roomId').value = room.id;
        document.getElementById('roomNumber').value = room.number ?? '';

        document.getElementById('roomLessorName').value = room.lessorName ?? '';
        document.getElementById('roomLessorPhone').value = room.lessorPhone ?? '';

        document.getElementById('tenantId').value = room.tenantId ?? '';
        document.getElementById('roomTenantName').value = room.tenantName ?? '';
        document.getElementById('roomTenantPhone').value = room.tenantPhone ?? '';

        document.getElementById('roomStatus').value = room.status;
        document.getElementById('roomAdvertised').checked = room.advertised;
        document.getElementById('roomText').value = room.text;

        const updatedAtElement = document.getElementById('roomUpdatedAt');

        if (room.memoUpdatedAt) {
            const updatedAt = new Date(room.memoUpdatedAt);
            updatedAtElement.textContent =
                `마지막 수정: ${updatedAt.toLocaleString('ko-KR')}`;
        } else {
            updatedAtElement.textContent = '수정일 정보 없음';
        }

    } catch (error) {
        alert(error.message);
    }
});


// 사이드패널 호실정보 업데이트
async function updateRoom(isAutoSave = false) {

    const roomData = {
        number: document.getElementById('roomNumber').value,

        // 소유자 정보
        lessorName: document.getElementById('roomLessorName').value,
        lessorPhone: document.getElementById('roomLessorPhone').value,

        // 임차인 정보
        tenantId: document.getElementById('tenantId').value || null,

        status: document.getElementById('roomStatus').value,
        advertised: document.getElementById('roomAdvertised').checked,
        text: document.getElementById('roomText').value
    };

    const roomId = document.getElementById('roomId').value;

    try {
        const updatedRoom = await saveRoom(roomId, roomData);

        if (!isAutoSave) {
            alert('저장되었습니다.');
        }

        const originalRoom = roomGrid.querySelector(
            `.room-block[data-room-id="${roomId}"]`
        );

        if (originalRoom) {

            originalRoom.dataset.status = updatedRoom.status;
            originalRoom.dataset.number = updatedRoom.number;
            originalRoom.dataset.lessorName = updatedRoom.lessorName;
            originalRoom.dataset.lessorPhone = updatedRoom.lessorPhone;
            originalRoom.dataset.tenant = updatedRoom.tenantName;
            originalRoom.dataset.tenantId = updatedRoom.tenantId ?? '';
            originalRoom.dataset.text = updatedRoom.text;
            originalRoom.dataset.advertised = updatedRoom.advertised;

            // 광고 표시 갱신
            let indicator = originalRoom.querySelector('.advertisement-indicator');

            if (updatedRoom.advertised) {
                if (!indicator) {
                    indicator = document.createElement('span');
                    indicator.className = 'advertisement-indicator';
                    originalRoom.appendChild(indicator);
                }
            } else {
                indicator?.remove();
            }

            const numberElement = originalRoom.querySelector('strong');

            if (numberElement) {
                numberElement.textContent = roomData.number;
            }

            // 호실 블록 상태 색상 갱신
            originalRoom.classList.remove(
                'room-none',
                'room-sale',
                'room-jeonse',
                'room-monthly_rent'
            );

            const statusClass = {
                NONE: 'room-none',
                SALE: 'room-sale',
                JEONSE: 'room-jeonse',
                MONTHLY_RENT: 'room-monthly_rent'
            };

            originalRoom.classList.add(statusClass[roomData.status]);
        }

        if (currentLineNumber !== null) {

            const lineButton = document.querySelector(
                `.room-line-btn[data-line="${currentLineNumber}"]`
            );

            lineButton?.click();
        }

    } catch (error) {
        alert(error.message);
    }
}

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

// 사이드패널 광고 체크박스 변경 시 자동 저장
document.getElementById('roomAdvertised').addEventListener('change', function () {
    updateRoom(true);
});