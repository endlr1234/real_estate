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

            document.getElementById('lessorId').value = room.lessorId ?? '';
            document.getElementById('roomLessorName').value = room.lessorName ?? '';
            document.getElementById('roomLessorPhone').value = room.lessorPhone ?? '';

            document.getElementById('tenantId').value = room.tenantId ?? '';
            document.getElementById('roomTenantName').value = room.tenantName ?? '';
            document.getElementById('roomTenantPhone').value = room.tenantPhone ?? '';

            document.getElementById('roomStatus').value = room.status;
            document.getElementById('roomText').value = room.text;

        } catch (error) {
            alert(error.message);
        }
    });

    async function updateRoom() {

    const roomData = {
        number: document.getElementById('roomNumber').value,
        lessorId: document.getElementById('lessorId').value || null,
        tenantId: document.getElementById('tenantId').value || null,
        status: document.getElementById('roomStatus').value,
        text: document.getElementById('roomText').value
    };

    const roomId = document.getElementById('roomId').value;

    try {
        const response = await fetch(`/room/${roomId}/edit`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(roomData)
        });

        if (!response.ok) {
            throw new Error('저장에 실패했습니다.');
        }

        alert('저장되었습니다.');

        bootstrap.Offcanvas.getInstance(
            document.getElementById('roomDetailPanel')
        ).hide();

        location.reload();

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
            throw new Error('고객 목록을 불러오지 못했습니다.');
        }

        const persons = await response.json();

        const personList = document.getElementById('personDtoList');

        personList.innerHTML = '';

        // 고객 목록 출력
        persons.forEach(person => {

            const item = document.createElement('div');

            item.className =
                'd-flex justify-content-between align-items-center border-bottom py-3 person-item';

            item.dataset.name = person.name ?? '';

            const info = document.createElement('div');

            const nameElement = document.createElement('strong');
            nameElement.textContent = person.name ?? '';

            const phoneElement = document.createElement('div');
            phoneElement.className = 'text-secondary small';
            phoneElement.textContent = person.phone ?? '';

            info.appendChild(nameElement);
            info.appendChild(phoneElement);

            const button = document.createElement('button');

            button.type = 'button';
            button.className = 'btn btn-sm btn-outline-primary';
            button.textContent = '선택';

            button.addEventListener('click', () => {
                selectPerson(
                    person.id,
                    person.name,
                    person.phone
                );
            });

            item.appendChild(info);
            item.appendChild(button);

            personList.appendChild(item);
        });

        // 검색어 초기화
        document.getElementById('personSearchInput').value = '';

        // Modal 열기
        personSearchModal.show();

    } catch (error) {
        alert(error.message);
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
document.getElementById('personSearchInput')
    .addEventListener('input', function () {

        const keyword = this.value.toLowerCase();

        document.querySelectorAll('.person-item').forEach(item => {

            const name = item.dataset.name.toLowerCase();

            item.style.display =
                name.includes(keyword) ? 'flex' : 'none';
        });
    });
