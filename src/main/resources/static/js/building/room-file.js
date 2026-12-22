// room-file.js

const roomFileModal = document.getElementById('roomFileModal');
const roomFileInput = document.getElementById('roomFileInput');
const roomFileUploadButton = document.getElementById('roomFileUploadButton');
const roomFileDeleteButton = document.getElementById('roomFileDeleteButton');
const roomFileList = document.getElementById('roomFileList');

// 현재 선택된 호실 ID
let currentRoomId = null;


// 1. 모달이 열릴 때 호실 ID 가져오기
roomFileModal.addEventListener('show.bs.modal', async function () {

    const roomIdElement = document.getElementById('roomId');

    currentRoomId = roomIdElement?.value || null;

    if (!currentRoomId) {
        roomFileList.textContent = '호실 정보를 불러올 수 없습니다.';
        return;
    }

    // 파일 선택 초기화
    roomFileInput.value = '';

    // 삭제 버튼 초기화
    roomFileDeleteButton.disabled = true;

    // 해당 호실의 파일 목록 조회
    await loadRoomFiles();
});


// 2. 파일 목록 조회
async function loadRoomFiles() {

    try {

        const response = await fetch(`/roomfile/${currentRoomId}/files`);

        if (!response.ok) {
            throw new Error('파일 목록 조회에 실패했습니다.');
        }

        const files = await response.json();

        renderRoomFiles(files);

    } catch (error) {

        console.error('파일 목록 조회 오류:', error);

        roomFileList.textContent = '파일 목록을 불러오지 못했습니다.';
    }
}


// 3. 파일 목록 화면 출력
function renderRoomFiles(files) {

    roomFileList.replaceChildren();

    roomFileDeleteButton.disabled = true;

    if (!files || files.length === 0) {

        roomFileList.innerHTML = `
            <div class="text-center text-muted py-4">
                등록된 파일이 없습니다.
            </div>
        `;

        return;
    }

    files.forEach(file => {

        const fileItem = document.createElement('div');

        fileItem.className =
            'd-flex justify-content-between align-items-center border rounded p-3 mb-2';

        // 왼쪽 영역
        const leftArea = document.createElement('div');

        leftArea.className = 'd-flex align-items-center gap-3';

        // 체크박스
        const checkbox = document.createElement('input');

        checkbox.type = 'checkbox';
        checkbox.className = 'form-check-input room-file-checkbox';
        checkbox.value = file.id;

        checkbox.addEventListener('change', updateDeleteButtonState);

        // 파일 정보
        const info = document.createElement('div');

        const fileName = document.createElement('div');

        fileName.className = 'fw-bold';
        fileName.textContent =
            file.fileName || file.originalFileName || '이름 없는 파일';

        const fileSize = document.createElement('small');

        fileSize.className = 'text-muted';
        fileSize.textContent = formatFileSize(file.fileSize);

       const uploadDate = document.createElement('small');

       uploadDate.className = 'text-muted';
       uploadDate.textContent =
           file.createdAt
               ? new Date(file.createdAt).toLocaleString('ko-KR')
               : '';

       // 파일 크기와 업로드 날짜를 가로로 배치
       const fileMeta = document.createElement('div');

       fileMeta.className = 'd-flex align-items-center gap-3';
       fileMeta.append(fileSize, uploadDate);

       // 파일 이름은 첫 번째 줄, 크기와 날짜는 두 번째 줄
       info.append(fileName, fileMeta);

        leftArea.append(checkbox, info);


        // 다운로드 버튼
        const downloadButton = document.createElement('button');

        downloadButton.type = 'button';
        downloadButton.className = 'btn btn-outline-primary btn-sm';
        downloadButton.textContent = '다운로드';

        downloadButton.addEventListener('click', function () {
            window.location.href = `/roomfile/${file.id}/download`;
        });

        fileItem.append(leftArea, downloadButton);

        roomFileList.appendChild(fileItem);
    });
}


// 4. 선택된 파일에 따라 삭제 버튼 활성화
function updateDeleteButtonState() {

    const checkedFiles = roomFileList.querySelectorAll(
        '.room-file-checkbox:checked'
    );

    roomFileDeleteButton.disabled = checkedFiles.length === 0;
}


// 5. 파일 크기 변환
function formatFileSize(size) {

    if (size == null) return '크기 정보 없음';

    if (size < 1024) {
        return `${size} B`;
    }

    if (size < 1024 * 1024) {
        return `${(size / 1024).toFixed(1)} KB`;
    }

    return `${(size / (1024 * 1024)).toFixed(1)} MB`;
}


// 6. 파일 업로드
roomFileUploadButton.addEventListener('click', async function () {

    const files = roomFileInput.files;

    if (!currentRoomId) {
        alert('호실을 먼저 선택해주세요.');
        return;
    }

    if (files.length === 0) {
        alert('업로드할 파일을 선택해주세요.');
        return;
    }

    const formData = new FormData();

    for (const file of files) {
        formData.append('files', file);
    }

    try {

        roomFileUploadButton.disabled = true;

        const response = await fetch(`/roomfile/${currentRoomId}/files`, {
            method: 'POST',
            headers: getCsrfHeaders(),
            body: formData
        });

        if (!response.ok) {
            throw new Error('파일 업로드에 실패했습니다.');
        }

        alert('파일 업로드가 완료되었습니다.');

        roomFileInput.value = '';

        await loadRoomFiles();

    } catch (error) {

        console.error('파일 업로드 오류:', error);

        alert(error.message);

    } finally {

        roomFileUploadButton.disabled = false;
    }
});


// 7. 선택한 파일 일괄 삭제
roomFileDeleteButton.addEventListener('click', async function () {

    if (!currentRoomId) {
        alert('호실을 먼저 선택해주세요.');
        return;
    }

    // 체크된 파일 ID 수집
    const checkedFiles = roomFileList.querySelectorAll(
        '.room-file-checkbox:checked'
    );

    const fileIds = Array.from(checkedFiles).map(checkbox => {
        return Number(checkbox.value);
    });

    if (fileIds.length === 0) {
        alert('삭제할 파일을 선택해주세요.');
        return;
    }

    // 삭제 확인
    if (!confirm(`선택한 ${fileIds.length}개의 파일을 삭제하시겠습니까?`)) {
        return;
    }

    try {

        roomFileDeleteButton.disabled = true;

        const response = await fetch(`/roomfile/${currentRoomId}/files`, {
            method: 'DELETE',
            headers: {
                ...getCsrfHeaders(),
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                fileIds: fileIds
            })
        });

        if (!response.ok) {
            throw new Error('파일 삭제에 실패했습니다.');
        }

        alert('선택한 파일이 삭제되었습니다.');

        // 삭제된 파일을 제외한 목록 다시 조회
        await loadRoomFiles();

    } catch (error) {

        console.error('파일 삭제 오류:', error);

        alert(error.message);

    } finally {

        roomFileDeleteButton.disabled = false;
    }
});