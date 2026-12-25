/* ============================================================
 * 宿舍小管家 · 公共脚本
 * 职责：
 *   1) 维护登录态（sessionStorage 存登录返回的身份信息）
 *   2) 统一封装对后端的 fetch 调用与错误提示
 *   3) 提供提示、跳转、输入校验、日期格式化等公共方法
 *   4) 提供首页与各业务页共用的统计小结
 * 数据一律来自后端接口，页面不再保存本地假数据。
 * ============================================================ */

var LOGIN_KEY = 'dorm_login_v1';

/* ===== 接口地址 =====
 * 页面由 Spring Boot 自己提供（8080）时用相对路径；
 * 如果是用 IDEA 内置预览（63342 / 6342）或直接打开 html 文件，统一请求本机 8080 的后端，
 * 这样静态预览里也能正常登录和取数，后端需处于启动状态。
 */
var API_BASE = (location.port === '8080') ? '' : 'http://localhost:8080';


/* ===== 报修分派规则（与后端 RepairServiceImpl 保持一致，用于提交前预览） ===== */
var REPAIR_RULES = {
  '水电': { assignee: '后勤水电班（宿管登记）', hours: 2 },
  '电器': { assignee: '后勤电工班', hours: 4 },
  '门窗': { assignee: '后勤维修班（宿管登记）', hours: 24 },
  '家具': { assignee: '后勤维修班', hours: 48 },
  '网络': { assignee: '校园网服务中心', hours: 12 },
  '其他': { assignee: '宿管值班室', hours: 24 }
};

/* ===== 登录态 ===== */
function getLogin() {
  try {
    return JSON.parse(sessionStorage.getItem(LOGIN_KEY) || 'null');
  } catch (e) {
    return null;
  }
}
function setLogin(profile) {
  sessionStorage.setItem(LOGIN_KEY, JSON.stringify(profile));
}
function logout() {
  sessionStorage.removeItem(LOGIN_KEY);
  location.href = 'login.html';
}
// 页面入口先校验登录态，未登录直接回登录页
function requireLogin() {
  var p = getLogin();
  if (!p) {
    location.replace('login.html');
    return null;
  }
  return p;
}
function me() {
  return getLogin() || { dormId: 1, memberName: '未登录', role: '成员', dormName: '' };
}
function myDormId() {
  var p = getLogin();
  return p && p.dormId != null ? p.dormId : 1;
}
// 舍长拥有成员、排班、删除等管理权限
function isLeader() {
  var p = getLogin();
  return !!p && p.role === '舍长';
}

/* ===== 接口调用 =====
 * 统一约定：后端返回 {code,msg,data}；code=200 成功，400 为业务提示，403 为未登录。
 */
function request(method, path, body) {
  var headers = { 'Content-Type': 'application/json' };
  var p = getLogin();
  if (p && p.dormId != null) {
    headers['dormId'] = String(p.dormId);
  }
  var options = { method: method, headers: headers };
  if (body !== undefined && body !== null) {
    options.body = JSON.stringify(body);
  }
  return fetch(API_BASE + path, options).then(function (res) {
    return res.text().then(function (text) {
      var json = null;
      try {
        json = text ? JSON.parse(text) : null;
      } catch (e) {
        throw new Error('服务返回内容异常（HTTP ' + res.status + '）');
      }
      if (!json) {
        throw new Error('服务无响应内容（HTTP ' + res.status + '）');
      }
      if (json.code === 403) {
        sessionStorage.removeItem(LOGIN_KEY);
        location.href = 'login.html';
        throw new Error(json.msg || '登录已失效');
      }
      if (json.code !== 200) {
        throw new Error(json.msg || '操作失败');
      }
      return json.data;
    });
  }, function () {
    throw new Error('网络异常，请确认后端服务已启动');
  });
}
function apiGet(path) {
  return request('GET', path);
}
function apiPost(path, body) {
  return request('POST', path, body === undefined ? {} : body);
}
function apiDelete(path) {
  return request('DELETE', path);
}

