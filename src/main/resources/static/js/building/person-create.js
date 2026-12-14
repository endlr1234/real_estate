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


// 등록 모달 취소 후 돌아가기
function closePersonCreateModal() {

    const createModalElement =
        document.getElementById('personCreateModal');

    const searchModalElement =
        document.getElementById('personSearchModal');

    const createModal =
        bootstrap.Modal.getOrCreateInstance(createModalElement);

    const searchModal =
        bootstrap.Modal.getOrCreateInstance(searchModalElement);

    // 등록 폼 초기화
    document.getElementById('personCreateForm').reset();

    // 등록 모달이 완전히 닫힌 후 검색 모달 열기
    createModalElement.addEventListener('hidden.bs.modal', function () {
        searchModal.show();
    }, { once: true });

    createModal.hide();
}