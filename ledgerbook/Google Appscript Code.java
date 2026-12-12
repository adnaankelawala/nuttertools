/**
 * LedgerBook — Auto Email (Consolidated), Auto Calendar Sync & Due Manager API (Google Apps Script)
 * -----------------------------------------------------------------------------------
 * 1. Set SECRET_KEY below to your own private PIN/password.
 * 2. After pasting, save (Ctrl+S) and redeploy:
 *    Deploy -> Manage deployments -> Edit (pencil) -> Version: New version -> Deploy.
 * 3. Set your Time-driven Trigger for `dailyDueReminderCheck` to ANY time
 *    (any Day timer hour, or even an Hour timer — same-day guard prevents duplicates).
 */

const SECRET_KEY = '000000'; // <-- Change this to your secret PIN (must match HTML settings)
const ITEM_PREFIX = 'LB_ITEM_';
const CALENDAR_NAME = 'LedgerBook';
const CALENDAR_ID_PROP = 'LB_CALENDAR_ID';

function doGet(e) {
  return jsonOut({ ok: true, status: 'LedgerBook Reminder & Due Manager Script is live.' });
}

function doPost(e) {
  try {
    const raw = (e && e.postData && e.postData.contents) ? e.postData.contents : '{}';
    const data = JSON.parse(raw);

    if (!data || data.secret !== SECRET_KEY) {
      return jsonOut({ ok: false, error: 'Unauthorized: Invalid Secret Key' });
    }

    const action = data.action || '';
    if (action === 'test') return handleTest(data);
    if (action === 'syncEmail') return handleSyncEmail(data);
    if (action === 'syncCalendar') return handleSyncCalendar(data);
    if (action === 'listRecords') return handleListRecords();
    if (action === 'saveDueRecord') return handleSaveDueRecord(data);
    if (action === 'deleteDueRecords') return handleDeleteDueRecords(data);

    return jsonOut({ ok: false, error: 'Unknown action: ' + action });
  } catch (err) {
    return jsonOut({ ok: false, error: err && err.message ? err.message : String(err) });
  }
}

/* ================= CALENDAR LOOKUP / CREATION / EVENT HELPERS ================= */
function getOrCreateLedgerBookCalendar() {
  const props = PropertiesService.getUserProperties();
  const savedId = props.getProperty(CALENDAR_ID_PROP);
  if (savedId) {
    try {
      const byId = CalendarApp.getCalendarById(savedId);
      if (byId) return byId;
    } catch (e) {}
  }

  const owned = CalendarApp.getOwnedCalendarsByName(CALENDAR_NAME);
  if (owned && owned.length > 0) {
    props.setProperty(CALENDAR_ID_PROP, owned[0].getId());
    return owned[0];
  }

  const newCal = CalendarApp.createCalendar(CALENDAR_NAME, {
    timeZone: getTz(),
    selected: true
  });
  newCal.setDescription('Due date reminders synced from LedgerBook');
  props.setProperty(CALENDAR_ID_PROP, newCal.getId());
  return newCal;
}

function findEventOnDefaultCalendar(eventId, ledgerCal) {
  if (!eventId) return null;
  try {
    const defCal = CalendarApp.getDefaultCalendar();
    if (defCal && (!ledgerCal || defCal.getId() !== ledgerCal.getId())) {
      return defCal.getEventById(eventId);
    }
  } catch (e) {}
  return null;
}

function deleteCalendarEventById(eventId, ledgerCal) {
  if (!eventId) return false;
  let removed = false;
  const cal = ledgerCal || getOrCreateLedgerBookCalendar();
  try {
    const ev = cal.getEventById(eventId);
    if (ev) {
      ev.deleteEvent();
      removed = true;
    }
  } catch (e) {}
  const defEv = findEventOnDefaultCalendar(eventId, cal);
  if (defEv) {
    try {
      defEv.deleteEvent();
      removed = true;
    } catch (e) {}
  }
  return removed;
}

function upsertLedgerCalendarEvent(cal, existingEventId, opts) {
  const calTime = /^\d{2}:\d{2}$/.test(String(opts.calendarTime || '')) ? String(opts.calendarTime) : '09:00';
  const startTime = parseLocalDateTime(opts.dueDate, calTime);
  if (!startTime || isNaN(startTime.getTime())) {
    throw new Error('Invalid due date or time');
  }
  const endTime = new Date(startTime.getTime() + 30 * 60000); // 30-min timed event

  const name = String(opts.name || 'Untitled Ledger');
  const bal = Number(opts.balance) || 0;
  const balText = formatBal(bal);
  const co = String(opts.companyName || '').trim();
  const note = String(opts.note || '').trim();

  const title = '[Due] ' + name + ' — ' + balText;
  const descLines = [
    co ? ('Company: ' + co) : '',
    'Ledger / Person: ' + name,
    'Balance: ' + balText,
    'Due Date: ' + formatPrettyDate(opts.dueDate) + ' at ' + calTime,
    note ? ('Note: ' + note) : '',
    '',
    "Powered by Adnaan's LedgerBook"
  ].filter(Boolean);
  const description = descLines.join('\n');

  let ev = null;
  let isInLedgerCal = false;
  if (existingEventId) {
    try {
      ev = cal.getEventById(existingEventId);
      if (ev) isInLedgerCal = true;
    } catch (e) { ev = null; }
  }

  // Clean up any legacy event left on the primary/default calendar
  if (!ev && existingEventId) {
    const oldDefaultEv = findEventOnDefaultCalendar(existingEventId, cal);
    if (oldDefaultEv) {
      try { oldDefaultEv.deleteEvent(); } catch (e) {}
    }
  }

  if (ev && isInLedgerCal && !ev.isAllDayEvent()) {
    ev.setTitle(title);
    ev.setDescription(description);
    ev.setTime(startTime, endTime);
  } else {
    if (ev) {
      try { ev.deleteEvent(); } catch (e) {}
    }
    ev = cal.createEvent(title, startTime, endTime, { description: description });
  }

  try {
    ev.removeAllReminders();
    try { ev.addPopupReminder(0); } catch (e) { ev.addPopupReminder(5); }
    cleanDaysArray(opts.beforeDays).forEach(function (d) {
      if (d > 0 && d <= 28) ev.addPopupReminder(d * 1440);
    });
  } catch (e) {}

  return { eventId: ev.getId(), calendarTime: calTime };
}

