// 호실 라인별 펼쳐보기
const roomGrid = document.getElementById('roomGrid');
const roomLineView = document.getElementById('roomLineView');

const lineButtons = document.querySelectorAll('.room-line-btn');
const showAllRoomsButton = document.getElementById('showAllRooms');

let currentLineNumber = null;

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

// 소유자 입력 행 생성
function addLineLessor(container, lessor = {}) {
    const row = document.createElement('div');
    row.className = 'line-lessor-row';

    row.dataset.lessorId = lessor.id ?? '';
    row.dataset.mobile = lessor.mobile ?? '';

    // 성별 선택
    const genderSelect = document.createElement('select');
    genderSelect.className = 'form-select form-select-sm lessor-gender';

    genderSelect.innerHTML = `
        <option value="">성별</option>
        <option value="MALE">남성</option>
        <option value="FEMALE">여성</option>
    `;

    genderSelect.value = lessor.gender ?? '';

    // 이름 입력
    const nameInput = document.createElement('input');
    nameInput.type = 'text';
    nameInput.className = 'form-control form-control-sm lessor-name';
    nameInput.placeholder = '이름';
    nameInput.value = lessor.lessorName ?? '';

   // 통신사 선택
   const mobileSelect = document.createElement('select');
   mobileSelect.className = 'form-select form-select-sm lessor-mobile';

   mobileSelect.innerHTML = `
       <option value="">통신사</option>
       <option value="SKT">SKT</option>
       <option value="KT">KT</option>
       <option value="LGU">LG U+</option>
       <option value="OTHER">기타</option>
   `;

   mobileSelect.value = lessor.mobile ?? '';

    // 전화번호 입력
    const phoneInput = document.createElement('input');
    phoneInput.type = 'text';
    phoneInput.className = 'form-control form-control-sm lessor-phone';
    phoneInput.placeholder = '전화번호';
    phoneInput.value = lessor.lessorPhone ?? '';

    // 삭제 버튼
    const removeButton = document.createElement('button');
    removeButton.type = 'button';
    removeButton.className = 'btn btn-sm btn-outline-danger lessor-remove';
    removeButton.textContent = '×';
    removeButton.title = '소유자 삭제';

    row.append(
        genderSelect,
        nameInput,
        mobileSelect,
        phoneInput,
        removeButton
    );

    container.appendChild(row);
}

