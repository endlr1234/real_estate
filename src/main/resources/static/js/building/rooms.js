//사이드 패널 호실정보 불러오기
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
            document.getElementById('roomText').value = room.text;

            const updatedAtElement = document.getElementById("roomUpdatedAt");

            if (room.memoUpdatedAt) {
            const updatedAt = new Date(room.memoUpdatedAt);
            updatedAtElement.textContent = `마지막 수정: ${updatedAt.toLocaleString('ko-KR')}`;
            } else {
            updatedAtElement.textContent = "수정일 정보 없음";
            }

        } catch (error) {
            alert(error.message);
        }
    });

    //사이드패널 호실정보 업데이트
    async function updateRoom() {

    const roomData = {
        number: document.getElementById('roomNumber').value,

        // 소유자 정보
        lessorName: document.getElementById('roomLessorName').value,
        lessorPhone: document.getElementById('roomLessorPhone').value,

        // 임차인 정보
        tenantId: document.getElementById('tenantId').value || null,

        status: document.getElementById('roomStatus').value,
        text: document.getElementById('roomText').value
    };

    const roomId = document.getElementById('roomId').value;

    try {
        console.log('roomId:', roomId);
                console.log('요청 URL:', `/room/${roomId}/edit`);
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

        const updatedRoom = await response.json();

        alert('저장되었습니다.');

        const originalRoom = roomGrid.querySelector(
            `.room-block[data-room-id="${roomId}"]`
        );

        if (originalRoom) {
            originalRoom.dataset.status = updatedRoom.status;
            originalRoom.dataset.number = updatedRoom.number;
            originalRoom.dataset.lessor = updatedRoom.lessorName;
            originalRoom.dataset.lessorPhone = updatedRoom.lessorPhone;
            originalRoom.dataset.tenant = updatedRoom.tenantName;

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

        bootstrap.Offcanvas.getInstance(
            document.getElementById('roomDetailPanel')
        ).hide();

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

    // Bootstrap Tooltip 초기화
document.querySelectorAll('.room-block').forEach(element => {

    // Enum 값을 한글로 변환
    const statusNames = {
        NONE: '없음',
        SALE: '매매',
        JEONSE: '전세',
        MONTHLY_RENT: '월세'
    };

    new bootstrap.Tooltip(element, {
        title: function () {
            return `
                <div class="room-tooltip-card">
                    <div class="tooltip-title">
                        ${element.dataset.number}호
                    </div>

                    <div class="tooltip-info">
                        <span>소유자</span>
                        <strong>${element.dataset.lessor || '-'}</strong>
                    </div>

                    <div class="tooltip-info">
                        <span>임차인</span>
                        <strong>${element.dataset.tenant || '-'}</strong>
                    </div>

                    <div class="tooltip-info">
                        <span>상태</span>
                        <strong>${statusNames[element.dataset.status] || '-'}</strong>
                    </div>
                </div>
            `;
        },
        html: true,
        placement: 'top',
        customClass: 'room-custom-tooltip'
    });

});

let selectedPersonType = '';

const personSearchModal = new bootstrap.Modal(
    document.getElementById('personSearchModal')
);

// 고객 검색 Modal 열기 및 고객 목록 조회
async function openPersonSearch(type) {

    selectedPersonType = type;

    try {
        const response = await fetch('/person/personsJson');

        if (!response.ok) {
            throw new Error('고객 목록 조회 실패');
        }

        allPersonList = await response.json();

        // 검색창 초기화
        document.getElementById('personSearchInput').value = '';

        // 첫 페이지부터 시작
        currentPersonPage = 1;

        // 고객 목록 출력
        renderPersonList();

        // 모달 열기
        personSearchModal.show();

    } catch (error) {
        console.error(error);
        alert('고객 목록을 불러오지 못했습니다.');
    }
}


// 고객 선택
function selectPerson(id, name, phone) {

    if (selectedPersonType === 'lessor') {

        document.getElementById('lessorId').value = id;
        document.getElementById('roomLessorName').value = name;
        document.getElementById('roomLessorPhone').value = phone ?? '';
    }

    if (selectedPersonType === 'tenant') {

        document.getElementById('tenantId').value = id;
        document.getElementById('roomTenantName').value = name;
        document.getElementById('roomTenantPhone').value = phone ?? '';
    }

    // Modal 닫기
    personSearchModal.hide();
}


// 고객 이름 검색
document.addEventListener('input', function (event) {

    if (event.target.id !== 'personSearchInput') {
        return;
    }

    currentPersonPage = 1;

    renderPersonList();
});

//사이드패널(offcanvas) 고객선택 지우기
function clearPerson(type) {

    if (type === 'lessor') {
        document.getElementById('lessorId').value = '';
        document.getElementById('roomLessorName').value = '';
        document.getElementById('roomLessorPhone').value = '';
    }

    if (type === 'tenant') {
        document.getElementById('tenantId').value = '';
        document.getElementById('roomTenantName').value = '';
        document.getElementById('roomTenantPhone').value = '';
    }
}

// 고객 등록 모달 제출
document.getElementById('personCreateForm').addEventListener('submit', async function (event) {
    event.preventDefault();

    const formData = new FormData(this);

    try {
        const response = await fetch('/person/create-modal', {
            method: 'POST',
            headers: {
                ...getCsrfHeaders()
            },
            body: formData
        });

        if (!response.ok) {
            const errorData = await response.text();

                console.log('HTTP 상태:', response.status);
                console.log('서버 응답:', errorData);

                alert('고객 등록에 실패했습니다.');
                return;
        }

        alert('고객이 등록되었습니다.');

        // 고객 등록 폼 초기화
        this.reset();

        // 등록 모달 닫기
        bootstrap.Modal.getInstance(
            document.getElementById('personCreateModal')
        ).hide();

        // 고객 목록 다시 조회
        await openPersonSearch(selectedPersonType);

    } catch (error) {
        alert('서버와 통신하는 중 오류가 발생했습니다.');
        console.error(error);
    }
});

//등록 모달 취소후 돌아가기
function closePersonCreateModal() {

    const createModalElement = document.getElementById('personCreateModal');
    const searchModalElement = document.getElementById('personSearchModal');

    const createModal = bootstrap.Modal.getOrCreateInstance(createModalElement);
    const searchModal = bootstrap.Modal.getOrCreateInstance(searchModalElement);

    // 등록 폼 초기화
    document.getElementById('personCreateForm').reset();

    // 등록 모달이 완전히 닫힌 후 검색 모달 열기
    createModalElement.addEventListener('hidden.bs.modal', function () {
        searchModal.show();
    }, { once: true });

    createModal.hide();
}

// 고객 목록 및 페이징 관리
let allPersonList = [];
let currentPersonPage = 1;
const PERSON_PAGE_SIZE = 5;

function renderPersonList() {

    const personDtoList = document.getElementById('personDtoList');
    const pagination = document.getElementById('personPagination');

    // 검색어 가져오기
    const keyword = document.getElementById('personSearchInput')
        .value.trim().toLowerCase();

    // 검색 결과 필터링
    const filteredList = allPersonList.filter(person =>
        (person.name ?? '').toLowerCase().includes(keyword)
    );

    // 전체 페이지 계산
    const totalPages = Math.ceil(filteredList.length / PERSON_PAGE_SIZE);

    // 검색 결과가 변경되어도 현재 페이지가 유효하도록 조정
    if (totalPages === 0) {
        currentPersonPage = 1;
    } else if (currentPersonPage > totalPages) {
        currentPersonPage = totalPages;
    }

    // 현재 페이지에 표시할 고객 범위
    const startIndex = (currentPersonPage - 1) * PERSON_PAGE_SIZE;
    const endIndex = startIndex + PERSON_PAGE_SIZE;

    const pageList = filteredList.slice(startIndex, endIndex);

    // 기존 목록 초기화
    personDtoList.innerHTML = '';

    // 고객 목록 출력
    pageList.forEach(person => {

        const item = document.createElement('div');
        item.className = 'person-item d-flex justify-content-between align-items-center border rounded p-2';

        const info = document.createElement('div');

        const name = document.createElement('div');
        name.className = 'fw-semibold';
        name.textContent = person.name ?? '';

        const phone = document.createElement('small');
        phone.className = 'text-muted';
        phone.textContent = person.phone ?? '';

        info.appendChild(name);
        info.appendChild(phone);

        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'btn btn-sm btn-outline-primary';
        button.textContent = '선택';

        button.addEventListener('click', function () {
            selectPerson(person.id, person.name, person.phone);
        });

        item.appendChild(info);
        item.appendChild(button);

        personDtoList.appendChild(item);
    });

    // 검색 결과가 없을 때
    if (filteredList.length === 0) {
        personDtoList.innerHTML =
            '<div class="text-center text-muted py-5">검색 결과가 없습니다.</div>';
    }

    // 페이지 번호 출력
    renderPersonPagination(totalPages);
}

function renderPersonPagination(totalPages) {

    const pagination = document.getElementById('personPagination');

    pagination.innerHTML = '';

    if (totalPages <= 1) {
        return;
    }

    for (let i = 1; i <= totalPages; i++) {

        const button = document.createElement('button');

        button.type = 'button';
        button.className = `btn btn-sm mx-1 ${
            i === currentPersonPage
                ? 'btn-primary'
                : 'btn-outline-primary'
        }`;

        button.textContent = i;

        button.addEventListener('click', function () {
            currentPersonPage = i;
            renderPersonList();
        });

        pagination.appendChild(button);
    }
}

//토큰 전달
function getCsrfHeaders() {

    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;

    return {
        [header]: token
    };
}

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
            const status = room.dataset.status;
            const lessor = room.dataset.lessor || '없음';
            const tenant = room.dataset.tenant || '없음';

            // 기존 호실 블록 복사
            const roomBlock = room.cloneNode(true);

            // 한 줄 영역
            const row = document.createElement('div');
            row.className = 'room-line-row';

            // 오른쪽 정보 영역
            const info = document.createElement('div');
            info.className = 'room-line-info';

            info.innerHTML = `
                <div class="room-line-field">
                    <small>상태</small>
                    <input type="text"
                           class="form-control form-control-sm"
                           value="${getRoomStatusText(status)}"
                           readonly>
                </div>

                    <div class="room-line-field">
                        <small>소유자</small>
                        <input type="text"
                               class="form-control form-control-sm"
                               value="${lessor}" readonly>
                    </div>

                    <div class="room-line-field">
                        <small>임차인</small>
                        <input type="text"
                               class="form-control form-control-sm"
                               value="${tenant}" readonly>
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