import { useId, useState } from 'react';
import { addDays, formatDate, gapSentence } from '../words.js';

/** What can be done about one gap. onFix and onClose return a promise. */
export default function GapPanel({ gap, onFix, onClose }) {
  const [openForm, setOpenForm] = useState(null); // null, 'fix' or 'close'
  const [busy, setBusy] = useState(false);

  if (gap.status === 'CLOSED') {
    return (
      <p className="gap-closed">
        Gap closed on {formatDate(gap.closedOn)}
        {gap.closeReason && `. Reason: ${gap.closeReason}`}
      </p>
    );
  }

  async function run(action) {
    setBusy(true);
    try {
      await action();
    } finally {
      setBusy(false);
    }
  }

  const fix = FIXES[gap.ruleCode];

  return (
    <section className="gap" aria-label="Care gap">
      <p>{gapSentence(gap.ruleCode)}</p>

      {openForm === 'fix' && (
        <OneFieldForm
          label={fix.dateLabel}
          type="date"
          initialValue={addDays(gap.openedOn, fix.suggestedDays)}
          submitLabel={fix.submitLabel}
          busy={busy}
          onSubmit={(date) => run(() => onFix(gap, date))}
          onCancel={() => setOpenForm(null)}
        />
      )}

      {openForm === 'close' && (
        <OneFieldForm
          label="Why does this no longer need fixing?"
          type="text"
          initialValue=""
          submitLabel="Close gap"
          busy={busy}
          onSubmit={(reason) => run(() => onClose(gap, reason))}
          onCancel={() => setOpenForm(null)}
        />
      )}

      {openForm === null && (
        <div className="actions">
          <button
            type="button"
            className="primary"
            disabled={busy}
            onClick={() => (fix.dateLabel ? setOpenForm('fix') : run(() => onFix(gap)))}
          >
            {fix.buttonLabel}
          </button>
          <button type="button" className="quiet" disabled={busy} onClick={() => setOpenForm('close')}>
            Close with a reason
          </button>
        </div>
      )}
    </section>
  );
}

/** Each kind of gap is fixed by changing the real event, never by ticking a box. */
const FIXES = {
  PENDING_REFERRAL: { buttonLabel: 'Mark as booked' },
  MISSED_APPOINTMENT: {
    buttonLabel: 'Rebook visit',
    dateLabel: 'New visit date',
    submitLabel: 'Rebook visit',
    suggestedDays: 7,
  },
  UNREVIEWED_RESULT: {
    buttonLabel: 'Record consultation',
    dateLabel: 'Date the consultation took place',
    submitLabel: 'Record consultation',
    suggestedDays: 0,
  },
};

function OneFieldForm({ label, type, initialValue, submitLabel, busy, onSubmit, onCancel }) {
  const id = useId();
  const [value, setValue] = useState(initialValue);

  return (
    <form
      onSubmit={(event) => {
        event.preventDefault();
        onSubmit(value.trim());
      }}
    >
      <label htmlFor={id}>{label}</label>
      <input
        id={id}
        type={type}
        value={value}
        maxLength={type === 'text' ? 300 : undefined}
        pattern={type === 'text' ? '.*\\S.*' : undefined}
        title={type === 'text' ? 'Write a short reason' : undefined}
        required
        autoFocus
        onChange={(event) => setValue(event.target.value)}
      />
      <div className="actions">
        <button type="submit" className="primary" disabled={busy}>{submitLabel}</button>
        <button type="button" className="quiet" disabled={busy} onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
