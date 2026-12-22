const roomDetailPanel = document.getElementById('roomDetailPanel');
const lessorContainer = document.getElementById('lessorContainer');
const addLessorButton = document.getElementById('addLessor');

// 최초 HTML의 소유자 입력 행을 템플릿으로 보관
const lessorTemplate = lessorContainer.querySelector('.lessor-row').cloneNode(true);


// 소유자 입력란의 name 인덱스 재정렬
function updateLessorIndexes() {
    const rows = lessorContainer.querySelectorAll('.lessor-row');

    rows.forEach((row, index) => {
        row.querySelector('[name$=".gender"]').name =
            `lessors[${index}].gender`;

        row.querySelector('[name$=".name"]').name =
            `lessors[${index}].name`;

        row.querySelector('[name$=".carrier"]').name =
            `lessors[${index}].carrier`;

        row.querySelector('[name$=".phone"]').name =
            `lessors[${index}].phone`;
    });
}


// 소유자 입력 행 초기화
function resetLessorRows() {
    lessorContainer.innerHTML = '';

    const row = lessorTemplate.cloneNode(true);
    row.dataset.lessorId = '';

    row.querySelectorAll('input').forEach(input => {
        input.value = '';
    });

    row.querySelectorAll('select').forEach(select => {
        select.selectedIndex = 0;
    });

    lessorContainer.appendChild(row);
    updateLessorIndexes();
}


// 소유자 입력 행 추가
function addLessorRow(lessor = null) {
    const row = lessorTemplate.cloneNode(true);

    row.dataset.lessorId = lessor?.id ?? '';

    const gender = row.querySelector('[name$=".gender"]');
    const name = row.querySelector('[name$=".name"]');
    const carrier = row.querySelector('[name$=".carrier"]');
    const phone = row.querySelector('[name$=".phone"]');

    gender.value = lessor?.gender ?? '';
    name.value = lessor?.lessorName ?? '';
    carrier.value = lessor?.mobile ?? '';
    phone.value = lessor?.lessorPhone ?? '';

    lessorContainer.appendChild(row);

    updateLessorIndexes();
}


// 소유자 추가 버튼
addLessorButton.addEventListener('click', function () {
    addLessorRow();
});


// 소유자 삭제 버튼
lessorContainer.addEventListener('click', function (event) {
    const removeButton = event.target.closest('.remove-lessor');

    if (!removeButton) return;

    const row = removeButton.closest('.lessor-row');

    if (row) {
        row.remove();
        updateLessorIndexes();
    }
});


// 소유자 정보 수집
function collectLessors() {
    const rows = lessorContainer.querySelectorAll('.lessor-row');

    return [...rows]
        .map(row => ({
            id: row.dataset.lessorId
                ? Number(row.dataset.lessorId)
                : null,

            lessorName: row.querySelector('[name$=".name"]').value.trim(),

            lessorPhone: row.querySelector('[name$=".phone"]').value.trim(),

            gender: row.querySelector('[name$=".gender"]').value || null,

            mobile: row.querySelector('[name$=".carrier"]').value || null
        }))
        .filter(lessor =>
            lessor.lessorName ||
            lessor.lessorPhone ||
            lessor.gender ||
            lessor.mobile
        );
}

// 임차인 선택 해제
function clearTenant() {
    document.getElementById('tenantId').value = '';
    document.getElementById('roomTenantName').value = '';
    document.getElementById('roomTenantPhone').value = '';
}

