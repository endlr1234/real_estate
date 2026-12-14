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