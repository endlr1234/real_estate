
// 호실 라인별 펼쳐보기
const roomGrid = document.getElementById('roomGrid');
const roomLineView = document.getElementById('roomLineView');

const lineButtons = document.querySelectorAll('.room-line-btn');
let currentLineNumber = null;

const showAllRoomsButton = document.getElementById('showAllRooms');


// 호실 상태 표시
function getRoomStatusText(status) {

    switch (status) {
        case 'NONE':
            return '없음';
        case 'SALE':
            return '매매';
        case 'JEONSE':
            return '전세';
        case 'MONTHLY_RENT':
            return '월세';
        default:
            return '미확인';
    }
}


// 라인 버튼 클릭
lineButtons.forEach(button => {

    button.addEventListener('click', function () {

        const lineNumber = this.dataset.line;
        currentLineNumber = lineNumber;

        // 기존 호실 블록 가져오기
        const rooms = Array.from(
            roomGrid.querySelectorAll('.room-block')
        );

        // 번호 마지막 자리가 선택한 라인인 호실만 필터링
        const filteredRooms = rooms.filter(room => {

            const number = room.dataset.number;

            return number &&
                number.trim().endsWith(lineNumber);
        });

        // 층 순서대로 정렬
        filteredRooms.sort((a, b) => {
            return Number(b.dataset.number) -
                   Number(a.dataset.number);
        });

        // 기존 표시 초기화
        roomLineView.innerHTML = '';

        // 선택한 호실 정보 생성
        filteredRooms.forEach(room => {

            const roomNumber = room.dataset.number;
            const status = room.dataset.status || 'NONE';
            const advertised = room.dataset.advertised === 'true';
            const lessorName = room.dataset.lessorName || '';
            const lessorPhone = room.dataset.lessorPhone || '';
            const text = room.dataset.text || '';

            // 기존 호실 블록 복사
            const roomBlock = room.cloneNode(true);

            // 한 줄 영역
            const row = document.createElement('div');
            row.className = 'room-line-row';

            // 오른쪽 정보 영역
            const info = document.createElement('div');
            info.className = 'room-line-info';

            info.innerHTML = `
                <div class="room-line-field field-status">
                    <small>상태</small>
                    <select class="form-select form-select-sm">
                        <option value="NONE" ${status === 'NONE' ? 'selected' : ''}>없음</option>
                        <option value="SALE" ${status === 'SALE' ? 'selected' : ''}>매매</option>
                        <option value="JEONSE" ${status === 'JEONSE' ? 'selected' : ''}>전세</option>
                        <option value="MONTHLY_RENT" ${status === 'MONTHLY_RENT' ? 'selected' : ''}>월세</option>
                    </select>
                </div>

                <div class="room-line-field field-advertisement">
                    <small>광고</small>
                    <input type="checkbox"
                           class="form-check-input"
                           ${advertised ? 'checked' : ''}>
                </div>

                <div class="room-line-field field-owner">
                    <small>소유자</small>
                    <input type="text"
                           class="form-control form-control-sm"
                           value="${lessorName}">
                </div>

                <div class="room-line-field field-phone">
                    <small>번호</small>
                    <input type="text"
                           class="form-control form-control-sm"
                           value="${lessorPhone}">
                </div>

                <div class="room-line-field field-memo">
                    <small>메모</small>
                    <input type="text"
                           class="form-control form-control-sm"
                           value="${text}">
                </div>

                <div class="room-line-field field-save">
                    <button type="button" class="btn btn-outline-primary">
                        저장
                    </button>
                </div>
            `;

            row.appendChild(roomBlock);
            row.appendChild(info);

            roomLineView.appendChild(row);
        });

        // 기존 그리드 숨기기
        roomGrid.classList.add('d-none');

        // 선택한 라인 표시
        roomLineView.classList.remove('d-none');
    });
});


// 전체 호실 버튼
showAllRoomsButton.addEventListener('click', function () {

    currentLineNumber = null;

    roomLineView.innerHTML = '';
    roomLineView.classList.add('d-none');
    roomGrid.classList.remove('d-none');
});

// 라인 화면 호실 저장 버튼
roomLineView.addEventListener('click', async function (event) {

    const saveButton = event.target.closest('.field-save button');

    if (!saveButton) return;

    const isAdvertisementAutoSave = saveButton?.dataset.autoSave === 'true';
    if (saveButton) saveButton.dataset.autoSave = 'false';

    const row = saveButton.closest('.room-line-row');
    const roomBlock = row.querySelector('.room-block');
    const roomId = roomBlock.dataset.roomId;

    const roomData = {
        number: roomBlock.dataset.number,
        lessorName: row.querySelector('.field-owner input').value,
        lessorPhone: row.querySelector('.field-phone input').value,
        tenantId: roomBlock.dataset.tenantId || null,
        status: row.querySelector('.field-status select').value,
        advertised: row.querySelector('.field-advertisement input').checked,
        text: row.querySelector('.field-memo input').value
    };

    try {

        saveButton.disabled = true;

        const updatedRoom = await saveRoom(roomId, roomData);

        // 기존 호실 블록 데이터 갱신
        const originalRoom = roomGrid.querySelector(
            `.room-block[data-room-id="${roomId}"]`
        );

        if (originalRoom) {

            originalRoom.dataset.status = updatedRoom.status;
            originalRoom.dataset.advertised = updatedRoom.advertised;
            originalRoom.dataset.number = updatedRoom.number;
            originalRoom.dataset.lessorName = updatedRoom.lessorName;
            originalRoom.dataset.lessorPhone = updatedRoom.lessorPhone;
            originalRoom.dataset.text = updatedRoom.text;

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

            originalRoom.classList.add(statusClass[updatedRoom.status]);
        }

        if (!isAdvertisementAutoSave) {
            alert('저장되었습니다.');
        }

        // 현재 라인 화면 갱신
        const lineButton = document.querySelector(
            `.room-line-btn[data-line="${currentLineNumber}"]`
        );

        lineButton?.click();

    } catch (error) {
        alert(error.message);

    } finally {
        saveButton.disabled = false;
    }
});

// 광고 체크박스 변경 시 자동 저장
roomLineView.addEventListener('change', function (event) {

    if (!event.target.matches('.field-advertisement input[type="checkbox"]')) {
        return;
    }

    const row = event.target.closest('.room-line-row');
    const saveButton = row.querySelector('.field-save button');

    saveButton.dataset.autoSave = 'true';
    saveButton.click();
});