// 사이드 패널 호실정보 불러오기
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

        // 기존 소유자 입력란 초기화
        lessorContainer.innerHTML = '';

        // 서버에서 가져온 소유자 목록 출력
        if (room.lessors && room.lessors.length > 0) {
            room.lessors.forEach(lessor => {
                addLessorRow(lessor);
            });
        } else {
            resetLessorRows();
        }

        // 임차인 정보
        document.getElementById('tenantId').value = room.tenantId ?? '';
        document.getElementById('roomTenantName').value = room.tenantName ?? '';
        document.getElementById('roomTenantPhone').value = room.tenantPhone ?? '';

        // 호실 정보
        document.getElementById('roomStatus').value = room.status;
        document.getElementById('roomAdvertised').checked = room.advertised;
        document.getElementById('roomText').value = room.text ?? '';

        //메모 수정일
        const updatedAtElement = document.getElementById('roomUpdatedAt');

        //계약일 만료일 정보
        document.getElementById('contractDate').value = room.contractDate || '';
        document.getElementById('expirationDate').value = room.expirationDate || '';

        //채권최고액 정보
        document.getElementById('maximumSecuredAmount').value =
            room.maximumSecuredAmount != null
                ? Number(room.maximumSecuredAmount).toLocaleString('ko-KR')
                : '';
        document.getElementById('maxAmountRatio').value = room.maxAmountRatio ?? 'RATIO_120';
        document.getElementById('unsubstantiatedAmount').value =
            room.unsubstantiatedAmount != null
                ? Number(room.unsubstantiatedAmount).toLocaleString('ko-KR')
                : '';

        if (updatedAtElement) {
            if (room.memoUpdatedAt) {
                const updatedAt = new Date(room.memoUpdatedAt);

                updatedAtElement.textContent =
                    `마지막 수정: ${updatedAt.toLocaleString('ko-KR')}`;
            } else {
                updatedAtElement.textContent = '수정일 정보 없음';
            }
        }

    } catch (error) {
        alert(error.message);
    }
});


// 사이드패널 호실정보 업데이트
async function updateRoom(isAutoSave = false) {

    const roomData = {
        number: document.getElementById('roomNumber').value,

        // 소유자 목록
        lessors: collectLessors(),

        // 임차인 정보
        tenantId: document.getElementById('tenantId').value || null,

        // 호실 정보
        status: document.getElementById('roomStatus').value,
        advertised: document.getElementById('roomAdvertised').checked,
        text: document.getElementById('roomText').value,
        contractDate: document.getElementById('contractDate').value || null,
        expirationDate: document.getElementById('expirationDate').value || null,

        //채권최고액 정보
        maximumSecuredAmount:document.getElementById('maximumSecuredAmount').value.replaceAll(',', '') || null,
        maxAmountRatio:document.getElementById('maxAmountRatio').value || null,
        unsubstantiatedAmount:document.getElementById('unsubstantiatedAmount').value.replaceAll(',', '') || null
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

            // 첫 번째 소유자 정보를 호실 블록에 반영
            const firstLessor = updatedRoom.lessors?.[0];

            originalRoom.dataset.lessorName =
                firstLessor?.lessorName ?? '';

            originalRoom.dataset.lessorPhone =
                firstLessor?.lessorPhone ?? '';

            originalRoom.dataset.tenant = updatedRoom.tenantName ?? '';
            originalRoom.dataset.tenantId = updatedRoom.tenantId ?? '';
            originalRoom.dataset.text = updatedRoom.text ?? '';
            originalRoom.dataset.advertised = updatedRoom.advertised;
            originalRoom.dataset.contractDate = updatedRoom.contractDate ?? '';
            originalRoom.dataset.expirationDate = updatedRoom.expirationDate ?? '';
            originalRoom.dataset.maximumSecuredAmount =updatedRoom.maximumSecuredAmount ?? '';
            originalRoom.dataset.maxAmountRatio =updatedRoom.maxAmountRatio ?? '';
            originalRoom.dataset.unsubstantiatedAmount = updatedRoom.unsubstantiatedAmount ?? '';

            // 광고 표시 갱신
            let indicator = originalRoom.querySelector(
                '.advertisement-indicator'
            );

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

            if (statusClass[updatedRoom.status]) {
                originalRoom.classList.add(statusClass[updatedRoom.status]);
            }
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


// 서버에 호실 정보 저장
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


// 광고 체크박스 변경 시 자동 저장
document.getElementById('roomAdvertised').addEventListener('change', function () {
    updateRoom(true);
});

//채권 최고액 입력시 콤마적용
document.querySelectorAll('.amount-input').forEach(input => {

    input.addEventListener('input', function () {

        const value = this.value.replace(/[^0-9]/g, '');

        this.value = value
            ? Number(value).toLocaleString('ko-KR')
            : '';

    });

});