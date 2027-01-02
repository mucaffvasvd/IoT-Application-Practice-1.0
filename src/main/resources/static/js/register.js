/* 账号注册页面脚本：仅做前端基础校验，最终以服务端校验为准 */
(function () {
    'use strict';

    function showError(message) {
        var box = document.getElementById('register-error');
        var text = document.getElementById('register-error-text');
        if (box && text) {
            text.textContent = message;
            box.classList.remove('d-none');
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        var form = document.getElementById('register-form');
        if (!form) {
            return;
        }
        form.addEventListener('submit', function (e) {
            var userName = (document.getElementById('userName').value || '').trim();
            var nickName = (document.getElementById('nickName').value || '').trim();
            var password = document.getElementById('password').value || '';
            var confirmPassword = document.getElementById('confirmPassword').value || '';
            if (!/^[a-zA-Z0-9_]{3,32}$/.test(userName)) {
                e.preventDefault();
                showError('登录账号须为 3-32 位字母、数字或下划线');
                return;
            }
            if (!nickName) {
                e.preventDefault();
                showError('请输入用户姓名');
                return;
            }
            if (password.length < 8 || password.length > 32) {
                e.preventDefault();
                showError('密码长度为 8-32 位');
                return;
            }
            if (!/[A-Za-z]/.test(password) || !/\d/.test(password)) {
                e.preventDefault();
                showError('密码必须同时包含字母和数字');
                return;
            }
            if (password !== confirmPassword) {
                e.preventDefault();
                showError('两次输入的密码不一致');
                return;
            }
        });
    });
})();
