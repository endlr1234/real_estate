// 토스트 종류별 설정
const toastStyles = {
    success: {
        title: '완료',
        icon: '✓',
        border: 'border-success'
    },
    danger: {
        title: '오류',
        icon: '✕',
        border: 'border-danger'
    },
    warning: {
        title: '주의',
        icon: '!',
        border: 'border-warning'
    },
    info: {
        title: '알림',
        icon: 'i',
        border: 'border-primary'
    }
};

// 토스트 메시지 표시 함수
window.showToast = function (message, type = 'success') {

    const container = document.getElementById('toastContainer');

    if (!container) {
        console.error('토스트 컨테이너를 찾을 수 없습니다.');
        return;
    }

    const style = toastStyles[type] || toastStyles.info;

    // 토스트 요소 생성
    const toastElement = document.createElement('div');

    toastElement.className =
        `toast border-start border-4 ${style.border} mb-2`;

    toastElement.setAttribute('role', 'alert');
    toastElement.setAttribute('aria-live', 'assertive');
    toastElement.setAttribute('aria-atomic', 'true');

    // 헤더
    const header = document.createElement('div');
    header.className = 'toast-header';

    const title = document.createElement('strong');
    title.className = 'me-auto';
    title.textContent = `${style.icon} ${style.title}`;

    // 닫기 버튼
    const closeButton = document.createElement('button');
    closeButton.type = 'button';
    closeButton.className = 'btn-close';
    closeButton.setAttribute('data-bs-dismiss', 'toast');
    closeButton.setAttribute('aria-label', 'Close');

    header.append(title, closeButton);

    // 메시지 내용
    const body = document.createElement('div');
    body.className = 'toast-body';
    body.textContent = message;

    toastElement.append(header, body);

    // 컨테이너에 추가
    container.appendChild(toastElement);

    // Bootstrap Toast 생성 및 표시
    const toast = new bootstrap.Toast(toastElement, {
        animation: true,
        autohide: true,
        delay: 5000
    });

    toastElement.addEventListener('hidden.bs.toast', function () {
        toastElement.remove();
    });

    toast.show();
};