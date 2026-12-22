// 토스트 메시지 표시
window.showToast = function (message) {

    const container = document.getElementById('toastContainer');

    if (!container) {
        console.error('토스트 컨테이너를 찾을 수 없습니다.');
        return;
    }

    // 토스트 요소 생성
    const toastElement = document.createElement('div');
    toastElement.className = 'toast border-start border-4 border-primary mb-2';
    toastElement.setAttribute('role', 'alert');
    toastElement.setAttribute('aria-live', 'polite');
    toastElement.setAttribute('aria-atomic', 'true');

    // 헤더
    const header = document.createElement('div');
    header.className = 'toast-header';

    const title = document.createElement('strong');
    title.className = 'me-auto';
    title.textContent = '알림';

    // 닫기 버튼
    const closeButton = document.createElement('button');
    closeButton.type = 'button';
    closeButton.className = 'btn-close';
    closeButton.setAttribute('data-bs-dismiss', 'toast');
    closeButton.setAttribute('aria-label', '닫기');

    header.append(title, closeButton);

    // 메시지
    const body = document.createElement('div');
    body.className = 'toast-body';
    body.textContent = message;
    body.style.whiteSpace = 'pre-line';

    toastElement.append(header, body);
    container.appendChild(toastElement);

    // Bootstrap Toast 표시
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


// 페이지 로딩 후 서버 알림 조회
document.addEventListener('DOMContentLoaded', function () {

    fetch('/noti/today')
        .then(response => {
            if (!response.ok) {
                throw new Error('알림 조회에 실패했습니다.');
            }

            return response.json();
        })
        .then(notifications => {

            notifications.forEach(notification => {
                if (notification.message) {
                    window.showToast(notification.message);
                }
            });

        })
        .catch(error => {
            console.error('알림 조회 실패:', error);
        });

});