// Turns the codes from the backend into words people use.
const STATUS = {
  NOT_BOOKED: 'Not booked',
  BOOKED: 'Booked',
  COMPLETED: 'Completed',
  MISSED: 'Missed',
  RESULT_AVAILABLE: 'Result ready',
};

const GAP = {
  PENDING_REFERRAL: 'Nobody has booked this referral.',
  UNREVIEWED_RESULT: 'No consultation has taken place since this result arrived.',
  MISSED_APPOINTMENT: 'This visit was missed and has not been rebooked.',
};

export const statusWord = (status) => STATUS[status] ?? status;
export const gapSentence = (ruleCode) => GAP[ruleCode] ?? 'This needs follow-up.';

const dateFormat = new Intl.DateTimeFormat('en-GB', {
  day: 'numeric',
  month: 'short',
  year: 'numeric',
  timeZone: 'UTC',
});

/** "2027-01-20" becomes "20 Jan 2027". */
export const formatDate = (isoDate) => dateFormat.format(new Date(`${isoDate}T00:00:00Z`));

/** Moves a date by some days, for example to suggest a new visit one week later. */
export function addDays(isoDate, days) {
  const date = new Date(`${isoDate}T00:00:00Z`);
  date.setUTCDate(date.getUTCDate() + days);
  return date.toISOString().slice(0, 10);
}

export const gapCount = (count) => (count === 1 ? '1 open gap' : `${count} open gaps`);