/* ================= TEST CONNECTION ================= */
function handleTest(data) {
  const to = (data.email || '').trim() || Session.getActiveUser().getEmail();
  if (!to) return jsonOut({ ok: false, error: 'No email address provided.' });

  const cal = getOrCreateLedgerBookCalendar();
  const calName = cal ? cal.getName() : CALENDAR_NAME;
  const tz = getTz();

  const plainBody =
    'Success! Your LedgerBook Google Apps Script is connected.\n\n' +
    'Email permission: OK (' + to + ')\n' +
    'Calendar permission: OK (' + calName + ')\n' +
    'Timezone: ' + tz + '\n' +
    'Trigger schedule: Works at any time you configure in Apps Script Triggers.';

  const htmlBody = buildTestEmailHtml(to, calName, tz);

  MailApp.sendEmail({
    to: to,
    subject: 'LedgerBook — Connection & Permissions Verified',
    body: plainBody,
    htmlBody: htmlBody
  });

  return jsonOut({
    ok: true,
    message: 'Verified! Test email sent to ' + to + ' and Calendar "' + calName + '" is accessible.'
  });
}

/* ================= LIST ALL RECORDS (FOR DUE MANAGER HTML) ================= */
function handleListRecords() {
  const props = PropertiesService.getUserProperties();
  const all = props.getProperties();
  const tz = getTz();
  const todayStr = Utilities.formatDate(new Date(), tz, 'yyyy-MM-dd');
  const cal = getOrCreateLedgerBookCalendar();

  const records = [];
  Object.keys(all).forEach(function (propKey) {
    if (propKey.indexOf(ITEM_PREFIX) !== 0) return;
    try {
      const parsed = JSON.parse(all[propKey]);
      if (!parsed || typeof parsed !== 'object') return;
      const key = String(parsed.ledgerKey || propKey.slice(ITEM_PREFIX.length)).trim();
      records.push(normalizeRecordOut(parsed, key));
    } catch (e) {}
  });

  records.sort(function (a, b) {
    const da = a.dueDate || '9999-99-99';
    const db = b.dueDate || '9999-99-99';
    if (da !== db) return da.localeCompare(db);
    return String(a.name || '').localeCompare(String(b.name || ''));
  });

  return jsonOut({
    ok: true,
    action: 'listRecords',
    timezone: tz,
    today: todayStr,
    calendarName: cal ? cal.getName() : CALENDAR_NAME,
    calendarId: cal ? cal.getId() : '',
    records: records
  });
}

function normalizeRecordOut(rec, fallbackKey) {
  return {
    ledgerKey: String(rec.ledgerKey || fallbackKey || ''),
    emailEnabled: !!rec.emailEnabled,
    calendarEnabled: !!rec.calendarEnabled,
    calendarEventId: String(rec.calendarEventId || ''),
    email: String(rec.email || ''),
    name: String(rec.name || 'Untitled Ledger'),
    companyName: String(rec.companyName || ''),
    balance: Number(rec.balance) || 0,
    dueDate: String(rec.dueDate || ''),
    calendarTime: /^\d{2}:\d{2}$/.test(String(rec.calendarTime || '')) ? String(rec.calendarTime) : '09:00',
    note: String(rec.note || ''),
    direction: String(rec.direction || 'both'),
    threshold: (rec.threshold === '' || rec.threshold === null || rec.threshold === undefined) ? null : Number(rec.threshold),
    beforeDays: cleanDaysArray(rec.beforeDays),
    onDueDate: rec.onDueDate !== false,
    afterDays: cleanDaysArray(rec.afterDays),
    autoStopAfterDue: !!rec.autoStopAfterDue,
    lastSentDate: String(rec.lastSentDate || ''),
    updatedAt: String(rec.updatedAt || '')
  };
}

