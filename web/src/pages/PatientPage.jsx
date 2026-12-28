import { useCallback, useState } from 'react';
import { Link, useParams } from 'react-router';
import { useErrorHandler, useLoad } from '../api/useApi.js';
import { useAuth } from '../auth/AuthContext.jsx';
import BriefPanel from '../components/BriefPanel.jsx';
import GapPanel from '../components/GapPanel.jsx';
import Timeline from '../components/Timeline.jsx';
import { formatDate, gapCount } from '../words.js';

export default function PatientPage() {
  const { patientId } = useParams();
  const { api } = useAuth();
  const handleError = useErrorHandler();
  const [message, setMessage] = useState('');
  const [brief, setBrief] = useState(null);
  const [writing, setWriting] = useState(false);

  const load = useCallback(async () => {
    const [patient, events, gaps] = await Promise.all([
      api.patient(patientId),
      api.timeline(patientId),
      api.gaps(patientId),
    ]);
    return { patient, events, gaps };
  }, [api, patientId]);
  const { data, error, reload } = useLoad(load);

  /** Sends a change, says what happened, then loads the page again. */
  async function change(request) {
    try {
      const { closedGapIds, openGaps } = await request();
      const closed = closedGapIds.length > 0 ? 'Gap closed.' : 'Saved. No gap was closed.';
      setMessage(`${closed} ${openGaps === 0 ? 'Nothing is left to fix.' : `${gapCount(openGaps)} left.`}`);
    } catch (problem) {
      setMessage(handleError(problem));
    }
    setBrief(null); // it describes the record as it was before this change
    await reload();
  }

  async function generateBrief() {
    setWriting(true);
    setMessage('');
    try {
      setBrief(await api.brief(patientId));
    } catch (problem) {
      setMessage(handleError(problem));
    }
    setWriting(false);
  }

  const fixGap = (gap, date) => change(() => {
    const event = data.events.find((item) => item.id === gap.eventId);
    switch (gap.ruleCode) {
      case 'PENDING_REFERRAL':
        return api.changeEventStatus(event.id, 'BOOKED');
      case 'MISSED_APPOINTMENT':
        return api.addEvent(patientId, {
          type: 'APPOINTMENT', status: 'BOOKED', description: event.description,
          source: event.source, eventDate: date, relatedEventId: event.id,
        });
      case 'UNREVIEWED_RESULT':
        return api.addEvent(patientId, {
          type: 'CONSULTATION', status: 'COMPLETED', description: 'Test result review',
          source: 'GP clinic', eventDate: date, relatedEventId: event.id,
        });
      default:
        throw new Error(`Unknown rule ${gap.ruleCode}`);
    }
  });

  const closeGap = (gap, reason) => change(() => api.closeGap(gap.id, reason));

  if (!data) {
    return error && <p className="error" role="alert">{error}</p>;
  }

  const openGaps = data.gaps.filter((gap) => gap.status === 'OPEN').length;

  return (
    <>
      <Link to="/worklist">Back to worklist</Link>
      <div className="page-head">
        <div>
          <h1>{data.patient.name}</h1>
          <p className="patient-facts">
            Record {data.patient.code}, born {formatDate(data.patient.dateOfBirth)}
          </p>
        </div>
        <p className={openGaps > 0 ? 'gap-total has-gaps' : 'gap-total'}>{gapCount(openGaps)}</p>
      </div>
      <button type="button" className="outline" disabled={writing} onClick={generateBrief}>
        {writing ? 'Writing the brief' : 'Generate brief'}
      </button>
      <p className="message" role="status">{error || message}</p>
      {brief && <BriefPanel result={brief} events={data.events} />}

      <Timeline
        events={data.events}
        gaps={data.gaps}
        renderGap={(gap) => <GapPanel gap={gap} onFix={fixGap} onClose={closeGap} />}
      />
    </>
  );
}
