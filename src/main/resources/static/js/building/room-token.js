function getCsrfHeaders() {

    const tokenElement = document.querySelector('meta[name="_csrf"]');
    const headerElement = document.querySelector('meta[name="_csrf_header"]');

    if (!tokenElement || !headerElement) {
        console.error('CSRF 메타태그를 찾을 수 없습니다.');
        throw new Error('CSRF 헤더 정보를 찾을 수 없습니다.');
    }

    const token = tokenElement.content;
    const header = headerElement.content;

    return {
        [header]: token
    };
}