/* ================= UNIFIED SAVE / UPDATE DUE RECORD ================= */
function handleSaveDueRecord(data) {
  const key = String(data.ledgerKey || '').trim();
  if (!key) return jsonOut({ ok: false, error: 'Missing ledgerKey' });

  const props = PropertiesService.getUserProperties();
  const propKey = ITEM_PREFIX + key;
  const existing = loadRecord(props, propKey);
  const cal = getOrCreateLedgerBookCalendar();

  const dueDate = String(data.dueDate !== undefined ? data.dueDate : (existing.dueDate || '')).trim();
  const hasDueDate = !!dueDate;
  const emailEnabled = hasDueDate && (data.emailEnabled !== undefined ? !!data.emailEnabled : !!existing.emailEnabled);
  const calendarEnabled = hasDueDate && (data.calendarEnabled !== undefined ? !!data.calendarEnabled : !!existing.calendarEnabled);

  const dueDateChanged = (existing.dueDate || '') !== dueDate;
  const resetLastSent = !!data.resetLastSent;

  const name = (data.name !== undefined) ? String(data.name || 'Untitled Ledger') : String(existing.name || 'Untitled Ledger');
  const companyName = (data.companyName !== undefined) ? String(data.companyName || '') : String(existing.companyName || '');
  const balance = (data.balance !== undefined) ? (Number(data.balance) || 0) : (Number(existing.balance) || 0);
  const note = (data.note !== undefined) ? String(data.note || '') : String(existing.note || '');
  const beforeDays = (data.beforeDays !== undefined) ? cleanDaysArray(data.beforeDays) : cleanDaysArray(existing.beforeDays);
  const calTime = /^\d{2}:\d{2}$/.test(String(data.calendarTime || existing.calendarTime || ''))
    ? String(data.calendarTime || existing.calendarTime)
    : '09:00';

  let calendarEventId = existing.calendarEventId || '';
  if (calendarEnabled) {
    const up = upsertLedgerCalendarEvent(cal, calendarEventId, {
      dueDate: dueDate,
      calendarTime: calTime,
      name: name,
      companyName: companyName,
      balance: balance,
      note: note,
      beforeDays: beforeDays
    });
    calendarEventId = up.eventId;
  } else if (calendarEventId) {
    deleteCalendarEventById(calendarEventId, cal);
    calendarEventId = '';
  }

  const thrInput = (data.threshold !== undefined) ? data.threshold : existing.threshold;
  const thresholdVal = (thrInput === '' || thrInput === null || thrInput === undefined) ? null : Number(thrInput);

  const rec = Object.assign({}, existing, {
    ledgerKey: key,
    emailEnabled: emailEnabled,
    calendarEnabled: calendarEnabled,
    calendarEventId: calendarEventId,
    email: (data.email || '').trim() || existing.email || Session.getActiveUser().getEmail() || '',
    name: name,
    companyName: companyName,
    balance: balance,
    dueDate: dueDate,
    calendarTime: calTime,
    note: note,
    direction: String(data.direction !== undefined ? data.direction : (existing.direction || 'both')),
    threshold: (thresholdVal !== null && isNaN(thresholdVal)) ? null : thresholdVal,
    beforeDays: beforeDays,
    onDueDate: (data.onDueDate !== undefined) ? (data.onDueDate !== false) : (existing.onDueDate !== false),
    afterDays: (data.afterDays !== undefined) ? cleanDaysArray(data.afterDays) : cleanDaysArray(existing.afterDays),
    autoStopAfterDue: (data.autoStopAfterDue !== undefined) ? !!data.autoStopAfterDue : !!existing.autoStopAfterDue,
    lastSentDate: (dueDateChanged || resetLastSent) ? '' : (existing.lastSentDate || ''),
    updatedAt: new Date().toISOString()
  });

  saveOrDeleteRecord(props, propKey, rec);
  const deleted = (!rec.emailEnabled && !rec.calendarEnabled);

  return jsonOut({
    ok: true,
    action: 'saveDueRecord',
    ledgerKey: key,
    deleted: deleted,
    calendarName: cal ? cal.getName() : CALENDAR_NAME,
    record: deleted ? null : normalizeRecordOut(rec, key)
  });
}

/* ================= DELETE SINGLE OR BULK DUE RECORDS ================= */
function handleDeleteDueRecords(data) {
  const scopeRaw = String(data.scope || 'both').toLowerCase();
  const scope = (scopeRaw === 'email' || scopeRaw === 'calendar') ? scopeRaw : 'both';

  let keys = [];
  if (Array.isArray(data.ledgerKeys)) {
    keys = data.ledgerKeys;
  } else if (data.ledgerKey) {
    keys = [data.ledgerKey];
  }
  keys = keys.map(function (k) { return String(k || '').trim(); }).filter(Boolean);
  if (!keys.length) return jsonOut({ ok: false, error: 'Missing ledgerKey(s)' });

  const props = PropertiesService.getUserProperties();
  const cal = (scope === 'calendar' || scope === 'both') ? getOrCreateLedgerBookCalendar() : null;
  const results = [];

  keys.forEach(function (key) {
    const propKey = ITEM_PREFIX + key;
    const raw = props.getProperty(propKey);
    if (!raw) {
      results.push({ ledgerKey: key, found: false, deleted: true, record: null });
      return;
    }

    let rec;
    try { rec = JSON.parse(raw); } catch (e) { rec = {}; }

    let calRemoved = false;
    if ((scope === 'calendar' || scope === 'both') && rec.calendarEventId) {
      calRemoved = deleteCalendarEventById(rec.calendarEventId, cal);
      rec.calendarEventId = '';
    }

    if (scope === 'email') {
      rec.emailEnabled = false;
    } else if (scope === 'calendar') {
      rec.calendarEnabled = false;
    } else {
      rec.emailEnabled = false;
      rec.calendarEnabled = false;
    }

    rec.ledgerKey = key;
    rec.updatedAt = new Date().toISOString();

    saveOrDeleteRecord(props, propKey, rec);
    const fullyDeleted = (!rec.emailEnabled && !rec.calendarEnabled);

    results.push({
      ledgerKey: key,
      found: true,
      deleted: fullyDeleted,
      calendarRemoved: calRemoved,
      record: fullyDeleted ? null : normalizeRecordOut(rec, key)
    });
  });

  return jsonOut({
    ok: true,
    action: 'deleteDueRecords',
    scope: scope,
    count: results.length,
    results: results
  });
}

