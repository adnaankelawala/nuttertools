# Tester Tracker

Daily app-testing campaign tracker for managing tester groups, email accounts, streaks, and WhatsApp follow-up reminders.

## Features

- **Campaign & Date Navigation:** Configure campaign start/end dates and target streak days, and step day-by-day through the campaign.
- **KPIs & Progress:** View Done Today, Pending Today, Active Streak, Broken / Gap counts, and overall email-days completion progress.
- **Tester Groups & Accounts:** Group multiple email accounts per tester, track individual start dates, toggle daily check-ins, or expand the mini-calendar grid to toggle any campaign day.
- **Search & Filters:** Filter by All, Pending Today, Done Today, Active, Inconsistent, Broken, or No Start Date.
- **WhatsApp Queue & Templates:** Customize common or per-card message templates with placeholders (`{name}`, `{date}`, `{day}`, `{emails}`, `{done_emails}`, `{left_emails}`), copy messages, or step through groups in the WhatsApp Send Queue.
- **Linked JSON Backup (`Ctrl+S`):** Link a local JSON file via the File System Access API (with IndexedDB handle persistence) to save and overwrite directly.
