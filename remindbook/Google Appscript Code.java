/**
 * RemindBook — Consolidated Digest Email (All Files Combined), Calendar Sync & DueHub API (Google Apps Script)
 * -------------------------------------------------------------------------------------------------------------
 * 1. Change SECRET_KEY below to your own private PIN/password.
 * 2. After pasting, save (Ctrl+S) and redeploy:
 *    Deploy -> Manage deployments -> Edit (pencil) -> Version: New version -> Deploy.
 * 3. Set your Time-driven Trigger for `dailyDueReminderCheck` to ANY time
 *    (same-day guard prevents duplicate emails on the same day).
 */

const SECRET_KEY = '000000'; // <-- Change this to your secret PIN (must match HTML settings)
const ITEM_PREFIX = 'RB_ITEM_';
const CALENDAR_NAME = 'RemindBook';
const CALENDAR_ID_PROP = 'RB_CALENDAR_ID';

const CARD_THEMES = [
  { accent: '#4f46e5', soft: '#eef2ff', border: '#c7d2fe', text: '#3730a3' }, // Indigo
  { accent: '#0d9488', soft: '#f0fdfa', border: '#99f6e4', text: '#115e59' }, // Teal
  { accent: '#d97706', soft: '#fffbeb', border: '#fde68a', text: '#92400e' }, // Amber
  { accent: '#e11d48', soft: '#fff1f2', border: '#fecdd3', text: '#9f1239' }, // Rose
  { accent: '#7c3aed', soft: '#f5f3ff', border: '#ddd6fe', text: '#5b21b6' }, // Violet
  { accent: '#0284c7', soft: '#f0f9ff', border: '#bae6fd', text: '#075985' }  // Sky
];

function doGet(e) {
  return jsonOut({ ok: true, status: 'RemindBook Reminder & DueHub Script is live.' });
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
    if (action === 'saveReminderRecords') return handleSaveReminderRecords(data);
    if (action === 'deleteReminderRecords') return handleDeleteReminderRecords(data);

    return jsonOut({ ok: false, error: 'Unknown action: ' + action });
  } catch (err) {
    return jsonOut({ ok: false, error: err && err.message ? err.message : String(err) });
  }
}

/* ================= CALENDAR LOOKUP / CREATION / EVENT HELPERS ================= */
function getOrCreateRemindBookCalendar() {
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
  newCal.setDescription('Reminders synced from RemindBook');
  props.setProperty(CALENDAR_ID_PROP, newCal.getId());
  return newCal;
}

function findEventOnDefaultCalendar(eventId, remindCal) {
  if (!eventId) return null;
  try {
    const defCal = CalendarApp.getDefaultCalendar();
    if (defCal && (!remindCal || defCal.getId() !== remindCal.getId())) {
      return defCal.getEventById(eventId);
    }
  } catch (e) {}
  return null;
}