/* ================= SYNC EMAIL (PER LEDGER — LEDGERBOOK COMPAT) ================= */
function handleSyncEmail(data) {
  const key = String(data.ledgerKey || '').trim();
  if (!key) return jsonOut({ ok: false, error: 'Missing ledgerKey' });

  const props = PropertiesService.getUserProperties();
  const propKey = ITEM_PREFIX + key;
  const existing = loadRecord(props, propKey);

  const enabled = !!data.enabled && !!data.dueDate;
  const dueDateChanged = existing.dueDate !== (data.dueDate || '');

  const rec = Object.assign({}, existing, {
    ledgerKey: key,
    emailEnabled: enabled,
    email: (data.email || '').trim() || existing.email || Session.getActiveUser().getEmail() || '',
    name: String(data.name || 'Untitled Ledger'),
    companyName: String(data.companyName || ''),
    balance: Number(data.balance) || 0,
    dueDate: String(data.dueDate || ''),
    note: String(data.note || ''),
    direction: String(data.direction || 'both'),
    threshold: (data.threshold === '' || data.threshold === null || data.threshold === undefined)
      ? null
      : Number(data.threshold),
    beforeDays: cleanDaysArray(data.beforeDays),
    onDueDate: data.onDueDate !== false,
    afterDays: cleanDaysArray(data.afterDays),
    autoStopAfterDue: !!data.autoStopAfterDue,
    lastSentDate: dueDateChanged ? '' : (existing.lastSentDate || ''),
    updatedAt: new Date().toISOString()
  });

  saveOrDeleteRecord(props, propKey, rec);

  return jsonOut({
    ok: true,
    action: 'syncEmail',
    ledgerKey: key,
    emailEnabled: rec.emailEnabled
  });
}

/* ================= SYNC CALENDAR (PER LEDGER — LEDGERBOOK COMPAT) ================= */
function handleSyncCalendar(data) {
  const key = String(data.ledgerKey || '').trim();
  if (!key) return jsonOut({ ok: false, error: 'Missing ledgerKey' });

  const props = PropertiesService.getUserProperties();
  const propKey = ITEM_PREFIX + key;
  const existing = loadRecord(props, propKey);
  const cal = getOrCreateLedgerBookCalendar();

  const enabled = !!data.enabled && !!data.dueDate;

  if (!enabled) {
    if (existing.calendarEventId) {
      deleteCalendarEventById(existing.calendarEventId, cal);
    }

    const rec = Object.assign({}, existing, {
      ledgerKey: key,
      calendarEnabled: false,
      calendarEventId: '',
      updatedAt: new Date().toISOString()
    });

    saveOrDeleteRecord(props, propKey, rec);

    return jsonOut({
      ok: true,
      action: 'syncCalendar',
      ledgerKey: key,
      calendarEnabled: false,
      removed: true
    });
  }

  const name = String(data.name || 'Untitled Ledger');
  const bal = Number(data.balance) || 0;
  const co = String(data.companyName || '').trim();
  const note = String(data.note || '').trim();

  const up = upsertLedgerCalendarEvent(cal, existing.calendarEventId, {
    dueDate: String(data.dueDate),
    calendarTime: data.calendarTime,
    name: name,
    companyName: co,
    balance: bal,
    note: note,
    beforeDays: data.beforeDays
  });

  const rec = Object.assign({}, existing, {
    ledgerKey: key,
    calendarEnabled: true,
    calendarEventId: up.eventId,
    name: name,
    companyName: co,
    balance: bal,
    dueDate: String(data.dueDate),
    calendarTime: up.calendarTime,
    note: note,
    updatedAt: new Date().toISOString()
  });

  props.setProperty(propKey, JSON.stringify(rec));

  return jsonOut({
    ok: true,
    action: 'syncCalendar',
    ledgerKey: key,
    calendarEnabled: true,
    eventId: rec.calendarEventId,
    calendarName: cal.getName()
  });
}