/* ===== 提示与页面切换 ===== */
var toastTimer;
function toast(msg) {
  var t = document.getElementById('toast');
  if (!t) return;
  t.textContent = msg;
  t.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(function () {
    t.classList.remove('show');
  }, 2000);
}
function goPage(page) {
  var map = { member: 'member.html', goods: 'goods.html', bill: 'bill.html', duty: 'duty.html', repair: 'repair.html', home: 'home.html' };
  location.href = map[page];
}
function setActive(activeKey) {
  var items = document.querySelectorAll('.menu-item');
  for (var i = 0; i < items.length; i++) {
    items[i].classList.remove('active');
    if (items[i].getAttribute('data-page') === activeKey) {
      items[i].classList.add('active');
    }
  }
}
function closeMask() {
  var mask = document.getElementById('mask');
  if (mask) mask.classList.remove('show');
}
function openMask() {
  var mask = document.getElementById('mask');
  if (mask) mask.classList.add('show');
}
// 安全取输入框值
function val(id) {
  var el = document.getElementById(id);
  return el ? el.value.trim() : '';
}

/* ===== 侧栏与页面外壳 =====
 * 每页加载时调用：高亮菜单、把登录人写进侧栏，非舍长隐藏管理按钮。
 */
function renderShell(pageKey) {
  setActive(pageKey);
  var foot = document.querySelector('.aside-foot');
  if (foot) {
    var p = me();
    foot.innerHTML = '<span class="who">当前登录：' + escapeHtml(p.memberName) + ' · ' + escapeHtml(p.role) + '</span>'
      + '<span class="link-btn" onclick="logout()">退出</span>';
  }
  if (!isLeader()) {
    var manages = document.querySelectorAll('.leader-only');
    for (var i = 0; i < manages.length; i++) {
      manages[i].style.display = 'none';
    }
  }
}

/* ===== 加载遮罩 ===== */
function showLoading() {
  var m = document.getElementById('loading-mask');
  if (m) m.classList.remove('hide');
}
function hideLoading() {
  var m = document.getElementById('loading-mask');
  if (m) m.classList.add('hide');
}
// 统一的接口失败处理：关闭遮罩并提示后端返回的原因
function failTip(e) {
  hideLoading();
  toast(e && e.message ? e.message : '操作失败');
}

/* ===== 表单校验辅助 ===== */
// 金额：非负数字，最多两位小数
function isMoney(str) {
  return /^\d+(\.\d{1,2})?$/.test(str) && Number(str) >= 0;
}
// 正整数：数量、分摊人数
function isPositiveInt(str) {
  return /^\d+$/.test(str) && Number(str) > 0;
}
// 手机号：11 位，1 开头
function isPhone(str) {
  return /^1\d{10}$/.test(str);
}
function confirmDel(msg) {
  return window.confirm(msg || '确定删除这条记录吗？');
}

/* ===== 日期时间 ===== */
function pad(n) {
  return n < 10 ? '0' + n : '' + n;
}
function formatDate(d) {
  return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
}
function formatDateTime(d) {
  return formatDate(d) + ' ' + pad(d.getHours()) + ':' + pad(d.getMinutes());
}
var WEEK = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];
function todayStr() {
  return formatDate(new Date());
}
function nowStr() {
  return formatDateTime(new Date());
}
function todayText() {
  var d = new Date();
  return d.getFullYear() + ' 年 ' + (d.getMonth() + 1) + ' 月 ' + d.getDate() + ' 日 ' + WEEK[d.getDay()];
}
// 2026-12-25 → 2026-12-25 星期五，用于表格里补充星期
function dateWithWeek(dateStr) {
  if (!dateStr) return '-';
  var parts = String(dateStr).substring(0, 10).split('-');
  if (parts.length !== 3) return dateStr;
  var d = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
  return dateStr.substring(0, 10) + ' ' + WEEK[d.getDay()];
}
// 2026-12-25 18:00:00 → 12-25 18:00，表格里节省宽度
function shortTime(str) {
  if (!str) return '-';
  var s = String(str);
  return s.length >= 16 ? s.substring(5, 16) : s;
}
// 判断时间是否已过：用于报修响应超时提醒
function isOverdue(expectTime) {
  if (!expectTime) return false;
  var t = Date.parse(String(expectTime).replace(/-/g, '/'));
  if (isNaN(t)) return false;
  return t < Date.now();
}

