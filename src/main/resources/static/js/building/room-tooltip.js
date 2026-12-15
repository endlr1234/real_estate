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
                        <strong>${element.dataset.lessorName || '-'}</strong>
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