/* ================= DAILY / ANYTIME TRIGGER FUNCTION (CONSOLIDATED EMAIL) ================= */
function dailyDueReminderCheck() {
  const props = PropertiesService.getUserProperties();
  const all = props.getProperties();
  const tz = getTz();
  const todayStr = Utilities.formatDate(new Date(), tz, 'yyyy-MM-dd');
  const todayMs = toUtcMidnightMs(todayStr);

  // Group all due reminders by recipient email address
  const groupsByEmail = {};

  Object.keys(all).forEach(function (propKey) {
    if (propKey.indexOf(ITEM_PREFIX) !== 0) return;

    let rec;
    try { rec = JSON.parse(all[propKey]); } catch (e) { return; }
    if (!rec || !rec.emailEnabled || !rec.dueDate) return;

    const dueMs = toUtcMidnightMs(rec.dueDate);
    if (isNaN(dueMs)) return;

    const diffDays = Math.round((dueMs - todayMs) / 86400000);

    if (rec.autoStopAfterDue && diffDays < 0) {
      rec.emailEnabled = false;
      saveOrDeleteRecord(props, propKey, rec);
      return;
    }

    if (!shouldTriggerForBalance(rec.balance, rec.direction, rec.threshold)) {
      return;
    }

    let matchLabel = '';
    let statusType = 'upcoming';
    const beforeDays = cleanDaysArray(rec.beforeDays);
    const afterDays = cleanDaysArray(rec.afterDays);

    if (diffDays > 0 && beforeDays.indexOf(diffDays) !== -1) {
      matchLabel = 'Due in ' + diffDays + (diffDays === 1 ? ' day' : ' days');
      statusType = 'upcoming';
    } else if (diffDays === 0 && rec.onDueDate !== false) {
      matchLabel = 'Due Today';
      statusType = 'today';
    } else if (diffDays < 0 && !rec.autoStopAfterDue) {
      const overdue = Math.abs(diffDays);
      if (afterDays.indexOf(overdue) !== -1) {
        matchLabel = 'Overdue by ' + overdue + (overdue === 1 ? ' day' : ' days');
        statusType = 'overdue';
      }
    }

    if (!matchLabel) return;
    if (rec.lastSentDate === todayStr) return;

    const to = (rec.email || '').trim() || Session.getActiveUser().getEmail();
    if (!to) return;

    const emailKey = to.toLowerCase();
    if (!groupsByEmail[emailKey]) {
      groupsByEmail[emailKey] = { to: to, items: [] };
    }

    groupsByEmail[emailKey].items.push({
      propKey: propKey,
      rec: rec,
      diffDays: diffDays,
      matchLabel: matchLabel,
      statusType: statusType
    });
  });

  // Send ONE consolidated email per recipient address
  Object.keys(groupsByEmail).forEach(function (emailKey) {
    const group = groupsByEmail[emailKey];
    const items = group.items;
    if (!items || !items.length) return;

    // Sort: earliest due date first (overdue -> today -> upcoming), then name
    items.sort(function (a, b) {
      const da = String(a.rec.dueDate || '9999-99-99');
      const db = String(b.rec.dueDate || '9999-99-99');
      if (da !== db) return da.localeCompare(db);
      return String(a.rec.name || '').localeCompare(String(b.rec.name || ''));
    });

    const subject = buildConsolidatedSubject(items, todayStr);
    const plainBody = buildConsolidatedPlainBody(items, todayStr);
    const htmlBody = buildConsolidatedReminderEmailHtml(items, todayStr);

    MailApp.sendEmail({
      to: group.to,
      subject: subject,
      body: plainBody,
      htmlBody: htmlBody
    });

    // Mark all included records as sent for today
    items.forEach(function (item) {
      item.rec.lastSentDate = todayStr;
      if (item.rec.autoStopAfterDue && item.diffDays <= 0) {
        item.rec.emailEnabled = false;
      }
      saveOrDeleteRecord(props, item.propKey, item.rec);
    });
  });
}

function buildConsolidatedSubject(items, todayStr) {
  if (items.length === 1) {
    const it = items[0];
    const co = (it.rec.companyName || '').trim();
    return 'LedgerBook Account: ' + it.rec.name +
      ' — ' + it.matchLabel +
      (co ? (' for ' + co) : '') +
      ' (' + formatMoneyEmail(it.rec.balance) + ')';
  }

  let overdueCount = 0;
  let todayCount = 0;
  let upcomingCount = 0;
  items.forEach(function (it) {
    if (it.statusType === 'overdue') overdueCount++;
    else if (it.statusType === 'today') todayCount++;
    else upcomingCount++;
  });

  const parts = [];
  if (overdueCount) parts.push(overdueCount + ' Overdue');
  if (todayCount) parts.push(todayCount + ' Due Today');
  if (upcomingCount) parts.push(upcomingCount + ' Upcoming');

  return 'LedgerBook: ' + items.length + ' Due Reminders' +
    (parts.length ? (' (' + parts.join(', ') + ')') : '') +
    ' · ' + formatPrettyDate(todayStr);
}

function buildConsolidatedPlainBody(items, todayStr) {
  const lines = [
    'LedgerBook Due Reminders (' + formatPrettyDate(todayStr) + ')',
    'Total Due Accounts: ' + items.length,
    '==========================================',
    ''
  ];

  items.forEach(function (it, idx) {
    const rec = it.rec;
    const co = (rec.companyName || '').trim();
    lines.push((idx + 1) + '. ' + rec.name + ' [' + it.matchLabel + ']');
    if (co) lines.push('   Company: ' + co);
    lines.push('   Due Date: ' + formatPrettyDate(rec.dueDate));
    lines.push('   Current Balance: ' + formatBal(rec.balance));
    if (rec.note) lines.push('   Note: ' + rec.note);
    lines.push('');
  });

  lines.push("Powered by Adnaan's LedgerBook");
  return lines.join('\n');
}

/* ================= OPTIONAL EXACT-TIME TRIGGER HELPER ================= */
function setCustomDailyTrigger(hour24, minute) {
  const h = (typeof hour24 === 'number' && hour24 >= 0 && hour24 <= 23) ? hour24 : 9;
  const m = (typeof minute === 'number' && minute >= 0 && minute <= 59) ? minute : 0;

  ScriptApp.getProjectTriggers().forEach(function (t) {
    if (t.getHandlerFunction() === 'dailyDueReminderCheck') {
      ScriptApp.deleteTrigger(t);
    }
  });

  ScriptApp.newTrigger('dailyDueReminderCheck')
    .timeBased()
    .everyDays(1)
    .atHour(h)
    .nearMinute(m)
    .create();

  Logger.log('Daily trigger set for ~' + h + ':' + ('0' + m).slice(-2) + ' (' + getTz() + ')');
}

/* ================= FORCE PREVIEW & DIAGNOSTICS ================= */
function forceSendPreview() {
  const props = PropertiesService.getUserProperties();
  const all = props.getProperties();
  Object.keys(all).forEach(function (k) {
    if (k.indexOf(ITEM_PREFIX) === 0) {
      const rec = JSON.parse(all[k]);
      rec.lastSentDate = '';
      props.setProperty(k, JSON.stringify(rec));
    }
  });
  dailyDueReminderCheck();
}