/* ===== 展示辅助 ===== */
function escapeHtml(s) {
  return String(s === null || s === undefined ? '' : s).replace(/[&<>"']/g, function (c) {
    return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
  });
}
function money(n) {
  return '¥' + Number(n || 0).toFixed(2);
}
function sumMoney(list) {
  return (list || []).reduce(function (s, b) {
    return s + Number(b.money || 0);
  }, 0);
}
// 本月账单项（按账单日期前 7 位判断）
function billsOfThisMonth(list) {
  var prefix = todayStr().substring(0, 7);
  return (list || []).filter(function (b) {
    return String(b.billDate || '').substring(0, 7) === prefix;
  });
}
function emptyRow(colspan, text) {
  return '<tr><td colspan="' + colspan + '" class="empty">' + escapeHtml(text) + '</td></tr>';
}
function emptyBlock(text) {
  return '<div class="empty" style="padding:14px;">' + escapeHtml(text) + '</div>';
}

/* ===== 业务小结 ===== */
// 账单小结：给出本月合计、人均与结算口径
function billSummaryText(monthTotal, each, count) {
  if (!count) {
    return '本月还没有记账。公共开销记一笔，写上垫付人，月底按净额结算就行。';
  }
  return '本月共记 ' + count + ' 笔，合计 ' + monthTotal.toFixed(2) + ' 元，人均应摊 ' + each.toFixed(2)
    + ' 元。凑单买的公共用品记清垫付人，结算时按每人净额转账即可。';
}
// 值日小结：今天谁值日、还有几次待完成、谁欠着班
function dutySummaryText(list, stats) {
  var today = null;
  for (var i = 0; i < list.length; i++) {
    if (list[i].dutyDate === todayStr()) {
      today = list[i];
      break;
    }
  }
  var pending = list.filter(function (d) {
    return d.status === 0;
  }).length;
  var parts = [];
  if (today) {
    var who = today.userName;
    if (today.originUser && today.originUser !== today.userName) {
      who += '（替 ' + today.originUser + ' 值日）';
    }
    parts.push('今天由 ' + who + ' 值日');
  } else {
    parts.push('今天还没有排班');
  }
  parts.push('待完成 ' + pending + ' 次');
  var owedList = (stats || []).filter(function (s) {
    return s.owed > 0;
  }).map(function (s) {
    return s.name + ' 欠 ' + s.owed + ' 次';
  });
  if (owedList.length) {
    parts.push('换班记账：' + owedList.join('、') + '，下次生成排班时优先补上');
  } else {
    parts.push('目前没有欠班记录');
  }
  return parts.join('；') + '。';
}
// 报修小结：逐条列出待处理报修与其受理方
function repairSummaryText(list) {
  var wait = (list || []).filter(function (r) {
    return r.status === 0 || r.status === 1;
  });
  if (!wait.length) {
    return '当前没有待处理的报修单。';
  }
  var overdue = wait.filter(function (r) {
    return isOverdue(r.expectTime);
  });
  var items = wait.map(function (r, i) {
    return (i + 1) + '、' + r.title + '（' + (r.type || '其他') + '→' + (r.assignee || '宿管值班室') + '）';
  }).join(' ');
  var text = '在办 ' + wait.length + ' 条：' + items + '。';
  if (overdue.length) {
    text += '其中 ' + overdue.length + ' 条已超过承诺时限，建议直接到受理点催一下。';
  }
  return text;
}