// 라인 버튼 클릭
lineButtons.forEach(button => {
    button.addEventListener('click', async function () {
        const lineNumber = this.dataset.line;
        currentLineNumber = lineNumber;

        // 기존 호실 블록 가져오기
        const rooms = Array.from(
            roomGrid.querySelectorAll('.room-block')
        );

        // 선택한 라인에 해당하는 호실 필터링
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

        roomLineView.innerHTML = '';

        try {
            // 각 호실의 상세정보 가져오기
            const roomDetails = await Promise.all(
                filteredRooms.map(async room => {
                    const response = await fetch(
                        `/room/${room.dataset.roomId}/detail`
                    );

                    if (!response.ok) {
                        throw new Error('호실 정보를 불러오지 못했습니다.');
                    }

                    return await response.json();
                })
            );

            // 호실별 화면 생성
            filteredRooms.forEach((room, index) => {
                const roomData = roomDetails[index];

                const status = roomData.status || 'NONE';
                const advertised = roomData.advertised === true;
                const text = roomData.text ?? '';
                const lessors = roomData.lessors ?? [];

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
                            <option value="NONE">없음</option>
                            <option value="SALE">매매</option>
                            <option value="JEONSE">전세</option>
                            <option value="MONTHLY_RENT">월세</option>
                        </select>
                    </div>

                    <div class="room-line-field field-advertisement">
                        <small>광고</small>
                        <input type="checkbox" class="form-check-input">
                    </div>

                    <div class="room-line-field field-owner">
                        <button type="button"
                                class="btn btn-sm btn-outline-secondary add-line-lessor">
                            소유자
                        </button>
                        <div class="line-lessor-list"></div>
                    </div>

                    <div class="room-line-field field-memo">
                        <button type="button"
                                class="btn btn-sm btn-outline-secondary memo-toggle">
                            메모
                        </button>

                        <textarea class="form-control form-control-sm line-memo"
                                  rows="1"
                                  placeholder="메모 입력"></textarea>
                    </div>

                    <div class="room-line-field field-save">
                        <button type="button" class="btn btn-outline-primary">
                            저장
                        </button>
                    </div>
                `;

                // 상태 선택값 설정
                info.querySelector('.field-status select').value = status;

                // 광고 체크박스 설정
                info.querySelector('.field-advertisement input').checked =
                    advertised;

                // 메모 설정
                const memoInput = info.querySelector('.line-memo');
                memoInput.value = text;

                // 메모 툴팁 생성
                const memoTooltip = document.createElement('div');
                memoTooltip.className = 'line-memo-tooltip';

                info.querySelector('.field-memo').appendChild(memoTooltip);

                // 메모에 마우스를 올리면 전체 내용 표시
                memoInput.addEventListener('mouseenter', function () {
                    if (!this.value.trim()) return;

                    memoTooltip.textContent = this.value;
                    memoTooltip.classList.add('show');
                });

                // 마우스를 빼면 툴팁 숨김
                memoInput.addEventListener('mouseleave', function () {
                    memoTooltip.classList.remove('show');
                });

                // 메모 입력 내용 변경 시 툴팁 내용 갱신
                memoInput.addEventListener('input', function () {
                    memoTooltip.textContent = this.value;
                });

                // 소유자 목록 생성
                const lessorContainer = info.querySelector(
                    '.line-lessor-list'
                );

                lessors.forEach(lessor => {
                    addLineLessor(lessorContainer, lessor);
                });

                row.appendChild(roomBlock);
                row.appendChild(info);

                roomLineView.appendChild(row);
            });

            roomGrid.classList.add('d-none');
            roomLineView.classList.remove('d-none');

        } catch (error) {
            alert(error.message);
        }
    });
});

// 소유자 추가 및 삭제
roomLineView.addEventListener('click', function (event) {

    // 소유자 추가
    const addButton = event.target.closest('.add-line-lessor');

    if (addButton) {
        const container = addButton
            .closest('.field-owner')
            .querySelector('.line-lessor-list');

        addLineLessor(container);
        return;
    }

    // 소유자 삭제
    const removeButton = event.target.closest('.lessor-remove');

    if (removeButton) {
        removeButton.closest('.line-lessor-row').remove();
    }

    // 메모 확장 및 축소
    const memoButton = event.target.closest('.memo-toggle');

    if (memoButton) {
        const memoField = memoButton.closest('.field-memo');
        const memoInput = memoField.querySelector('.line-memo');

        const isExpanded = memoField.classList.toggle('expanded');

        memoInput.rows = isExpanded ? 5 : 1;

        return;
    }
});

// 전체 호실 버튼
showAllRoomsButton.addEventListener('click', function () {
    currentLineNumber = null;

    roomLineView.innerHTML = '';
    roomLineView.classList.add('d-none');
    roomGrid.classList.remove('d-none');
});

// 라인 화면 호실 저장
roomLineView.addEventListener('click', async function (event) {
    const saveButton = event.target.closest('.field-save button');

    if (!saveButton) return;

    const isAdvertisementAutoSave =
        saveButton.dataset.autoSave === 'true';

    saveButton.dataset.autoSave = 'false';

    const row = saveButton.closest('.room-line-row');
    const roomBlock = row.querySelector('.room-block');
    const roomId = roomBlock.dataset.roomId;

    // 소유자 목록 수집
    const lessors = Array.from(
        row.querySelectorAll('.line-lessor-row')
    ).map(lessorRow => {
        return {
            id: lessorRow.dataset.lessorId
                ? Number(lessorRow.dataset.lessorId)
                : null,

            lessorName: lessorRow.querySelector('.lessor-name').value.trim(),

            lessorPhone: lessorRow.querySelector('.lessor-phone').value.trim(),

            gender: lessorRow.querySelector('.lessor-gender').value || null,

            mobile: lessorRow.querySelector('.lessor-mobile').value || null
        };
    }).filter(lessor =>
        lessor.lessorName ||
        lessor.lessorPhone ||
        lessor.gender ||
        lessor.mobile
    );

    // 호실 데이터 구성
    const roomData = {
        number: roomBlock.dataset.number,
        lessors: lessors,
        tenantId: roomBlock.dataset.tenantId || null,

        status: row.querySelector(
            '.field-status select'
        ).value,

        advertised: row.querySelector(
            '.field-advertisement input'
        ).checked,

        text: row.querySelector(
            '.field-memo textarea'
        ).value
    };

    try {
        saveButton.disabled = true;

        // 서버에 저장
        const updatedRoom = await saveRoom(roomId, roomData);

        // 원본 호실 블록과 현재 라인 화면의 호실 블록 갱신
        const originalRoom = roomGrid.querySelector(
            `.room-block[data-room-id="${roomId}"]`
        );

        const blocksToUpdate = [...new Set(
            [originalRoom, roomBlock].filter(Boolean)
        )];

        blocksToUpdate.forEach(block => {
            block.dataset.status = updatedRoom.status;
            block.dataset.advertised = updatedRoom.advertised;
            block.dataset.number = updatedRoom.number;

            const firstLessor = updatedRoom.lessors?.[0];

            block.dataset.lessorName =
                firstLessor?.lessorName ?? '';

            block.dataset.lessorPhone =
                firstLessor?.lessorPhone ?? '';

            block.dataset.text = updatedRoom.text ?? '';

            // 광고 표시 갱신
            let indicator = block.querySelector(
                '.advertisement-indicator'
            );

            if (updatedRoom.advertised) {
                if (!indicator) {
                    indicator = document.createElement('span');
                    indicator.className = 'advertisement-indicator';
                    block.appendChild(indicator);
                }
            } else {
                indicator?.remove();
            }

            // 호실 블록 상태 색상 갱신
            block.classList.remove(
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
                block.classList.add(statusClass[updatedRoom.status]);
            }
        });

        // 저장 완료 메시지
        if (!isAdvertisementAutoSave) {
            alert('저장되었습니다.');
        }

    } catch (error) {
        alert(error.message);

    } finally {
        saveButton.disabled = false;
    }
});

// 광고 체크박스 변경 시 자동 저장
roomLineView.addEventListener('change', function (event) {
    if (!event.target.matches(
        '.field-advertisement input[type="checkbox"]'
    )) {
        return;
    }

    const row = event.target.closest('.room-line-row');

    const saveButton = row.querySelector(
        '.field-save button'
    );

    saveButton.dataset.autoSave = 'true';
    saveButton.click();
});