function debugCheckRecords() {
  const props = PropertiesService.getUserProperties();
  const all = props.getProperties();
  const tz = getTz();
  const todayStr = Utilities.formatDate(new Date(), tz, 'yyyy-MM-dd');
  const todayMs = toUtcMidnightMs(todayStr);

  Logger.log('Timezone: ' + tz + ' | Script Today: ' + todayStr);
  const keys = Object.keys(all).filter(function (k) { return k.indexOf(ITEM_PREFIX) === 0; });
  Logger.log('Total synced ledgers found: ' + keys.length);

  keys.forEach(function (k) {
    const rec = JSON.parse(all[k]);
    const diffDays = rec.dueDate ? Math.round((toUtcMidnightMs(rec.dueDate) - todayMs) / 86400000) : null;
    const balOk = shouldTriggerForBalance(rec.balance, rec.direction, rec.threshold);
    Logger.log(
      'Ledger: ' + rec.name +
      ' | emailEnabled=' + rec.emailEnabled +
      ' | calendarEnabled=' + rec.calendarEnabled +
      ' | dueDate=' + rec.dueDate +
      ' | calendarTime=' + (rec.calendarTime || '09:00') +
      ' | diffDays=' + diffDays +
      ' | beforeDays=' + JSON.stringify(rec.beforeDays) +
      ' | afterDays=' + JSON.stringify(rec.afterDays) +
      ' | balance=' + rec.balance +
      ' | balRulePass=' + balOk +
      ' | lastSentDate=' + rec.lastSentDate
    );
  });
}

/* ================= CONSOLIDATED HTML EMAIL TEMPLATES ================= */
function getStatusStyleColors(statusType) {
  if (statusType === 'today') {
    return { pillBg: '#fffbeb', pillColor: '#b45309', pillBorder: '#fde68a' };
  }
  if (statusType === 'overdue') {
    return { pillBg: '#fef2f2', pillColor: '#dc2626', pillBorder: '#fecaca' };
  }
  return { pillBg: '#eef2ff', pillColor: '#4338ca', pillBorder: '#c7d2fe' };
}

function buildCardInnerHtml(rec, matchLabel, statusType, todayStr) {
  const co = (rec.companyName || '').trim();
  const bal = Number(rec.balance) || 0;
  const isDebit = bal > 0;
  const balDisplay = formatMoneyEmail(bal);
  const balBg = isDebit ? '#f0fdf4' : '#fef2f2';
  const balBorder = isDebit ? '#bbf7d0' : '#fecaca';
  const balColor = isDebit ? '#15803d' : '#dc2626';

  const pill = getStatusStyleColors(statusType);
  const prettyDue = formatPrettyDate(rec.dueDate);
  const prettyToday = formatPrettyDate(todayStr);

  return '' +
  '<table role="presentation" cellpadding="0" cellspacing="0" width="100%" style="width:100%;margin:0 auto;background-color:#ffffff;border-radius:16px;overflow:hidden;border:1px solid #e2e8f0;">' +
    '<tr>' +
      '<td style="padding:18px 22px;background-color:#4f46e5;background:linear-gradient(120deg,#4f46e5,#7c3aed);color:#ffffff;">' +
        '<table role="presentation" width="100%" cellpadding="0" cellspacing="0">' +
          '<tr>' +
            '<td style="font-size:18px;font-weight:800;letter-spacing:-0.3px;color:#ffffff;">' + escHtml(co || 'LedgerBook') + '</td>' +
            '<td align="right" style="font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:1px;color:#e0e7ff;">Due Reminder</td>' +
          '</tr>' +
        '</table>' +
        '<div style="font-size:11px;color:#e0e7ff;margin-top:3px;">Powered by Adnaan\'s LedgerBook</div>' +
      '</td>' +
    '</tr>' +

    '<tr>' +
      '<td style="padding:20px 22px;background-color:#ffffff;">' +
        '<div style="margin-bottom:12px;">' +
          '<span style="display:inline-block;padding:5px 12px;border-radius:999px;font-size:12px;font-weight:800;background-color:' + pill.pillBg + ';color:' + pill.pillColor + ';border:1px solid ' + pill.pillBorder + ';">' +
            escHtml(matchLabel) +
          '</span>' +
        '</div>' +

        '<div style="font-size:12px;text-transform:uppercase;letter-spacing:0.8px;color:#64748b;font-weight:700;">Ledger / Account</div>' +
        '<div style="font-size:22px;font-weight:800;color:#0f172a;margin-top:2px;margin-bottom:14px;">' + escHtml(rec.name) + '</div>' +

        '<div style="background-color:' + balBg + ';border:1px solid ' + balBorder + ';border-radius:12px;padding:14px 16px;margin-bottom:16px;">' +
          '<div style="font-size:11px;text-transform:uppercase;letter-spacing:0.8px;color:' + balColor + ';font-weight:800;">CURRENT BALANCE</div>' +
          '<div style="font-size:28px;font-weight:800;color:' + balColor + ';margin-top:4px;letter-spacing:-0.5px;">' + escHtml(balDisplay) + '</div>' +
        '</div>' +

        '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color:#f8fafc;border:1px solid #e2e8f0;border-radius:12px;">' +
          '<tr>' +
            '<td style="padding:11px 14px;border-bottom:1px dashed #e2e8f0;font-size:12px;color:#64748b;font-weight:700;">Due Date</td>' +
            '<td align="right" style="padding:11px 14px;border-bottom:1px dashed #e2e8f0;font-size:13px;color:#0f172a;font-weight:800;">' + escHtml(prettyDue) + '</td>' +
          '</tr>' +
          '<tr>' +
            '<td style="padding:11px 14px;' + (rec.note ? 'border-bottom:1px dashed #e2e8f0;' : '') + 'font-size:12px;color:#64748b;font-weight:700;">Reminder Date</td>' +
            '<td align="right" style="padding:11px 14px;' + (rec.note ? 'border-bottom:1px dashed #e2e8f0;' : '') + 'font-size:13px;color:#0f172a;font-weight:700;">' + escHtml(prettyToday) + '</td>' +
          '</tr>' +
          (rec.note
            ? '<tr>' +
                '<td style="padding:11px 14px;font-size:12px;color:#64748b;font-weight:700;vertical-align:top;">Note</td>' +
                '<td align="right" style="padding:11px 14px;font-size:13px;color:#0f172a;font-weight:600;">' + escHtml(rec.note) + '</td>' +
              '</tr>'
            : '') +
        '</table>' +
      '</td>' +
    '</tr>' +
  '</table>';
}

