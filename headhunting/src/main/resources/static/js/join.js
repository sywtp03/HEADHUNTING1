// members/join.html 에서 사용하는 스크립트 (회원 유형 전환, 아이디 중복 확인, 비밀번호 일치 검사)
// 아이디 중복 확인 주소 : GET /members/check-id?loginId=...
const checkUrl = '/members/check-id';
const form = document.getElementById('joinForm');
const companyArea = document.getElementById('companyArea');
let idChecked = false;

// 회원 유형에 따라 개인용 / 기업용 입력 영역 전환
function toggleType() {
    const company = form.memberType.value === 'COMPANY';
    companyArea.style.display = company ? 'block' : 'none';
    // 숨겨진 영역의 입력값은 서버로 전송하지 않음 (disabled)
    companyArea.querySelectorAll('input').forEach(i => { i.disabled = !company; });
    document.getElementById('companyName').required = company;
    document.getElementById('businessNo').required = company;
    document.getElementById('phone').required = company;
    document.getElementById('nameLabel').textContent = company ? '담당자 이름' : '이름';
    document.getElementById('phoneLabel').textContent = company ? '담당자 연락처' : '전화번호';
    document.getElementById('phoneHint').style.display = company ? 'none' : 'block';
}
form.querySelectorAll('input[name=memberType]').forEach(r => r.addEventListener('change', toggleType));
toggleType();

// 아이디를 다시 입력하면 중복 확인을 다시 해야 함
document.getElementById('loginId').addEventListener('input', () => {
    idChecked = false;
    document.getElementById('checkMsg').textContent = '';
});

document.getElementById('checkBtn').addEventListener('click', async () => {
    const id = document.getElementById('loginId').value.trim();
    const msg = document.getElementById('checkMsg');
    if (!id) { msg.className = 'hint ng'; msg.textContent = '아이디를 입력하세요.'; return; }
    const res = await fetch(checkUrl + '?loginId=' + encodeURIComponent(id));
    const available = (await res.text()) === 'true';   // 서버가 true/false 를 돌려줌
    idChecked = available;
    msg.className = available ? 'hint ok' : 'hint ng';
    msg.textContent = available ? '사용 가능한 아이디입니다.' : '이미 사용 중인 아이디입니다.';
});

// 비밀번호 확인 일치 검사
function pwCheck() {
    const msg = document.getElementById('pwMsg');
    const pw2 = document.getElementById('passwordConfirm').value;
    const same = document.getElementById('password').value === pw2;
    msg.className = same ? 'hint ok' : 'hint ng';
    msg.textContent = pw2 ? (same ? '비밀번호가 일치합니다.' : '비밀번호가 일치하지 않습니다.') : '';
    return same;
}
document.getElementById('password').addEventListener('input', pwCheck);
document.getElementById('passwordConfirm').addEventListener('input', pwCheck);

form.addEventListener('submit', e => {
    if (!idChecked) { e.preventDefault(); alert('아이디 중복 확인을 해주세요.'); return; }
    if (!pwCheck()) { e.preventDefault(); alert('비밀번호가 일치하지 않습니다.'); }
});