function deleteCalendarEventById(eventId, remindCal) {
  if (!eventId) return false;
  let removed = false;
  const cal = remindCal || getOrCreateRemindBookCalendar();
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

function upsertRemindCalendarEvent(cal, existingEventId, opts) {
  const calTime = /^\d{2}:\d{2}$/.test(String(opts.calendarTime || '')) ? String(opts.calendarTime) : '09:00';
  const startTime = parseLocalDateTime(opts.dueDate, calTime);
  if (!startTime || isNaN(startTime.getTime())) {
    throw new Error('Invalid reminding date or time');
  }
  const endTime = new Date(startTime.getTime() + 30 * 60000);

  const cardName = String(opts.cardName || 'Untitled Card').trim();
  const cardNote = String(opts.cardNote || '').trim();
  const cardDetails = cleanDetailsArray(opts.cardDetails);
  const titleText = String(opts.title || 'Untitled Reminder').trim();
  const descText = String(opts.description || '').trim();

  const evTitle = '[Reminder] ' + titleText + ' — ' + cardName;
  const descLines = [
    'Card: ' + cardName,
    cardNote ? ('Card Note: ' + cardNote) : ''
  ];
  cardDetails.forEach(function (d) {
    if (d.label && d.value) descLines.push(d.label + ': ' + d.value);
    else if (d.label || d.value) descLines.push(d.label || d.value);
  });
  descLines.push('Reminder: ' + titleText);
  if (descText) descLines.push('Description: ' + descText);
  descLines.push('Reminding Date: ' + formatPrettyDate(opts.dueDate) + ' at ' + calTime);
  descLines.push('');
  descLines.push("Powered by Adnaan's RemindBook");

  const description = descLines.filter(function (line, idx) {
    return line !== '' || idx === descLines.length - 2;
  }).join('\n');

  let ev = null;
  let isInRemindCal = false;
  if (existingEventId) {
    try {
      ev = cal.getEventById(existingEventId);
      if (ev) isInRemindCal = true;
    } catch (e) { ev = null; }
  }

  if (!ev && existingEventId) {
    const oldDefaultEv = findEventOnDefaultCalendar(existingEventId, cal);
    if (oldDefaultEv) {
      try { oldDefaultEv.deleteEvent(); } catch (e) {}
    }
  }

  if (ev && isInRemindCal && !ev.isAllDayEvent()) {
    ev.setTitle(evTitle);
    ev.setDescription(description);
    ev.setTime(startTime, endTime);
  } else {
    if (ev) {
      try { ev.deleteEvent(); } catch (e) {}
    }
    ev = cal.createEvent(evTitle, startTime, endTime, { description: description });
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

  const cal = getOrCreateRemindBookCalendar();
  const calName = cal ? cal.getName() : CALENDAR_NAME;
  const tz = getTz();

  const plainBody =
    'Success! Your RemindBook Google Apps Script is connected.\n\n' +
    'Email permission: OK (' + to + ')\n' +
    'Calendar permission: OK (' + calName + ')\n' +
    'Digest Mode: One consolidated email across all files (multi-file, multi-card & multi-row)\n' +
    'Timezone: ' + tz;

  const htmlBody = buildTestEmailHtml(to, calName, tz);

  MailApp.sendEmail({
    to: to,
    subject: 'RemindBook — Connection & Digest Mode Verified',
    body: plainBody,
    htmlBody: htmlBody
  });

  return jsonOut({
    ok: true,
    message: 'Verified! Test email sent to ' + to + ' and Calendar "' + calName + '" is accessible.'
  });
}

/* ================= LIST ALL RECORDS (FOR REMIND DUEHUB) ================= */
function handleListRecords() {
  const props = PropertiesService.getUserProperties();
  const all = props.getProperties();
  const tz = getTz();
  const todayStr = Utilities.formatDate(new Date(), tz, 'yyyy-MM-dd');
  const cal = getOrCreateRemindBookCalendar();

  const records = [];
  Object.keys(all).forEach(function (propKey) {
    if (propKey.indexOf(ITEM_PREFIX) !== 0) return;
    try {
      const parsed = JSON.parse(all[propKey]);
      if (!parsed || typeof parsed !== 'object') return;
      const key = String(parsed.reminderKey || propKey.slice(ITEM_PREFIX.length)).trim();
      records.push(normalizeRecordOut(parsed, key));
    } catch (e) {}
  });

  records.sort(function (a, b) {
    const fa = String(a.fileName || '');
    const fb = String(b.fileName || '');
    if (fa !== fb) return fa.localeCompare(fb);
    const ca = String(a.cardName || '');
    const cb = String(b.cardName || '');
    if (ca !== cb) return ca.localeCompare(cb);
    const da = a.dueDate || '9999-99-99';
    const db = b.dueDate || '9999-99-99';
    if (da !== db) return da.localeCompare(db);
    return String(a.title || '').localeCompare(String(b.title || ''));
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
  const rKey = String(rec.reminderKey || fallbackKey || '').trim();
  const parts = rKey.split('__');
  const cardId = parts.length > 1 ? parts[0] : String(rec.cardId || rKey || '');
  const remId = parts.length > 1 ? parts.slice(1).join('__') : String(rec.remId || rKey || '');

  return {
    reminderKey: rKey,
    cardId: cardId,
    remId: remId,
    fileKey: String(rec.fileKey || rec.fileName || 'RemindBook'),
    fileName: String(rec.fileName || 'RemindBook'),
    emailEnabled: !!rec.emailEnabled,
    calendarEnabled: !!rec.calendarEnabled,
    calendarEventId: String(rec.calendarEventId || ''),
    email: String(rec.email || ''),
    cardName: String(rec.cardName || 'Untitled Card'),
    cardNote: String(rec.cardNote || ''),
    cardDetails: cleanDetailsArray(rec.cardDetails),
    title: String(rec.title || 'Untitled Reminder'),
    description: String(rec.description || ''),
    dueDate: String(rec.dueDate || ''),
    calendarTime: /^\d{2}:\d{2}$/.test(String(rec.calendarTime || '')) ? String(rec.calendarTime) : '09:00',
    beforeDays: cleanDaysArray(rec.beforeDays),
    onDueDate: rec.onDueDate !== false,
    afterDays: cleanDaysArray(rec.afterDays),
    autoStopAfterDue: !!rec.autoStopAfterDue,
    lastSentDate: String(rec.lastSentDate || ''),
    updatedAt: String(rec.updatedAt || '')
  };
}

/* ================= BATCH / CARD-WISE SAVE REMINDER RECORDS ================= */
function handleSaveReminderRecords(data) {
  let items = [];
  if (Array.isArray(data.items)) {
    items = data.items;
  } else if (data.reminderKey) {
    items = [data];
  }
  if (!items.length) return jsonOut({ ok: false, error: 'Missing reminder item(s)' });

  const props = PropertiesService.getUserProperties();
  const cal = getOrCreateRemindBookCalendar();
  const results = [];

  items.forEach(function (item) {
    const key = String(item.reminderKey || '').trim();
    if (!key) return;

    const propKey = ITEM_PREFIX + key;
    const existing = loadRecord(props, propKey);

    const dueDate = String(item.dueDate !== undefined ? item.dueDate : (existing.dueDate || '')).trim();
    const hasDueDate = !!dueDate;
    const emailEnabled = hasDueDate && (item.emailEnabled !== undefined ? !!item.emailEnabled : !!existing.emailEnabled);
    const calendarEnabled = hasDueDate && (item.calendarEnabled !== undefined ? !!item.calendarEnabled : !!existing.calendarEnabled);

    const dueDateChanged = (existing.dueDate || '') !== dueDate;
    const resetLastSent = !!item.resetLastSent;

    const fileName = String(item.fileName !== undefined ? item.fileName : (existing.fileName || 'RemindBook')).trim() || 'RemindBook';
    const fileKey = String(item.fileKey !== undefined ? item.fileKey : (existing.fileKey || fileName)).trim() || 'RemindBook';
    const cardName = (item.cardName !== undefined) ? String(item.cardName || 'Untitled Card') : String(existing.cardName || 'Untitled Card');
    const cardNote = (item.cardNote !== undefined) ? String(item.cardNote || '') : String(existing.cardNote || '');
    const cardDetails = (item.cardDetails !== undefined) ? cleanDetailsArray(item.cardDetails) : cleanDetailsArray(existing.cardDetails);
    const title = (item.title !== undefined) ? String(item.title || 'Untitled Reminder') : String(existing.title || 'Untitled Reminder');
    const description = (item.description !== undefined) ? String(item.description || '') : String(existing.description || '');
    const beforeDays = (item.beforeDays !== undefined) ? cleanDaysArray(item.beforeDays) : cleanDaysArray(existing.beforeDays);
    const calTime = /^\d{2}:\d{2}$/.test(String(item.calendarTime || existing.calendarTime || ''))
      ? String(item.calendarTime || existing.calendarTime)
      : '09:00';

    let calendarEventId = existing.calendarEventId || '';
    if (calendarEnabled) {
      const up = upsertRemindCalendarEvent(cal, calendarEventId, {
        dueDate: dueDate,
        calendarTime: calTime,
        cardName: cardName,
        cardNote: cardNote,
        cardDetails: cardDetails,
        title: title,
        description: description,
        beforeDays: beforeDays
      });
      calendarEventId = up.eventId;
    } else if (calendarEventId) {
      deleteCalendarEventById(calendarEventId, cal);
      calendarEventId = '';
    }

    const rec = Object.assign({}, existing, {
      reminderKey: key,
      fileKey: fileKey,
      fileName: fileName,
      emailEnabled: emailEnabled,
      calendarEnabled: calendarEnabled,
      calendarEventId: calendarEventId,
      email: (item.email || '').trim() || existing.email || Session.getActiveUser().getEmail() || '',
      cardName: cardName,
      cardNote: cardNote,
      cardDetails: cardDetails,
      title: title,
      description: description,
      dueDate: dueDate,
      calendarTime: calTime,
      beforeDays: beforeDays,
      onDueDate: (item.onDueDate !== undefined) ? (item.onDueDate !== false) : (existing.onDueDate !== false),
      afterDays: (item.afterDays !== undefined) ? cleanDaysArray(item.afterDays) : cleanDaysArray(existing.afterDays),
      autoStopAfterDue: (item.autoStopAfterDue !== undefined) ? !!item.autoStopAfterDue : !!existing.autoStopAfterDue,
      lastSentDate: (dueDateChanged || resetLastSent) ? '' : (existing.lastSentDate || ''),
      updatedAt: new Date().toISOString()
    });

    saveOrDeleteRecord(props, propKey, rec);
    const deleted = (!rec.emailEnabled && !rec.calendarEnabled);

    results.push({
      reminderKey: key,
      deleted: deleted,
      record: deleted ? null : normalizeRecordOut(rec, key)
    });
  });

  return jsonOut({
    ok: true,
    action: 'saveReminderRecords',
    count: results.length,
    calendarName: cal ? cal.getName() : CALENDAR_NAME,
    results: results
  });
}

/* ================= DELETE SINGLE / CARD / BULK REMINDER RECORDS ================= */
function handleDeleteReminderRecords(data) {
  const scopeRaw = String(data.scope || 'both').toLowerCase();
  const scope = (scopeRaw === 'email' || scopeRaw === 'calendar') ? scopeRaw : 'both';

  let keys = [];
  if (Array.isArray(data.reminderKeys)) {
    keys = data.reminderKeys;
  } else if (data.reminderKey) {
    keys = [data.reminderKey];
  }
  keys = keys.map(function (k) { return String(k || '').trim(); }).filter(Boolean);
  if (!keys.length) return jsonOut({ ok: false, error: 'Missing reminderKey(s)' });

  const props = PropertiesService.getUserProperties();
  const cal = (scope === 'calendar' || scope === 'both') ? getOrCreateRemindBookCalendar() : null;
  const results = [];

  keys.forEach(function (key) {
    const propKey = ITEM_PREFIX + key;
    const raw = props.getProperty(propKey);
    if (!raw) {
      results.push({ reminderKey: key, found: false, deleted: true, record: null });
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

    rec.reminderKey = key;
    rec.updatedAt = new Date().toISOString();

    saveOrDeleteRecord(props, propKey, rec);
    const fullyDeleted = (!rec.emailEnabled && !rec.calendarEnabled);

    results.push({
      reminderKey: key,
      found: true,
      deleted: fullyDeleted,
      calendarRemoved: calRemoved,
      record: fullyDeleted ? null : normalizeRecordOut(rec, key)
    });
  });

  return jsonOut({
    ok: true,
    action: 'deleteReminderRecords',
    scope: scope,
    count: results.length,
    results: results
  });
}

/* ================= SYNC EMAIL (PER REMINDER ROW — REMINDBOOK COMPAT) ================= */
function handleSyncEmail(data) {
  const key = String(data.reminderKey || '').trim();
  if (!key) return jsonOut({ ok: false, error: 'Missing reminderKey' });

  const props = PropertiesService.getUserProperties();
  const propKey = ITEM_PREFIX + key;
  const existing = loadRecord(props, propKey);

  const enabled = !!data.enabled && !!data.dueDate;
  const dueDateChanged = existing.dueDate !== (data.dueDate || '');

  const rawFileName = String(data.fileName || existing.fileName || 'RemindBook').trim() || 'RemindBook';
  const fileName = rawFileName.split('/').pop().trim() || 'RemindBook';
  const rawFileKey = String(data.fileKey || data.fileName || existing.fileKey || fileName).trim() || 'RemindBook';
  const fileKey = rawFileKey.split('/').pop().trim() || fileName;

  const rec = Object.assign({}, existing, {
    reminderKey: key,
    fileKey: fileKey,
    fileName: fileName,
    emailEnabled: enabled,
    email: (data.email || '').trim() || existing.email || Session.getActiveUser().getEmail() || '',
    cardName: String(data.cardName || 'Untitled Card'),
    cardNote: String(data.cardNote || ''),
    cardDetails: cleanDetailsArray(data.cardDetails),
    title: String(data.title || 'Untitled Reminder'),
    description: String(data.description || ''),
    dueDate: String(data.dueDate || ''),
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
    reminderKey: key,
    emailEnabled: rec.emailEnabled
  });
}

/* ================= SYNC CALENDAR (PER REMINDER ROW — REMINDBOOK COMPAT) ================= */
function handleSyncCalendar(data) {
  const key = String(data.reminderKey || '').trim();
  if (!key) return jsonOut({ ok: false, error: 'Missing reminderKey' });

  const props = PropertiesService.getUserProperties();
  const propKey = ITEM_PREFIX + key;
  const existing = loadRecord(props, propKey);
  const cal = getOrCreateRemindBookCalendar();

  const enabled = !!data.enabled && !!data.dueDate;

  if (!enabled) {
    if (existing.calendarEventId) {
      deleteCalendarEventById(existing.calendarEventId, cal);
    }

    const rec = Object.assign({}, existing, {
      reminderKey: key,
      calendarEnabled: false,
      calendarEventId: '',
      updatedAt: new Date().toISOString()
    });

    saveOrDeleteRecord(props, propKey, rec);

    return jsonOut({
      ok: true,
      action: 'syncCalendar',
      reminderKey: key,
      calendarEnabled: false,
      removed: true
    });
  }

  const cardName = String(data.cardName || 'Untitled Card').trim();
  const cardNote = String(data.cardNote || '').trim();
  const cardDetails = cleanDetailsArray(data.cardDetails);
  const titleText = String(data.title || 'Untitled Reminder').trim();
  const descText = String(data.description || '').trim();

  const up = upsertRemindCalendarEvent(cal, existing.calendarEventId, {
    dueDate: String(data.dueDate),
    calendarTime: data.calendarTime,
    cardName: cardName,
    cardNote: cardNote,
    cardDetails: cardDetails,
    title: titleText,
    description: descText,
    beforeDays: data.beforeDays
  });

  const rawFileName = String(data.fileName || existing.fileName || 'RemindBook').trim() || 'RemindBook';
  const fileName = rawFileName.split('/').pop().trim() || 'RemindBook';
  const rawFileKey = String(data.fileKey || data.fileName || existing.fileKey || fileName).trim() || 'RemindBook';
  const fileKey = rawFileKey.split('/').pop().trim() || fileName;

  const rec = Object.assign({}, existing, {
    reminderKey: key,
    fileKey: fileKey,
    fileName: fileName,
    calendarEnabled: true,
    calendarEventId: up.eventId,
    cardName: cardName,
    cardNote: cardNote,
    cardDetails: cardDetails,
    title: titleText,
    description: descText,
    dueDate: String(data.dueDate),
    calendarTime: up.calendarTime,
    updatedAt: new Date().toISOString()
  });

  props.setProperty(propKey, JSON.stringify(rec));

  return jsonOut({
    ok: true,
    action: 'syncCalendar',
    reminderKey: key,
    calendarEnabled: true,
    eventId: rec.calendarEventId,
    calendarName: cal.getName()
  });
}

/* ================= DAILY CONSOLIDATED DIGEST CHECK (ALL FILES IN ONE EMAIL) ================= */
function dailyDueReminderCheck() {
  const props = PropertiesService.getUserProperties();
  const all = props.getProperties();
  const tz = getTz();
  const todayStr = Utilities.formatDate(new Date(), tz, 'yyyy-MM-dd');
  const todayMs = toUtcMidnightMs(todayStr);

  // Group ALL triggered reminders across ALL files by recipient email only
  const emailBuckets = {};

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

    let matchLabel = '';
    let statusType = 'upcoming';
    let urgencyRank = 3;
    const beforeDays = cleanDaysArray(rec.beforeDays);
    const afterDays = cleanDaysArray(rec.afterDays);

    if (diffDays > 0 && beforeDays.indexOf(diffDays) !== -1) {
      matchLabel = 'Due in ' + diffDays + (diffDays === 1 ? ' day' : ' days');
      statusType = 'upcoming';
      urgencyRank = 3;
    } else if (diffDays === 0 && rec.onDueDate !== false) {
      matchLabel = 'Due Today';
      statusType = 'today';
      urgencyRank = 2;
    } else if (diffDays < 0 && !rec.autoStopAfterDue) {
      const overdue = Math.abs(diffDays);
      if (afterDays.indexOf(overdue) !== -1) {
        matchLabel = 'Overdue by ' + overdue + (overdue === 1 ? ' day' : ' days');
        statusType = 'overdue';
        urgencyRank = 1;
      }
    }

    if (!matchLabel) return;
    if (rec.lastSentDate === todayStr) return;

    const to = (rec.email || '').trim() || Session.getActiveUser().getEmail();
    if (!to) return;

    const emailKey = to.toLowerCase();
    if (!emailBuckets[emailKey]) {
      emailBuckets[emailKey] = {
        to: to,
        filesMap: {},
        recordsToUpdate: []
      };
    }

    const bucket = emailBuckets[emailKey];
    const rawFile = String(rec.fileName || rec.fileKey || 'RemindBook').trim() || 'RemindBook';
    const fileName = rawFile.split('/').pop().trim() || 'RemindBook';
    const fileKey = (String(rec.fileKey || fileName).trim() || fileName).split('/').pop().trim() || fileName;
    const fMapKey = fileKey.toLowerCase();

    if (!bucket.filesMap[fMapKey]) {
      bucket.filesMap[fMapKey] = {
        fileKey: fileKey,
        fileName: fileName,
        minUrgency: urgencyRank,
        cardsMap: {}
      };
    } else if (urgencyRank < bucket.filesMap[fMapKey].minUrgency) {
      bucket.filesMap[fMapKey].minUrgency = urgencyRank;
    }

    const fileGroup = bucket.filesMap[fMapKey];
    const keyParts = String(rec.reminderKey || '').split('__');
    const cardId = keyParts.length > 1 ? keyParts[0] : String(rec.cardName || 'card');

    if (!fileGroup.cardsMap[cardId]) {
      fileGroup.cardsMap[cardId] = {
        cardId: cardId,
        cardName: String(rec.cardName || 'Untitled Card').trim(),
        cardNote: String(rec.cardNote || '').trim(),
        cardDetails: cleanDetailsArray(rec.cardDetails),
        updatedAt: rec.updatedAt || '',
        minUrgency: urgencyRank,
        rows: []
      };
    } else if ((rec.updatedAt || '') >= fileGroup.cardsMap[cardId].updatedAt) {
      fileGroup.cardsMap[cardId].cardName = String(rec.cardName || 'Untitled Card').trim();
      fileGroup.cardsMap[cardId].cardNote = String(rec.cardNote || '').trim();
      fileGroup.cardsMap[cardId].cardDetails = cleanDetailsArray(rec.cardDetails);
      fileGroup.cardsMap[cardId].updatedAt = rec.updatedAt || '';
    }

    if (urgencyRank < fileGroup.cardsMap[cardId].minUrgency) {
      fileGroup.cardsMap[cardId].minUrgency = urgencyRank;
    }

    fileGroup.cardsMap[cardId].rows.push({
      title: String(rec.title || 'Untitled Reminder').trim(),
      description: String(rec.description || '').trim(),
      dueDate: String(rec.dueDate || ''),
      diffDays: diffDays,
      matchLabel: matchLabel,
      statusType: statusType,
      urgencyRank: urgencyRank
    });

    bucket.recordsToUpdate.push({
      propKey: propKey,
      rec: rec,
      diffDays: diffDays
    });
  });

  // Send ONE combined email per recipient across ALL files
  Object.keys(emailBuckets).forEach(function (emailKey) {
    const bucket = emailBuckets[emailKey];

    const files = Object.keys(bucket.filesMap).map(function (fKey) {
      const f = bucket.filesMap[fKey];
      const cards = Object.keys(f.cardsMap).map(function (cId) {
        const c = f.cardsMap[cId];
        c.rows.sort(function (a, b) {
          if (a.urgencyRank !== b.urgencyRank) return a.urgencyRank - b.urgencyRank;
          return a.diffDays - b.diffDays;
        });
        return c;
      });

      cards.sort(function (a, b) {
        if (a.minUrgency !== b.minUrgency) return a.minUrgency - b.minUrgency;
        return a.cardName.localeCompare(b.cardName);
      });

      return {
        fileKey: f.fileKey,
        fileName: f.fileName,
        minUrgency: f.minUrgency,
        cards: cards
      };
    }).filter(function (f) { return f.cards.length > 0; });

    if (!files.length) return;

    files.sort(function (a, b) {
      if (a.minUrgency !== b.minUrgency) return a.minUrgency - b.minUrgency;
      return a.fileName.localeCompare(b.fileName);
    });

    let totalCards = 0;
    let totalRows = 0;
    let overdueCount = 0;
    let todayCount = 0;
    let upcomingCount = 0;

    files.forEach(function (f) {
      totalCards += f.cards.length;
      f.cards.forEach(function (c) {
        c.rows.forEach(function (r) {
          totalRows++;
          if (r.statusType === 'overdue') overdueCount++;
          else if (r.statusType === 'today') todayCount++;
          else upcomingCount++;
        });
      });
    });

    const summaryParts = [];
    if (overdueCount > 0) summaryParts.push(overdueCount + ' Overdue');
    if (todayCount > 0) summaryParts.push(todayCount + ' Due Today');
    if (upcomingCount > 0) summaryParts.push(upcomingCount + ' Upcoming');

    let prefixLabel = 'RemindBook';
    if (files.length === 1 && files[0].fileName && files[0].fileName !== 'RemindBook') {
      prefixLabel = 'RemindBook [' + files[0].fileName + ']';
    }

    const fileSuffix = files.length > 1 ? (' in ' + files.length + ' Files') : '';
    const subject =
      prefixLabel + ': ' +
      totalRows + (totalRows === 1 ? ' Reminder' : ' Reminders') +
      ' across ' + totalCards + (totalCards === 1 ? ' Card' : ' Cards') +
      fileSuffix +
      (summaryParts.length ? (' (' + summaryParts.join(', ') + ')') : '');

    const stats = {
      totalFiles: files.length,
      totalCards: totalCards,
      totalRows: totalRows,
      overdueCount: overdueCount,
      todayCount: todayCount,
      upcomingCount: upcomingCount
    };

    const plainBody = buildDigestPlainText(files, todayStr, stats);
    const htmlBody = buildDigestEmailHtml(files, todayStr, stats);

    MailApp.sendEmail({
      to: bucket.to,
      subject: subject,
      body: plainBody,
      htmlBody: htmlBody
    });

    bucket.recordsToUpdate.forEach(function (item) {
      item.rec.lastSentDate = todayStr;
      if (item.rec.autoStopAfterDue && item.diffDays <= 0) {
        item.rec.emailEnabled = false;
      }
      saveOrDeleteRecord(props, item.propKey, item.rec);
    });
  });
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
  Logger.log('Total synced reminders found: ' + keys.length);

  keys.forEach(function (k) {
    const rec = JSON.parse(all[k]);
    const diffDays = rec.dueDate ? Math.round((toUtcMidnightMs(rec.dueDate) - todayMs) / 86400000) : null;
    Logger.log(
      'File: ' + (rec.fileName || 'RemindBook') +
      ' | Card: ' + rec.cardName +
      ' | Reminder: ' + rec.title +
      ' | emailEnabled=' + rec.emailEnabled +
      ' | calendarEnabled=' + rec.calendarEnabled +
      ' | dueDate=' + rec.dueDate +
      ' | diffDays=' + diffDays +
      ' | beforeDays=' + JSON.stringify(rec.beforeDays) +
      ' | afterDays=' + JSON.stringify(rec.afterDays) +
      ' | lastSentDate=' + rec.lastSentDate
    );
  });
}

/* ================= CONSOLIDATED DIGEST EMAIL TEMPLATES ================= */
function buildDigestPlainText(files, todayStr, stats) {
  const lines = [
    'REMINDBOOK DAILY DIGEST — ' + formatPrettyDate(todayStr),
    'Summary: ' + stats.totalRows + ' reminder(s) across ' + stats.totalCards + ' card(s) in ' + stats.totalFiles + ' file(s)' +
      ' [Overdue: ' + stats.overdueCount + ', Due Today: ' + stats.todayCount + ', Upcoming: ' + stats.upcomingCount + ']',
    '====================================================',
    ''
  ];

  files.forEach(function (file, fIdx) {
    if (files.length > 1 || (file.fileName && file.fileName !== 'RemindBook')) {
      lines.push('>>> FILE ' + (fIdx + 1) + ': ' + (file.fileName || 'RemindBook'));
      lines.push('----------------------------------------------------');
    }

    file.cards.forEach(function (card, cIdx) {
      lines.push((cIdx + 1) + '. CARD: ' + card.cardName);
      if (card.cardNote) lines.push('   Note: ' + card.cardNote);
      if (card.cardDetails && card.cardDetails.length) {
        const detStr = card.cardDetails.map(function (d) {
          return (d.label && d.value) ? (d.label + ': ' + d.value) : (d.label || d.value);
        }).join(' | ');
        lines.push('   Details: ' + detStr);
      }
      card.rows.forEach(function (row, rIdx) {
        lines.push('   - [' + row.matchLabel.toUpperCase() + '] ' + (rIdx + 1) + ') ' + row.title + ' — ' + formatPrettyDate(row.dueDate));
        if (row.description) lines.push('     Description: ' + row.description);
      });
      lines.push('');
    });
  });

  lines.push("Powered by Adnaan's RemindBook");
  return lines.join('\n');
}

function buildDigestEmailHtml(files, todayStr, stats) {
  const prettyToday = formatPrettyDate(todayStr);
  const singleCustomFile = (files.length === 1 && files[0].fileName && files[0].fileName !== 'RemindBook');

  const summaryBadges = [];
  if (files.length > 1) {
    summaryBadges.push(renderHeaderStatChip(files.length + ' Files', '#1e293b', '#e2e8f0', '#334155'));
  }
  summaryBadges.push(renderHeaderStatChip(stats.totalCards + (stats.totalCards === 1 ? ' Card' : ' Cards'), '#1e293b', '#e2e8f0', '#334155'));
  summaryBadges.push(renderHeaderStatChip(stats.totalRows + (stats.totalRows === 1 ? ' Reminder' : ' Reminders'), '#1e293b', '#e2e8f0', '#334155'));
  if (stats.overdueCount > 0) {
    summaryBadges.push(renderHeaderStatChip(stats.overdueCount + ' Overdue', '#7f1d1d', '#fecaca', '#b91c1c'));
  }
  if (stats.todayCount > 0) {
    summaryBadges.push(renderHeaderStatChip(stats.todayCount + ' Due Today', '#78350f', '#fde68a', '#b45309'));
  }
  if (stats.upcomingCount > 0) {
    summaryBadges.push(renderHeaderStatChip(stats.upcomingCount + ' Upcoming', '#312e81', '#c7d2fe', '#4338ca'));
  }

  let globalCardIdx = 0;

  const fileSectionsHtml = files.map(function (file, fIdx) {
    let fileRowCount = 0;
    file.cards.forEach(function (c) { fileRowCount += c.rows.length; });

    const showFileBanner = (files.length > 1);
    const fileBannerHtml = showFileBanner
      ? (
        '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="margin:' + (fIdx > 0 ? '20px' : '0') + ' 0 10px 0;background-color:#e2e8f0;border:1px solid #cbd5e1;border-radius:10px;">' +
          '<tr>' +
            '<td style="padding:9px 14px;font-size:13px;font-weight:800;color:#0f172a;">' +
              '📁 ' + escHtml(file.fileName || 'RemindBook') +
            '</td>' +
            '<td align="right" style="padding:9px 14px;font-size:11px;font-weight:700;color:#475569;white-space:nowrap;">' +
              file.cards.length + (file.cards.length === 1 ? ' Card' : ' Cards') + ' · ' +
              fileRowCount + (fileRowCount === 1 ? ' Alert' : ' Alerts') +
            '</td>' +
          '</tr>' +
        '</table>'
      )
      : '';

    const cardsHtml = file.cards.map(function (card) {
      const cardNumber = ++globalCardIdx;
      const theme = CARD_THEMES[(cardNumber - 1) % CARD_THEMES.length];
      const rowCountLabel = card.rows.length + (card.rows.length === 1 ? ' Alert' : ' Alerts');

      let detailsBlock = '';
      if (card.cardDetails && card.cardDetails.length) {
        const detailItemsHtml = card.cardDetails.map(function (d) {
          return '' +
            '<tr>' +
              '<td style="padding:5px 0;font-size:12px;color:#64748b;font-weight:700;vertical-align:top;">' + escHtml(d.label || 'Detail') + '</td>' +
              '<td align="right" style="padding:5px 0 5px 12px;font-size:12px;color:#0f172a;font-weight:700;vertical-align:top;">' + escHtml(d.value || '—') + '</td>' +
            '</tr>';
        }).join('');

        detailsBlock =
          '<tr>' +
            '<td style="padding:10px 20px;background-color:#f8fafc;border-bottom:1px solid #e2e8f0;">' +
              '<table role="presentation" width="100%" cellpadding="0" cellspacing="0">' +
                detailItemsHtml +
              '</table>' +
            '</td>' +
          '</tr>';
      }

      const rowsHtml = card.rows.map(function (row, rIdx) {
        let badgeBg = '#eef2ff', badgeColor = '#4338ca', badgeBorder = '#c7d2fe', stripColor = '#6366f1';
        if (row.statusType === 'overdue') {
          badgeBg = '#fef2f2'; badgeColor = '#dc2626'; badgeBorder = '#fecaca'; stripColor = '#ef4444';
        } else if (row.statusType === 'today') {
          badgeBg = '#fffbeb'; badgeColor = '#b45309'; badgeBorder = '#fde68a'; stripColor = '#f59e0b';
        }

        const borderTopStyle = rIdx > 0 ? 'border-top:1px dashed #e2e8f0;' : '';

        return '' +
          '<tr>' +
            '<td style="padding:14px 18px;' + borderTopStyle + '">' +
              '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="border-left:4px solid ' + stripColor + ';">' +
                '<tr>' +
                  '<td style="padding-left:12px;">' +
                    '<table role="presentation" width="100%" cellpadding="0" cellspacing="0">' +
                      '<tr>' +
                        '<td valign="middle">' +
                          '<span style="display:inline-block;padding:3px 10px;border-radius:999px;font-size:11px;font-weight:800;letter-spacing:0.3px;text-transform:uppercase;background-color:' + badgeBg + ';color:' + badgeColor + ';border:1px solid ' + badgeBorder + ';">' +
                            escHtml(row.matchLabel) +
                          '</span>' +
                        '</td>' +
                        '<td align="right" valign="middle" style="font-size:12px;font-weight:700;color:#475569;white-space:nowrap;">' +
                          '📅 ' + escHtml(formatPrettyDate(row.dueDate)) +
                        '</td>' +
                      '</tr>' +
                    '</table>' +
                    '<div style="font-size:16px;font-weight:800;color:#0f172a;margin-top:8px;line-height:1.3;">' +
                      escHtml(row.title) +
                    '</div>' +
                    (row.description
                      ? '<div style="font-size:13px;color:#475569;margin-top:4px;line-height:1.45;">' + escHtml(row.description) + '</div>'
                      : '') +
                  '</td>' +
                '</tr>' +
              '</table>' +
            '</td>' +
          '</tr>';
      }).join('');

      return '' +
        '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="margin-bottom:14px;background-color:#ffffff;border:1px solid #cbd5e1;border-top:4px solid ' + theme.accent + ';border-radius:14px;overflow:hidden;">' +
          '<tr>' +
            '<td style="padding:14px 20px;background-color:' + theme.soft + ';border-bottom:1px solid ' + theme.border + ';">' +
              '<table role="presentation" width="100%" cellpadding="0" cellspacing="0">' +
                '<tr>' +
                  '<td valign="middle">' +
                    '<div style="font-size:11px;font-weight:800;text-transform:uppercase;letter-spacing:0.9px;color:' + theme.text + ';">' +
                      'CARD #' + cardNumber +
                      (showFileBanner ? (' &middot; ' + escHtml(file.fileName)) : '') +
                    '</div>' +
                    '<div style="font-size:18px;font-weight:800;color:#0f172a;margin-top:2px;">' + escHtml(card.cardName) + '</div>' +
                    (card.cardNote
                      ? '<div style="font-size:12px;font-weight:600;color:#475569;margin-top:3px;">' + escHtml(card.cardNote) + '</div>'
                      : '') +
                  '</td>' +
                  '<td align="right" valign="top">' +
                    '<span style="display:inline-block;padding:4px 10px;border-radius:999px;font-size:11px;font-weight:800;background-color:#ffffff;color:' + theme.text + ';border:1px solid ' + theme.border + ';white-space:nowrap;">' +
                      escHtml(rowCountLabel) +
                    '</span>' +
                  '</td>' +
                '</tr>' +
              '</table>' +
            '</td>' +
          '</tr>' +
          detailsBlock +
          rowsHtml +
        '</table>';
    }).join('');

    return fileBannerHtml + cardsHtml;
  }).join('');

  return '' +
  '<div style="margin:0;padding:24px 12px;background-color:#f1f5f9;font-family:-apple-system,BlinkMacSystemFont,\'Segoe UI\',Roboto,Arial,sans-serif;color:#0f172a;">' +
    '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="max-width:600px;margin:0 auto;">' +
      '<tr>' +
        '<td style="padding:22px 24px;background-color:#0f172a;border-radius:16px 16px 14px 14px;color:#ffffff;">' +
          '<table role="presentation" width="100%" cellpadding="0" cellspacing="0">' +
            '<tr>' +
              '<td valign="middle">' +
                '<div style="font-size:11px;font-weight:800;letter-spacing:1.2px;text-transform:uppercase;color:#94a3b8;">Daily Reminder Digest</div>' +
                '<div style="font-size:24px;font-weight:800;letter-spacing:-0.4px;color:#ffffff;margin-top:2px;">Remind<span style="color:#818cf8;">Book</span></div>' +
              '</td>' +
              '<td align="right" valign="middle">' +
                '<div style="font-size:12px;font-weight:700;color:#cbd5e1;">' + escHtml(prettyToday) + '</div>' +
                (singleCustomFile
                  ? '<div style="margin-top:4px;"><span style="display:inline-block;padding:3px 9px;border-radius:6px;background-color:#1e293b;border:1px solid #334155;font-size:11px;font-weight:700;color:#a5b4fc;">📁 ' + escHtml(files[0].fileName) + '</span></div>'
                  : (files.length > 1
                      ? '<div style="margin-top:4px;"><span style="display:inline-block;padding:3px 9px;border-radius:6px;background-color:#1e293b;border:1px solid #334155;font-size:11px;font-weight:700;color:#a5b4fc;">📁 ' + files.length + ' Files Combined</span></div>'
                      : '')) +
              '</td>' +
            '</tr>' +
          '</table>' +
          '<div style="margin-top:14px;padding-top:14px;border-top:1px solid #1e293b;">' +
            summaryBadges.join(' ') +
          '</div>' +
        '</td>' +
      '</tr>' +
      '<tr><td style="height:16px;font-size:0;line-height:0;">&nbsp;</td></tr>' +
      '<tr><td>' + fileSectionsHtml + '</td></tr>' +
      '<tr>' +
        '<td align="center" style="padding:8px 12px 16px;font-size:11px;color:#64748b;line-height:1.5;">' +
          'Consolidated digest · All triggered files, cards &amp; rows in one email<br>' +
          'Powered by <b>Adnaan\'s RemindBook</b>' +
        '</td>' +
      '</tr>' +
    '</table>' +
  '</div>';
}

function renderHeaderStatChip(label, bg, textColor, borderColor) {
  return '<span style="display:inline-block;margin:2px 4px 2px 0;padding:4px 10px;border-radius:999px;font-size:11px;font-weight:800;background-color:' + bg + ';color:' + textColor + ';border:1px solid ' + borderColor + ';">' +
    escHtml(label) +
  '</span>';
}

function buildTestEmailHtml(to, calName, tz) {
  return '' +
  '<div style="margin:0;padding:24px 12px;background-color:#f1f5f9;font-family:-apple-system,BlinkMacSystemFont,\'Segoe UI\',Roboto,Arial,sans-serif;color:#0f172a;">' +
    '<table role="presentation" cellpadding="0" cellspacing="0" width="100%" style="max-width:520px;margin:0 auto;background-color:#ffffff;border-radius:16px;overflow:hidden;border:1px solid #cbd5e1;">' +
      '<tr>' +
        '<td style="padding:22px 24px;background-color:#0f172a;color:#ffffff;">' +
          '<div style="font-size:11px;font-weight:800;letter-spacing:1.1px;text-transform:uppercase;color:#4ade80;">Connection Verified</div>' +
          '<div style="font-size:21px;font-weight:800;margin-top:3px;">Remind<span style="color:#818cf8;">Book</span> Digest Ready</div>' +
        '</td>' +
      '</tr>' +
      '<tr>' +
        '<td style="padding:20px 24px;">' +
          '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color:#f8fafc;border:1px solid #e2e8f0;border-radius:12px;">' +
            '<tr><td style="padding:11px 14px;border-bottom:1px dashed #e2e8f0;font-size:12px;color:#64748b;font-weight:700;">Email</td><td align="right" style="padding:11px 14px;border-bottom:1px dashed #e2e8f0;font-size:13px;font-weight:800;color:#15803d;">OK · ' + escHtml(to) + '</td></tr>' +
            '<tr><td style="padding:11px 14px;border-bottom:1px dashed #e2e8f0;font-size:12px;color:#64748b;font-weight:700;">Calendar</td><td align="right" style="padding:11px 14px;border-bottom:1px dashed #e2e8f0;font-size:13px;font-weight:800;color:#15803d;">OK · ' + escHtml(calName) + '</td></tr>' +
            '<tr><td style="padding:11px 14px;border-bottom:1px dashed #e2e8f0;font-size:12px;color:#64748b;font-weight:700;">Email Format</td><td align="right" style="padding:11px 14px;border-bottom:1px dashed #e2e8f0;font-size:12px;font-weight:800;color:#0f172a;">1 Consolidated Email (All Files)</td></tr>' +
            '<tr><td style="padding:11px 14px;font-size:12px;color:#64748b;font-weight:700;">Timezone</td><td align="right" style="padding:11px 14px;font-size:12px;font-weight:700;">' + escHtml(tz) + '</td></tr>' +
          '</table>' +
        '</td>' +
      '</tr>' +
    '</table>' +
  '</div>';
}

/* ================= HELPERS ================= */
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

function cleanDetailsArray(arr) {
  if (!Array.isArray(arr)) return [];
  return arr
    .filter(function (d) { return d && (String(d.label || '').trim() || String(d.value || '').trim()); })
    .map(function (d) {
      return { label: String(d.label || '').trim(), value: String(d.value || '').trim() };
    });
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