function buildConsolidatedReminderEmailHtml(items, todayStr) {
  let overdueCount = 0;
  let todayCount = 0;
  let upcomingCount = 0;
  items.forEach(function (it) {
    if (it.statusType === 'overdue') overdueCount++;
    else if (it.statusType === 'today') todayCount++;
    else upcomingCount++;
  });

  const badgesHtml = [
    overdueCount ? '<span style="display:inline-block;padding:4px 10px;border-radius:999px;font-size:11px;font-weight:800;background-color:#fef2f2;color:#dc2626;border:1px solid #fecaca;margin-right:6px;">' + overdueCount + ' Overdue</span>' : '',
    todayCount ? '<span style="display:inline-block;padding:4px 10px;border-radius:999px;font-size:11px;font-weight:800;background-color:#fffbeb;color:#b45309;border:1px solid #fde68a;margin-right:6px;">' + todayCount + ' Due Today</span>' : '',
    upcomingCount ? '<span style="display:inline-block;padding:4px 10px;border-radius:999px;font-size:11px;font-weight:800;background-color:#eef2ff;color:#4338ca;border:1px solid #c7d2fe;">' + upcomingCount + ' Upcoming</span>' : ''
  ].filter(Boolean).join('');

  const cardsHtml = items.map(function (item) {
    return '<div style="margin-bottom:14px;">' +
      buildCardInnerHtml(item.rec, item.matchLabel, item.statusType, todayStr) +
    '</div>';
  }).join('');

  return '<!DOCTYPE html>' +
  '<html>' +
  '<head>' +
    '<meta charset="utf-8">' +
    '<meta name="viewport" content="width=device-width,initial-scale=1">' +
  '</head>' +
  '<body style="margin:0;padding:0;background-color:#eef2f8;">' +
    '<div style="margin:0;padding:24px 12px;background-color:#eef2f8;font-family:-apple-system,BlinkMacSystemFont,\'Segoe UI\',Roboto,Arial,sans-serif;color:#0f172a;">' +
      '<div style="max-width:480px;margin:0 auto;">' +

        /* Top Consolidated Summary Header */
        '<table role="presentation" cellpadding="0" cellspacing="0" width="100%" style="width:100%;margin-bottom:14px;background-color:#ffffff;border-radius:16px;overflow:hidden;border:1px solid #e2e8f0;">' +
          '<tr>' +
            '<td style="padding:18px 22px;background-color:#0f172a;color:#ffffff;">' +
              '<table role="presentation" width="100%" cellpadding="0" cellspacing="0">' +
                '<tr>' +
                  '<td style="font-size:19px;font-weight:800;letter-spacing:-0.3px;color:#ffffff;">LedgerBook Due Summary</td>' +
                  '<td align="right" style="font-size:12px;font-weight:700;color:#cbd5e1;">' + escHtml(formatPrettyDate(todayStr)) + '</td>' +
                '</tr>' +
              '</table>' +
              '<div style="font-size:12px;color:#cbd5e1;margin-top:4px;">' +
                items.length + (items.length === 1 ? ' account requires attention' : ' accounts require attention') +
              '</div>' +
            '</td>' +
          '</tr>' +
          (badgesHtml
            ? '<tr><td style="padding:12px 20px;background-color:#ffffff;">' + badgesHtml + '</td></tr>'
            : '') +
        '</table>' +

        /* All Due Ledger Cards */
        cardsHtml +

        /* Footer */
        '<table role="presentation" cellpadding="0" cellspacing="0" width="100%" style="width:100%;margin-top:8px;">' +
          '<tr>' +
            '<td align="center" style="font-size:11px;color:#64748b;padding:4px 12px;">' +
              "Powered by <b>Adnaan's LedgerBook</b>" +
            '</td>' +
          '</tr>' +
        '</table>' +

      '</div>' +
    '</div>' +
  '</body>' +
  '</html>';
}

