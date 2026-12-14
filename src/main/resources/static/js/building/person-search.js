let selectedPersonType = '';

const personSearchModal = new bootstrap.Modal(
    document.getElementById('personSearchModal')
);

// 고객 목록 및 페이징 관리
let allPersonList = [];
let currentPersonPage = 1;
const PERSON_PAGE_SIZE = 5;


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


// 사이드패널 고객선택 지우기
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


// 고객 목록 출력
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
        item.className =
            'person-item d-flex justify-content-between align-items-center border rounded p-2';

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


// 페이지 번호 출력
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