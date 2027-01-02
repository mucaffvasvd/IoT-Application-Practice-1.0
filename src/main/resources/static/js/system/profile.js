/* 个人信息管理页面脚本 */
(function ($) {
    'use strict';

    function loadProfile() {
        AquaMES.get('/api/profile/info', {}, function (vo) {
            if (!vo) { return; }
            $('#profile-userName').val(vo.userName || '');
            $('#profile-empNo').val(vo.empNo || '-');
            $('#profile-orgName').val(vo.orgName || '-');
            $('#profile-roleNames').val(vo.roleNames || '-');
            $('#profile-nickName').val(vo.nickName || '');
            $('#profile-phone').val(vo.phone || '');
            $('#profile-email').val(vo.email || '');
            var info = [];
            if (vo.pwdUpdateTime) { info.push('密码最近修改：' + AquaMES.formatDateTime(vo.pwdUpdateTime)); }
            if (vo.loginTime) { info.push('最近登录：' + AquaMES.formatDateTime(vo.loginTime)); }
            if (vo.loginIp) { info.push('登录 IP：' + vo.loginIp); }
            $('#profile-login-info').text(info.join('　|　'));
        });
    }

    function saveProfile() {
        var nickName = $('#profile-nickName').val().trim();
        var phone = $('#profile-phone').val().trim();
        var email = $('#profile-email').val().trim();
        if (!nickName) { AquaMES.toast('请输入姓名', 'warning'); return; }
        if (phone && !/^1[3-9]\d{9}$/.test(phone)) { AquaMES.toast('手机号格式不正确', 'warning'); return; }
        if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) { AquaMES.toast('邮箱格式不正确', 'warning'); return; }
        AquaMES.postJson('/api/profile/update', { nickName: nickName, phone: phone, email: email }, function () {
            AquaMES.toast('个人信息保存成功，刷新页面后顶栏显示新姓名', 'success');
            loadProfile();
        });
    }

    function changePassword() {
        var oldPassword = $('#pwd-oldPassword').val();
        var newPassword = $('#pwd-newPassword').val();
        var confirmPassword = $('#pwd-confirmPassword').val();
        if (!oldPassword) { AquaMES.toast('请输入原密码', 'warning'); return; }
        if (!newPassword || newPassword.length < 8 || newPassword.length > 32) {
            AquaMES.toast('新密码长度为 8-32 位', 'warning'); return;
        }
        if (!/[A-Za-z]/.test(newPassword) || !/\d/.test(newPassword)) {
            AquaMES.toast('新密码必须同时包含字母和数字', 'warning'); return;
        }
        if (newPassword.toLowerCase() === '123456' || newPassword.toLowerCase() === '12345678') {
            AquaMES.toast('新密码过于简单，请勿使用常见弱口令', 'warning'); return;
        }
        if (newPassword !== confirmPassword) { AquaMES.toast('两次输入的新密码不一致', 'warning'); return; }
        if (newPassword === oldPassword) { AquaMES.toast('新密码不能与原密码相同', 'warning'); return; }
        AquaMES.postJson('/api/profile/changePassword', {
            oldPassword: oldPassword,
            newPassword: newPassword,
            confirmPassword: confirmPassword
        }, function () {
            AquaMES.toast('密码修改成功', 'success');
            $('#password-form')[0].reset();
            loadProfile();
        });
    }

    $(function () {
        loadProfile();
        $('#btn-save-profile').on('click', saveProfile);
        $('#btn-change-password').on('click', changePassword);
    });
})(jQuery);