function buildTestEmailHtml(to, calName, tz) {
  return '' +
  '<div style="margin:0;padding:24px 12px;background:#eef2f8;font-family:-apple-system,BlinkMacSystemFont,\'Segoe UI\',Roboto,Arial,sans-serif;color:#0f172a;">' +
    '<table role="presentation" cellpadding="0" cellspacing="0" width="100%" style="max-width:460px;margin:0 auto;background:#ffffff;border-radius:16px;overflow:hidden;border:1px solid #e2e8f0;">' +
      '<tr>' +
        '<td style="padding:20px 24px;background-color:#16a34a;background:linear-gradient(120deg,#16a34a,#059669);color:#ffffff;">' +
          '<div style="font-size:19px;font-weight:800;">LedgerBook Connected</div>' +
          '<div style="font-size:11px;opacity:0.9;margin-top:3px;">Powered by Adnaan\'s LedgerBook</div>' +
        '</td>' +
      '</tr>' +
      '<tr>' +
        '<td style="padding:20px 24px;">' +
          '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:12px;">' +
            '<tr><td style="padding:10px 14px;border-bottom:1px dashed #e2e8f0;font-size:12px;color:#64748b;font-weight:700;">Email</td><td align="right" style="padding:10px 14px;border-bottom:1px dashed #e2e8f0;font-size:13px;font-weight:800;color:#15803d;">OK · ' + escHtml(to) + '</td></tr>' +
            '<tr><td style="padding:10px 14px;border-bottom:1px dashed #e2e8f0;font-size:12px;color:#64748b;font-weight:700;">Calendar</td><td align="right" style="padding:10px 14px;border-bottom:1px dashed #e2e8f0;font-size:13px;font-weight:800;color:#15803d;">OK · ' + escHtml(calName) + '</td></tr>' +
            '<tr><td style="padding:10px 14px;border-bottom:1px dashed #e2e8f0;font-size:12px;color:#64748b;font-weight:700;">Timezone</td><td align="right" style="padding:10px 14px;border-bottom:1px dashed #e2e8f0;font-size:13px;font-weight:700;">' + escHtml(tz) + '</td></tr>' +
            '<tr><td style="padding:10px 14px;font-size:12px;color:#64748b;font-weight:700;">Trigger</td><td align="right" style="padding:10px 14px;font-size:12px;font-weight:700;">Runs at any schedule you set</td></tr>' +
          '</table>' +
        '</td>' +
      '</tr>' +
    '</table>' +
  '</div>';
}

/* ================= HELPERS ================= */
function shouldTriggerForBalance(balance, direction, threshold) {
  const bal = Number(balance) || 0;
  if (bal === 0) return false;

  const dir = direction || 'both';
  if (dir === 'debit' && bal <= 0) return false;
  if (dir === 'credit' && bal >= 0) return false;

  if (threshold === null || threshold === undefined || threshold === '' || Number(threshold) === 0) {
    return true;
  }

  const thr = Number(threshold);
  if (isNaN(thr)) return true;
  if (thr < 0) return bal <= thr;
  if (dir === 'debit') return bal >= thr;
  if (dir === 'credit') return bal <= -thr;
  return Math.abs(bal) >= thr;
}

function saveOrDeleteRecord(props, propKey, rec) {
  if (!rec.emailEnabled && !rec.calendarEnabled) {
    props.deleteProperty(propKey);
  } else {
    props.setProperty(propKey, JSON.stringify(rec));
  }
}

function loadRecord(props, propKey) {
  try {
    const raw = props.getProperty(propKey);
    return raw ? JSON.parse(raw) : {};
  } catch (e) {
    return {};
  }
}

function cleanDaysArray(arr) {
  if (!Array.isArray(arr)) return [];
  const seen = {};
  const out = [];
  arr.forEach(function (v) {
    const n = parseInt(v, 10);
    if (!isNaN(n) && n > 0 && !seen[n]) {
      seen[n] = true;
      out.push(n);
    }
  });
  return out;
}

function parseLocalDate(iso) {
  const p = String(iso || '').split('-');
  if (p.length !== 3) return null;
  return new Date(Number(p[0]), Number(p[1]) - 1, Number(p[2]));
}

function parseLocalDateTime(isoDate, hhmm) {
  const p = String(isoDate || '').split('-');
  if (p.length !== 3) return null;
  const tp = String(hhmm || '09:00').split(':');
  const h = parseInt(tp[0], 10);
  const m = parseInt(tp[1], 10);
  const hour = (!isNaN(h) && h >= 0 && h <= 23) ? h : 9;
  const min = (!isNaN(m) && m >= 0 && m <= 59) ? m : 0;
  return new Date(Number(p[0]), Number(p[1]) - 1, Number(p[2]), hour, min, 0, 0);
}

function toUtcMidnightMs(iso) {
  const p = String(iso || '').split('-');
  if (p.length !== 3) return NaN;
  return Date.UTC(Number(p[0]), Number(p[1]) - 1, Number(p[2]));
}

function formatPrettyDate(iso) {
  const d = parseLocalDate(iso);
  if (!d || isNaN(d.getTime())) return String(iso || '—');
  return Utilities.formatDate(d, getTz(), 'dd MMM yyyy');
}

function formatMoneyEmail(n) {
  const num = Number(n) || 0;
  const abs = Math.abs(num);
  const str = abs.toLocaleString('en-IN', { maximumFractionDigits: 2 });
  return (num < 0 ? '−' : '') + '₹' + str;
}

function formatBal(n) {
  const num = Number(n) || 0;
  if (num === 0) return 'Settled (₹0)';
  const str = formatMoneyEmail(num);
  if (num > 0) return str + " (Debit · You'll Get)";
  return str + " (Credit · You'll Give)";
}

function escHtml(s) {
  return String(s === null || s === undefined ? '' : s)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function getTz() {
  return Session.getScriptTimeZone() || 'Asia/Kolkata';
}

function jsonOut(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}