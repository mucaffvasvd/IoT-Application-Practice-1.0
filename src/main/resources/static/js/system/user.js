/* 用户管理页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, editing: null };

    function loadRoles() {
        AquaMES.get('/api/system/user/roleOptions', {}, function (roles) {
            var html = '';
            $.each(roles || [], function (i, r) {
                html += '<label class="form-check-label d-flex align-items-center gap-1">' +
                    '<input type="checkbox" class="form-check-input user-role-cb" value="' + r.roleId + '">' +
                    '<span>' + AquaMES.escapeHtml(r.roleName) + '</span>' +
                    '<span class="text-muted">(' + AquaMES.escapeHtml(r.roleKey) + ')</span></label>';
            });
            $('#user-role-box').html(html || '<span class="text-muted">暂无可用角色</span>');
        });
    }

    function loadOrgs() {
        AquaMES.get('/api/system/user/orgOptions', {}, function (orgs) {
            var $sel = $('#user-orgId');
            $sel.html('<option value="">请选择所属组织</option>');
            $.each(orgs || [], function (i, o) {
                var depth = 0;
                if (o.ancestors) {
                    depth = Math.max(0, String(o.ancestors).split(',').length - 1);
                }
                var prefix = new Array(depth + 1).join('　　');
                var typeName = ['', '企业', '工厂', '车间', '产线', '工站', '工位'][o.orgType] || '';
                var label = prefix + (depth > 0 ? '└ ' : '') + o.orgName + (typeName ? '（' + typeName + '）' : '');
                $sel.append('<option value="' + o.orgId + '">' + AquaMES.escapeHtml(label) + '</option>');
            });
        });
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            userName: $('#q-userName').val().trim(),
            nickName: $('#q-nickName').val().trim(),
            phone: $('#q-phone').val().trim(),
            status: $('#q-status').val()
        };
    }

    function loadUsers(pageNum) {
        if (pageNum) {
            state.pageNum = pageNum;
        }
        AquaMES.get('/api/system/user/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="9" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无用户数据</td></tr>';
            } else {
                $.each(page.list, function (i, u) {
                    state.rows[u.userId] = u;
                    var statusBadge = u.status === 0
                        ? '<span class="badge text-bg-success">正常</span>'
                        : '<span class="badge text-bg-danger">停用</span>';
                    var ops = '';
                    var pendingRole = !u.roleNames;
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-' + (pendingRole ? 'success' : 'primary') + ' btn-sm me-1" data-act="edit" data-id="' + u.userId + '">' +
                            (pendingRole ? '分配角色' : '修改') + '</button>';
                    }
                    if (window.AQ_PERMS.resetPwd) {
                        ops += '<button class="btn btn-outline-warning btn-sm me-1" data-act="reset" data-id="' + u.userId + '">重置密码</button>';
                    }
                    var isSelf = Number(window.AQ_CURRENT_USER_ID) === Number(u.userId);
                    if (window.AQ_PERMS.edit && u.userId !== 1 && !isSelf) {
                        if (u.status === 0) {
                            ops += '<button class="btn btn-outline-secondary btn-sm me-1" data-act="toggle" data-id="' + u.userId + '">停用</button>';
                        } else {
                            ops += '<button class="btn btn-outline-success btn-sm me-1" data-act="toggle" data-id="' + u.userId + '">启用</button>';
                        }
                    }
                    if (window.AQ_PERMS.del && u.userId !== 1 && !isSelf) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + u.userId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="fw-semibold">' + AquaMES.escapeHtml(u.userName) + '</span>' +
                        (u.userId === 1 ? ' <span class="badge text-bg-primary">内置</span>' : '') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(u.nickName) + '</td>' +
                        '<td>' + (u.empNo ? '<span class="aq-code">' + AquaMES.escapeHtml(u.empNo) + '</span>' : '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(u.orgName || '-') + '</td>' +
                        '<td>' + (u.roleNames ? AquaMES.escapeHtml(u.roleNames) : '<span class="badge text-bg-warning">待分配角色</span>') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(u.phone || '-') + '</td>' +
                        '<td>' + statusBadge + '</td>' +
                        '<td class="text-muted">' + AquaMES.formatDateTime(u.loginTime) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#user-tbody').html(html);
            $('#user-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + Math.max(1, Math.ceil((page.total || 0) / page.pageSize)) + ' 页');
            AquaMES.renderPagination($('#user-pager'), page, loadUsers);
        });
    }

    function fillRoles(roleIds) {
        roleIds = roleIds || [];
        $('.user-role-cb').each(function () {
            var id = Number($(this).val());
            $(this).prop('checked', $.inArray(id, roleIds.map(Number)) >= 0);
        });
    }

    function openAdd() {
        state.editing = null;
        $('#user-form')[0].reset();
        $('#user-userId').val('');
        $('#user-modal-title').text('新增用户');
        $('#user-password-row').show();
        $('#user-password').attr('placeholder', '8-32 位，含字母和数字').val('');
        $('#user-userName').prop('disabled', false).removeAttr('disabled');
        $('#user-status').prop('disabled', false).val('0');
        fillRoles([]);
        $('.user-role-cb').prop('disabled', false);
        $('#user-role-hint').text('至少选择一个角色；新用户初始密码请使用 8-32 位且同时包含字母和数字的强密码。');
        AquaMES.showModal('user-modal');
    }

    function openEdit(userId) {
        AquaMES.get('/api/system/user/' + userId, {}, function (u) {
            state.editing = u;
            var pendingRole = !u.roleIds || u.roleIds.length === 0;
            $('#user-modal-title').text((pendingRole ? '分配角色 - ' : '修改用户 - ') + u.userName);
            $('#user-userId').val(u.userId);
            $('#user-userName').val(u.userName).prop('disabled', true);
            $('#user-nickName').val(u.nickName || '');
            $('#user-empNo').val(u.empNo || '');
            $('#user-orgId').val(u.orgId ? String(u.orgId) : '');
            $('#user-phone').val(u.phone || '');
            $('#user-email').val(u.email || '');
            $('#user-remark').val(u.remark || '');
            $('#user-password-row').hide();
            $('#user-password').val('');
            $('#user-status').val(String(u.status === null || u.status === undefined ? 0 : u.status));
            fillRoles(u.roleIds || []);
            if (u.userId === 1) {
                $('#user-status').prop('disabled', true);
                $('.user-role-cb').prop('disabled', true);
                $('#user-role-hint').text('内置管理员账号默认拥有全部权限，不能停用或调整角色，仅可修改基本资料。');
            } else {
                $('#user-status').prop('disabled', false);
                $('.user-role-cb').prop('disabled', false);
                $('#user-role-hint').text(pendingRole
                    ? '该账号尚未分配角色权限（如自助注册账号），请勾选至少一个角色并保存；保存后用户即可登录，且只看到该角色被授权的菜单与读写操作。'
                    : '至少选择一个角色；角色决定该用户可访问的菜单和读写权限。');
            }
            AquaMES.showModal('user-modal');
        });
    }

    function saveUser() {
        var isEdit = !!state.editing;
        var userName = $('#user-userName').val().trim();
        var nickName = $('#user-nickName').val().trim();
        var password = $('#user-password').val();
        if (!userName) {
            AquaMES.toast('请输入登录账号', 'warning');
            return;
        }
        if (!nickName) {
            AquaMES.toast('请输入用户姓名', 'warning');
            return;
        }
        if (!isEdit && !password) {
            AquaMES.toast('请输入初始密码', 'warning');
            return;
        }
        if (!isEdit && (password.length < 8 || password.length > 32 || !/[A-Za-z]/.test(password) || !/\d/.test(password))) {
            AquaMES.toast('初始密码须为 8-32 位且同时包含字母和数字', 'warning');
            return;
        }
        var roleIds = $('.user-role-cb:checked').map(function () { return Number($(this).val()); }).get();
        if (roleIds.length === 0) {
            AquaMES.toast('请至少选择一个角色，否则用户无法登录', 'warning');
            return;
        }
        var orgVal = $('#user-orgId').val();
        var dto = {
            userId: isEdit ? state.editing.userId : null,
            userName: userName,
            nickName: nickName,
            empNo: $('#user-empNo').val().trim(),
            orgId: orgVal ? Number(orgVal) : null,
            phone: $('#user-phone').val().trim(),
            email: $('#user-email').val().trim(),
            password: isEdit ? null : password,
            status: parseInt($('#user-status').val(), 10),
            remark: $('#user-remark').val().trim(),
            roleIds: roleIds
        };
        var wasPending = isEdit && (!state.editing.roleIds || state.editing.roleIds.length === 0);
        var url = isEdit ? '/api/system/user/edit' : '/api/system/user/add';
        AquaMES.postJson(url, dto, function () {
            AquaMES.hideModal('user-modal');
            AquaMES.toast(wasPending ? '角色权限分配成功，用户现在可以登录' : (isEdit ? '用户修改成功' : '用户新增成功'), 'success');
            loadUsers();
        });
    }

    function resetPassword(userId) {
        var user = state.rows[userId] || {};
        var pwd = window.prompt('请输入新密码（8-32 位，须同时包含字母和数字，不能使用 123456 等常见弱口令）：\n账号：' + (user.userName || userId), '');
        if (pwd === null) {
            return;
        }
        pwd = pwd.trim();
        if (!pwd) {
            AquaMES.toast('新密码不能为空', 'warning');
            return;
        }
        if (pwd.length < 8 || pwd.length > 32 || !/[A-Za-z]/.test(pwd) || !/\d/.test(pwd)) {
            AquaMES.toast('新密码须为 8-32 位且同时包含字母和数字', 'warning');
            return;
        }
        AquaMES.postForm('/api/system/user/resetPwd', { userId: userId, password: pwd }, function () {
            AquaMES.toast('密码已重置', 'success');
            loadUsers();
        });
    }

    function toggleStatus(userId) {
        var user = state.rows[userId];
        if (!user) {
            return;
        }
        var next = user.status === 0 ? 1 : 0;
        var tip = next === 1 ? '确定停用账号“' + user.userName + '”吗？停用后该账号无法登录。' : '确定启用账号“' + user.userName + '”吗？';
        AquaMES.confirmAction(tip, function () {
            AquaMES.postForm('/api/system/user/changeStatus', { userId: userId, status: next }, function () {
                AquaMES.toast(next === 1 ? '账号已停用' : '账号已启用', 'success');
                loadUsers();
            });
        });
    }

    function deleteUser(userId) {
        var user = state.rows[userId];
        if (!user) {
            return;
        }
        AquaMES.confirmAction('确定删除账号“' + user.userName + '”吗？删除后不可恢复。', function () {
            AquaMES.postForm('/api/system/user/delete', { userId: userId }, function () {
                AquaMES.toast('用户已删除', 'success');
                loadUsers();
            });
        });
    }

    $(function () {
        loadRoles();
        loadOrgs();
        loadUsers(1);

        $('#btn-search').on('click', function () { loadUsers(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadUsers(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                loadUsers(1);
            }
        });
        $('#btn-add-user').on('click', openAdd);
        $('#btn-save-user').on('click', saveUser);

        $('#user-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') {
                openEdit(id);
            } else if (act === 'reset') {
                resetPassword(id);
            } else if (act === 'toggle') {
                toggleStatus(id);
            } else if (act === 'del') {
                deleteUser(id);
            }
        });
    });
})(jQuery);
