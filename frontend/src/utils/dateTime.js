const DATE_TIME_FORMATTER = new Intl.DateTimeFormat('en-GB', {
  day: '2-digit',
  month: 'short',
  year: 'numeric',
  hour: 'numeric',
  minute: '2-digit',
  hour12: true,
});

const DATE_ONLY_FORMATTER = new Intl.DateTimeFormat('en-GB', {
  day: '2-digit',
  month: 'short',
  year: 'numeric',
});

function toValidDate(value) {
  if (!value) return null;
  const date = value instanceof Date ? value : new Date(value);
  return Number.isNaN(date.getTime()) ? null : date;
}

export function formatDateTime(value) {
  const date = toValidDate(value);
  if (!date) return '—';
  return DATE_TIME_FORMATTER.format(date).replace(/\b(am|pm)\b/i, (m) => m.toUpperCase());
}

export function formatDateOnly(value) {
  const date = toValidDate(value);
  return date ? DATE_ONLY_FORMATTER.format(date) : '—';
}

export function formatMaybeDateByField(fieldKey, value) {
  if (value === null || value === undefined || value === '') return '—';

  if (fieldKey === 'dateOfBirth') {
    return formatDateOnly(value);
  }

  const looksLikeDateField = /(?:At|Date|Time)$/i.test(fieldKey);
  const looksLikeIsoValue =
    typeof value === 'string' &&
    /^\d{4}-\d{2}-\d{2}(?:[T\s]\d{2}:\d{2}(?::\d{2}(?:\.\d{1,3})?)?)?/i.test(value);

  if (looksLikeDateField || looksLikeIsoValue) {
    return formatDateTime(value);
  }

  return value;
}
